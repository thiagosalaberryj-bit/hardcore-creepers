package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.EventCalendar.Visitor;
import ar.hardcorecreepers.core.EventCalendar.Window;
import java.io.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import static ar.hardcorecreepers.core.WorldEvent.*;

final class EventCalendarCheck {
    private static final UUID A = new UUID(1, 2), B = new UUID(3, 4);
    private static final Visitor HOST = new Visitor(A, 0, 60, 0, FOREST);
    private static final Visitor GUEST = new Visitor(B, 10, 65, 2, null);
    private static final List<Visitor> BOTH = List.of(HOST, GUEST);

    static void run() throws IOException {
        configuration();
        activity();
        selection();
        persistence();
        interruptions();
        forced();
        sandstorm();
        toxicMist();
        visitors();
        depths();
        globalCombat();
        System.out.println("Event engine: NBT reload, two participants, single winner, 9 isolated scenarios OK");
    }

    private static void configuration() throws IOException {
        var profiles = new VariantProfiles();
        var server = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
        server.set("events.worldEvents", true);
        server.set("events.horizon", false);
        server.set("events.eventCalendar.minDays", 12);
        server.set("events.eventCalendar.maxDays", 2);
        server.set("events.eventActivity.homeRadius", 48);
        server.set("events.eventActivity.homeSeconds", 1);
        server.set("events.eventActivity.caveSeconds", 1);
        String path = "events.eventRules.forest.";
        server.set(path + "warningSeconds", 2);
        server.set(path + "durationSeconds", 4);
        server.set(path + "participationPercent", 75);
        server.set(path + "eventRadius", 20);
        server.set(path + "blockSleep", true);
        server.set(path + "eventRewards.rank2Levels", 19);
        server.set(path + "eventRewards.victoryLapis", 0);
        server.set(path + "reinforcementRules.intervalSeconds", 9);
        server.set(path + "reinforcementRules.creeperLimit", 2);
        server.set(path + "eventBlastDamage", .75);
        server.set("events.eventRules.storm.chancePercent", 100);
        server.set("events.eventRules.storm.durationSeconds", 75);
        server.set("events.eventRules.mist.warningSeconds", -1);
        var writer = new com.electronwill.nightconfig.toml.TomlWriter();
        var parser = new com.electronwill.nightconfig.toml.TomlParser();
        var parsed = parser.parse(writer.writeToString(server));
        net.neoforged.fml.config.InMemoryConfig.load(profiles.spec, parsed);
        var settings = profiles.events;
        var available = settings.available(60, profiles);
        check(settings.enabled.get() && !available.contains(HORIZON) && !available.contains(COLLAPSE)
            && available.contains(STORM), "legacy event switches and dependencies");
        var schedule = settings.schedule();
        check(schedule.nextDay(11,new Random(5)) == 23, "inverted schedule limits");
        check(schedule.rule(MIST).warning() >= 1, "invalid warning corrected");
        for (var e : values()) {
            var options = settings.forEvent(e);
            check(options.ranks() == (e.global() && !e.legendary() ? 2 : 3), "rank count " + e);
            check(options.price(0, 1).equals(EventSettings.Price.FREE), "free credit " + e);
            check(options.price(0, 0).xp() == (e.legendary() ? 8 : e.global() ? 10 : 5), "base cost " + e);
            check(options.reward().xp() == (e.legendary() ? 6 : e.global() ? 8 : 3), "bonus " + e);
        }
        var forest = settings.forEvent(FOREST);
        check(forest.price(1, 1).xp() == 19 && forest.reward().lapis() == 0 && forest.blastDamage.get() == .75,
            "independent prices, rewards and damage");
        check(forest.intervalSeconds(Balance.HARDCORE, 0) == 9 && forest.slots(0, 1, 0) == 2, "spawn overrides");
        check(settings.forEvent(STORM).intervalSeconds(Balance.HARDCORE, 2) == 12
            && settings.forEvent(STORM).slots(5, 1, 0) == 5, "automatic phase defaults");
        var activity = settings.activity();
        check(EventActivity.progress(new CompoundTag(), 48, false, 0, null, 0, activity) == VISITORS
            && EventActivity.progress(new CompoundTag(), 49, false, 0, null, 0, activity) == null
            && EventActivity.progress(new CompoundTag(), 200, true, 0, null, 0, activity) == DEPTHS, "custom activity");

        var data = ready();
        var clock = new EventCalendar(data, new Random(4), false);
        var window = new Window(11, 240000, true, false, EnumSet.of(FOREST), schedule);
        check(clock.step(window, BOTH).phase().equals("warning") && clock.remaining() == 6, "custom clock");
        check(clock.blocksSleep(20,60,0) && !clock.blocksSleep(21,60,0), "local sleep radius");
        clock = new EventCalendar(reload(data), new Random(4), false);
        EventCalendar.Notice end = null;
        for (int i=1;i<=6;i++) {
            var tick = new Window(11,240000 + 20*i,true,false,EnumSet.of(FOREST),schedule);
            end = clock.step(tick, i < 5 ? List.of(HOST) : BOTH);
            if (i == 2) check(clock.localAt(20,60,0) == FOREST && clock.localAt(21,60,0) == null,
                "custom area after reload");
        }
        check(end != null && end.winners().equals(Set.of(A)) && clock.due() == 23
            && !clock.blocksSleep(0,60,0), "75 percent participation, next date, sleep cleanup");
        clock = new EventCalendar(ready(), new Random(9), false);
        var day = new Window(60, 1440000, true, false, EnumSet.of(STORM), schedule);
        check(clock.step(day,BOTH).event() == STORM && clock.remaining() == 90, "global chance and duration cap");
        check(clock.blocksSleep(900,60,0), "global sleep");
        check(clock.step(new Window(60,1440020,true,false,EnumSet.noneOf(WorldEvent.class),schedule),BOTH)
            .phase().equals("cancel") && !clock.blocksSleep(0,60,0), "disable event while active");
        var legacy = ready();
        clock = new EventCalendar(legacy, new Random(5), false);
        clock.step(window, BOTH);
        for (String key : List.of("radius", "participation", "blockSleep")) legacy.getCompound("episode").remove(key);
        clock = new EventCalendar(reload(legacy), new Random(5), false);
        check(!clock.blocksSleep(0,60,0), "legacy sleep default");
        for (int i=1;i<=6;i++) {
            end = clock.step(morning(i), i < 5 ? List.of(HOST) : BOTH);
            if (i == 2) check(clock.localAt(128,60,0)==FOREST, "legacy radius");
        }
        check(end.winners().equals(Set.of(A,B)), "legacy 50 percent participation");
        System.out.println("Event configuration: legacy TOML, 9 rule sets, custom timing, rewards and reload OK");
    }

    private static void depths() throws IOException {
        var data=ready();
        var clock=new EventCalendar(data,new Random(4),false);
        var people=List.of(new Visitor(A,0,60,0,DEPTHS),GUEST);
        for (int t=0;t<=195;t++) {
            clock.step(new Window(18,409000L+20L*t,true,false,EnumSet.of(DEPTHS)),people);
            if (t==60) {
                clock.died(B);
                clock=new EventCalendar(reload(data),new Random(4),false);
            }
            check(clock.localAt(0,60,0)==(t>=15 && t<195 ? DEPTHS : null),"depths window");
        }
        check(clock.player(A).getInt("learned_depths")==1 && !clock.player(B).contains("learned_depths"),
            "only the survivor receives Soul Thread");
        for (var id : List.of(A,B)) {
            var history=clock.player(id);
            check(EventBook.pictures(history,DEPTHS)==1,"one landscape per witness including deaths");
            history.putInt("pictures_depths",1);
            check(EventBook.pictures(history,DEPTHS)==0,"no repeat claim");
            history.getCompound("encounters").putInt("depths",2);
            check(EventBook.pictures(history,DEPTHS)==1,"another encounter grants a copy");
        }
        double[] odds={.6,.2,0,0,0,0,.10,0,0,.10,0};
        WorldDays.pair(odds,9,6,.09,.40);
        check(odds[6]==.40 && odds[9]==.40 && odds[2]==0,"depths featured rolls");
        var trail=new SoulThread.Path("overworld",new net.minecraft.nbt.ListTag());
        for (int i=0;i<=2048;i++) check(trail.record(new net.minecraft.core.BlockPos(i,64,0),SoulThread.limit(1)),"path capacity");
        check(!trail.record(new net.minecraft.core.BlockPos(2049,64,0),2048) && trail.point(0).getX()==0,"keep entrance");
        check(trail.record(new net.minecraft.core.BlockPos(1748,64,0),2048) && trail.length==1748,"recover 300 blocks");
        trail.record(new net.minecraft.core.BlockPos(1747,65,0),2048);
        check(trail.length>1749,"separate floors");
        var saved=new CompoundTag();
        saved.put("trail",trail.points);
        var restored=new SoulThread.Path("overworld",reload(saved).getList("trail",net.minecraft.nbt.Tag.TAG_LONG));
        check(restored.end().equals(trail.end()) && restored.length==trail.length,"route reload");
    }

    private static void globalCombat() throws IOException {
        var data = ready();
        var episode = EventCalendar.section(data, "episode");
        episode.putString("type", "storm");
        episode.putBoolean("globalCombat", true);
        episode.putInt("duration", 500);
        episode.putInt("elapsed", -1);
        var clock = new EventCalendar(data, new Random(3), false);
        check(clock.combat() == null && clock.stormPhase() == 0, "presage is harmless");
        for (int i=0; i<500; i++) {
            episode.putInt("elapsed", i);
            check(clock.stormPhase() == 1+i/100, "five equal storm phases");
            check(clock.stormPhaseRemaining()==100-i%100, "phase countdown");
        }
        check(new EventCalendar(reload(data), new Random(3), true).combat() == null, "test is harmless");
        check(new EventCalendar(reload(data), new Random(3), false).stormPhase() == 5, "phase reload");
        episode.putInt("duration",584);
        int[] boundaries={117,234,351,468,584};
        for(int i=0;i<584;i++) {
            episode.putInt("elapsed",i);
            check(clock.stormPhaseRemaining()==boundaries[clock.stormPhase()-1]-i,"sunset countdown");
        }
        clock.cancel();
        check(clock.combat() == null && clock.stormPhaseRemaining()==0, "no lingering combat");
        for (int i=0; i<=100; i++) {
            double t = i/100.0;
            int r = GlobalCombat.radius(HORIZON,16,t);
            check(r == 16 + (int)Math.floor(16*t) && r<=32, "growing horizon");
            check(GlobalCombat.pullFactor(HORIZON, r, r, t) > GlobalCombat.pullFactor(HORIZON, 2, r, t), "faster at rim");
            check(GlobalCombat.radius(COLLAPSE,16,t)==24 && GlobalCombat.radius(null,16,t)==16, "distinct fields");
        }
        check(GlobalCombat.power(10,false)==12.5 && GlobalCombat.power(8,false)==10, "collapse radius");
        check(GlobalCombat.power(8,true)==20 && GlobalCombat.power(32,true)==64, "largest blast and cap");
        check(GlobalCombat.chargeInterval(80)==64, "25 percent more frequent");
        check(GlobalCombat.triple(281,8,20)==339 && GlobalCombat.triple(0,8,20)==0, "3x ordinary damage exactly once");
        for (var event : List.of(STORM,HORIZON,COLLAPSE)) {
            double[] weights = new double[11];
            java.util.Arrays.fill(weights,1);
            GlobalCombat.distribution(event,weights);
            check(weights[8] == (event==STORM?1:event==HORIZON?0:.5) && weights[8]+weights[10]==1
                && java.util.Arrays.stream(weights).sum()==1, "exclusive weights");
            weights[8]=0;
            GlobalCombat.distribution(event,weights);
            check(weights[8]==0, "respect veto");
        }
    }

    private static void visitors() throws IOException {
        var people=List.of(new Visitor(A,15,60,0,VISITORS,0,60,0), GUEST);
        var data=ready();
        var clock=new EventCalendar(data,new Random(4),false);
        for (int t=0;t<=195;t++) {
            clock.step(new Window(18,421600L+20L*t,true,false,EnumSet.of(VISITORS)),people);
            if (t==60) {
                clock.died(B);
                clock=new EventCalendar(reload(data),new Random(4),false);
            }
            check(clock.localAt(0,60,0)==(t>=15 && t<195 ? VISITORS : null),"visitor activity window");
            check(clock.localAt(130,60,0)==null,"centered at bed");
        }
        check(clock.player(A).getInt("learned_visitors")==1 && clock.player(B).getInt("learned_visitors")==0,
            "Veil is earned once per survivor");
        clock=new EventCalendar(ready(),new Random(4),false);
        for (int t=0;t<=35;t++) clock.step(new Window(18,421600L+20L*t,true,false,EnumSet.of(VISITORS)),people);
        check(clock.step(new Window(19,432000L,true,false,EnumSet.of(VISITORS)),people).phase().equals("cancel")
            && !clock.player(A).contains("learned_visitors"),"sleep skips the reward");
        double[] odds={.55,.25,0,0,0,0,.20};
        WorldDays.visitors(odds,.09);
        check(Math.abs(odds[6]-.70)<1e-6 && odds[2]==0,"70% without enabling blocked variants");
        odds[6]=0;
        WorldDays.visitors(odds,.09);
        check(odds[6]==0,"respect disabled ghosts");
    }

    private static void toxicMist() throws IOException {
        var data=ready();
        var clock=new EventCalendar(data,new Random(4),false);
        var visitors=List.of(new Visitor(A,0,60,0,MIST), GUEST);
        for (int t=0;t<=195;t++) {
            clock.step(new Window(15,337000L+20L*t,true,false,EnumSet.of(MIST)),visitors);
            if (t==60) {
                clock.died(B);
                clock=new EventCalendar(reload(data),new Random(4),false);
            }
            check(clock.localAt(0,60,0)==(t>=15 && t<195 ? MIST : null),"mist active only in encounter");
            check(clock.localAt(129,60,0)==null,"mist is local");
        }
        check(clock.player(A).getInt("learned_mist")==1 && clock.player(B).getInt("learned_mist")==0,
            "only the survivor learns Toxic Trail");
    }

    private static void sandstorm() throws IOException {
        var data = ready();
        var clock = new EventCalendar(data, new Random(4), false);
        var visitors = List.of(new Visitor(A, 0, 60, 0, SAND), GUEST);
        for (int t=0; t<=195; t++) {
            var window = new Window(11, 240000L + 20L*t, true, false, EnumSet.of(SAND));
            clock.step(window, visitors);
            if (t==14 || t==195) check(clock.sandReinforcement(true,true)==null, "no off-event reinforcement");
            if (t==15) {
                check("kamikaze".equals(clock.sandReinforcement(true,true)), "Kamikaze leads");
                check("demoledor".equals(clock.sandReinforcement(false,true)), "respect local veto");
                check(clock.sandReinforcement(false,false)==null, "no other variant substitutes");
                clock.sandSpawned("kamikaze");
            }
            if (t == 30) {
                clock.died(B);
                data = reload(data);
                clock = new EventCalendar(data, new Random(4), false);
                check("kamikaze".equals(clock.sandReinforcement(true,true)), "second Kamikaze");
                clock.sandSpawned("kamikaze");
                check("demoledor".equals(clock.sandReinforcement(true,true)), "rotation survives reload");
                clock.sandSpawned("demoledor");
                check("kamikaze".equals(clock.sandReinforcement(true,true)), "alternate reinforcements");
            }
            check(clock.sandAt(128,92,0) == (t>=15 && t<195), "storm duration and bounds");
            check(!clock.sandAt(129,60,0) && !clock.sandAt(0,93,0), "storm stays local");
        }
        check(clock.player(A).getInt("learned_sand")==1 && clock.player(B).getInt("learned_sand")==0,
            "only the survivor learns Vendaval once");
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    private static Window morning(int seconds) {
        return new Window(11, 240000L + 20L * seconds, true, false, EnumSet.of(FOREST));
    }

    private static CompoundTag ready() {
        var data = new CompoundTag();
        data.putInt("due", 11);
        return data;
    }

    private static CompoundTag reload(CompoundTag data) throws IOException {
        var output = new ByteArrayOutputStream();
        NbtIo.write(data, new DataOutputStream(output));
        return NbtIo.read(new DataInputStream(new ByteArrayInputStream(output.toByteArray())));
    }

    private static void activity() throws IOException {
        var state = new CompoundTag();
        state.putLong("bed", 123);
        for (int i = 1; i <= 599; i++) check(EventActivity.progress(state, 128, false, 0, null, 0) == null, "home early");
        check(EventActivity.progress(state, 129, false, 300, FOREST, 1) == null && !state.contains("travel"), "buffer");
        check(EventActivity.progress(state, 128, false, 0, null, 0) == VISITORS, "home boundary");
        for (int i = 0; i < 300; i++) EventActivity.progress(state, 0, true, 200, null, 0);
        check(state.getInt("cave") == 300 && !state.contains("walked"), "mine below bed");
        EventActivity.consume(state, DEPTHS);
        check(!state.contains("cave") && state.getInt("home") == 600, "separate meters");
        for (int i = 0; i < 29; i++) EventActivity.progress(state, 145, false, 400, SAND, i);
        check(!state.contains("walked"), "outside grace");
        for (int i = 0; i < 100; i++) EventActivity.progress(state, 145, false, 500, SAND, i);
        state = reload(state);
        for (int i = 0; i < 100; i++) EventActivity.progress(state, 200, false, 500, FOREST, i);
        check(state.getInt("walked") == 100000, "500 + 500");
        for (int i = 0; i < 44; i++) EventActivity.progress(state, 200, false, 0, null, 1);
        for (int i = 0; i < 19; i++) check(EventActivity.progress(state, 200, false, 0, FOREST, 1) == null, "short stay");
        check(EventActivity.progress(state, 200, false, 0, FOREST, 1) == FOREST, "return across river");
        EventActivity.consume(state, FOREST);
        check(!state.contains("travel") && !state.contains("walked") && state.getInt("home") == 600, "consume trip");
        var nomad = new CompoundTag();
        for (int i = 0; i < 1799; i++) EventActivity.progress(nomad, 500, false, 0, MIST, i / 900);
        check(EventActivity.progress(nomad, 500, false, 0, MIST, 2) == MIST, "no bed, 30 minutes");
    }

    private static void selection() throws IOException {
        var all = EnumSet.allOf(WorldEvent.class);
        check(unlocked(3, WorldDays::unlock, all).isEmpty(), "day three");
        check(unlocked(4, WorldDays::unlock, all).equals(EnumSet.of(FOREST)), "day four");
        check(!unlocked(23, WorldDays::unlock, all).contains(STORM), "storm grace");
        check(unlocked(24, WorldDays::unlock, all).contains(STORM), "storm day");
        check(!unlocked(26, WorldDays::unlock, all).contains(HORIZON), "horizon grace");
        check(unlocked(50, WorldDays::unlock, all).equals(all), "all enabled");
        var reduced = unlocked(50, id -> id.equals("tempestad") ? 0 : WorldDays.unlock(id), all);
        check(!reduced.contains(STORM) && !reduced.contains(COLLAPSE), "disabled dependency");
        var data = new CompoundTag();
        var clock = new EventCalendar(data, new Random(5), false);
        clock.step(morning(0), BOTH);
        int due = clock.due();
        check(due >= 16 && due <= 21, "initial spacing");
        clock = new EventCalendar(reload(data), new Random(15), false);
        clock.step(morning(1), BOTH);
        check(clock.due() == due && clock.current() == null, "stable schedule");
        var win = new Window(51, 1200000, true, true, EnumSet.of(COLLAPSE, MOON, FOREST));
        var night = new Window(51, 1212000, true, true, win.available());
        var lucky = new Random(1) { @Override public int nextInt(int max) { return 0; } };
        var rare = ready();
        clock = new EventCalendar(rare, lucky, false);
        EventCalendar.section(clock.player(A), "wins").putInt("storm", 2);
        EventCalendar.section(clock.player(B), "wins").putInt("horizon", 1);
        check(clock.step(win, BOTH).event() == FOREST, "do not pool wins or repeat same kind");
        clock.cancel();
        check(clock.step(win, BOTH) == null, "no reroll in same window");
        rare = ready();
        clock = new EventCalendar(rare, lucky, false);
        var wins = EventCalendar.section(clock.player(A), "wins");
        wins.putInt("storm", 1);
        wins.putInt("horizon", 1);
        check(clock.step(win, BOTH) == null && rare.getString("reserved").equals("collapse"), "reserve dusk");
        clock = new EventCalendar(reload(rare), new Random(36), false);
        check(clock.step(night, BOTH).event() == COLLAPSE, "reserved night survives reload");
        check(clock.step(new Window(51, 1212020, true, true, EnumSet.noneOf(WorldEvent.class)), BOTH)
            .phase().equals("cancel"), "disabled while active");
        var day24 = new Window(24, 552000, true, false, EnumSet.of(STORM));
        clock = new EventCalendar(ready(), lucky, false);
        check(clock.step(day24, BOTH).event() == STORM, "eligible storm");
        for(int second=1;second<=599;second++) {
            var notice=clock.step(new Window(24,552000+20L*second,true,false,EnumSet.of(STORM)),BOTH);
            if(second<15) check(clock.combat()==null,"no storm during warning");
            if(second==15) check(clock.stormPhase()==1 && clock.remaining()==584,"storm starts after 15 s");
            if(second==310) clock.died(B);
            if(second==599) check(notice!=null && notice.winners().equals(Set.of(A)),"storm ends before dusk");
        }
        check(clock.player(A).getInt("learned_storm")==1 && clock.player(B).getInt("learned_storm")==0,
            "only surviving participants learn Storm Chain");
        check(clock.combat()==null && clock.stormPhase()==0,"no lingering storm");
        var cooling = ready();
        cooling.putInt("legendAfter", 31);
        clock = new EventCalendar(cooling, lucky, false);
        check(clock.step(day24, BOTH) == null, "shared legendary rest");
        var moon = new Window(33, 780000, true, true, EnumSet.of(MOON));
        clock = new EventCalendar(ready(), lucky, false);
        var lunarWins = EventCalendar.section(clock.player(A), "wins");
        lunarWins.putInt("forest", 1);
        lunarWins.putInt("sand", 1);
        check(clock.step(moon, BOTH).event() == MOON, "two distinct wins and full moon");
        var home = new Visitor(A, 128, 65, 0, VISITORS, 0, 64, 0);
        var beyond = new Visitor(B, 129, 65, 0, null);
        clock = new EventCalendar(ready(), lucky, false);
        var visitorNight = new Window(18, 420000, true, false, EnumSet.of(VISITORS));
        check(clock.step(visitorNight, List.of(home, beyond)).audience().equals(Set.of(A)), "bed centered bounds");
    }

    private static void persistence() throws IOException {
        var data = ready();
        var clock = new EventCalendar(data, new Random(3), false);
        clock.player(A).putInt("walked", 100000);
        check(clock.step(morning(0), BOTH).phase().equals("warning"), "warning");
        check(clock.localAt(0,60,0)==null, "no forest combat during warning");
        check(clock.due() == 11 && clock.player(A).contains("walked"), "no cost for warning");
        for (int i = 1; i < 15; i++) check(clock.step(morning(i), BOTH) == null, "warning delay");
        check(clock.step(morning(15), BOTH).phase().equals("start"), "start");
        check(clock.due() >= 16 && clock.due() <= 21 && !clock.player(A).contains("walked"), "one interval per event");
        int due = clock.due();
        for (int i = 16; i <= 100; i++) clock.step(morning(i), BOTH);
        clock.died(B);
        clock.died(B);
        data = reload(data);
        clock = new EventCalendar(data, new Random(42), false);
        check(clock.remaining() == 95 && clock.due() == due, "reload exact phase");
        check(clock.localAt(128,92,0)==FOREST && clock.localAt(129,60,0)==null
            && clock.localAt(0,93,0)==null && !clock.sandAt(0,60,0), "forest bounds after reload");
        check(clock.player(B).getCompound("deaths").getInt("forest") == 1, "one death per participant");
        for (int i = 101; i < 195; i++) clock.step(morning(i), i < 121 ? List.of(GUEST) : BOTH);
        var end = clock.step(morning(195), BOTH);
        check(end.phase().equals("end") && end.winners().equals(Set.of(A)), "death and reconnect");
        check(clock.localAt(0,60,0)==null && clock.player(A).getInt("learned_forest")==1
            && !clock.player(B).contains("learned_forest"), "only surviving participant earns Stride");
        check(clock.player(A).getCompound("encounters").getInt("forest") == 1, "one encounter");
        check(!clock.player(B).contains("wins") && clock.player(A).getCompound("firstWin").getInt("forest") == 11,
            "one winner");
        clock = new EventCalendar(reload(data), new Random(55), false);
        check(clock.step(morning(196), BOTH) == null && clock.player(A).getCompound("wins").getInt("forest") == 1,
            "no duplicate win");
    }

    private static void interruptions() {
        var clock = new EventCalendar(ready(), new Random(123), false);
        clock.step(morning(0), BOTH);
        check(clock.step(morning(10), BOTH).phase().equals("cancel") && clock.due() == 11, "time jump");
        clock = new EventCalendar(ready(), new Random(123), false);
        clock.step(morning(0), BOTH);
        for (int i = 1; i < 15; i++) clock.step(morning(i), List.of());
        check(clock.step(morning(15), List.of()).phase().equals("cancel"), "empty area");
        clock = new EventCalendar(ready(), new Random(123), false);
        for (int i = 0; i < 195; i++) clock.step(morning(i), i < 106 ? List.of(HOST) : BOTH);
        check(clock.step(morning(195), BOTH).winners().equals(Set.of(A,B)), "exactly half qualifies");
    }

    private static void forced() {
        for (var e : WorldEvent.values()) {
            var sandbox = new CompoundTag();
            var clock = new EventCalendar(sandbox, new Random(1), true);
            clock.force(e, HOST, morning(0), BOTH);
            for (int i = 1; i < 35; i++) clock.step(morning(i), i < 22 ? List.of(HOST) : BOTH);
            check(clock.step(morning(35), BOTH).winners().equals(Set.of(A)), "late participant " + e);
            check(!sandbox.contains("players") && clock.due() == 0 && !sandbox.contains("previous"), "no payouts " + e);
        }
    }
}
