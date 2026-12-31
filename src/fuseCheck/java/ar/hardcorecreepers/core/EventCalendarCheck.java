package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.EventCalendar.Visitor;
import ar.hardcorecreepers.core.EventCalendar.Window;
import java.io.*;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.phys.Vec3;
import static ar.hardcorecreepers.core.WorldEvent.*;

final class EventCalendarCheck {
    private static final UUID A = new UUID(1, 2), B = new UUID(3, 4);
    private static final Visitor HOST = new Visitor(A, 0, 60, 0, FOREST);
    private static final Visitor GUEST = new Visitor(B, 10, 65, 2, null);
    private static final List<Visitor> BOTH = List.of(HOST, GUEST);

    static void run() throws IOException {
        configuration();
        paintings();
        eventGoals();
        eventGoalIndex();
        chronicler();
        disabledFlash();
        activity();
        calendarRegressions();
        participationAndRecovery();
        selection();
        persistence();
        interruptions();
        forced();
        sandstorm();
        galeShot();
        stormVolley();
        roaming();
        toxicMist();
        visitors();
        depths();
        globalCombat();
        check(Seismic.damage(1,4,0)==2 && Seismic.damage(2,4,0)==3,"seismic conversion");
        check(Seismic.damage(1,50,0)==8 && Seismic.damage(2,50,0)==12,"seismic caps");
        check(Seismic.damage(1,50,.5)==4 && Seismic.damage(2,50,.5)==6 && Seismic.damage(2,50,1)==0,"linear falloff");
        check(Seismic.radius(1,8)==2 && Seismic.radius(2,8)==3 && Seismic.radius(1,30)==4 && Seismic.radius(2,30)==6,"seismic radii");
        System.out.println("Event engine: NBT reload, two participants, single winner, 8 isolated scenarios OK");
    }

    private static void paintings() throws IOException {
        long now = 34567;
        var h = new CompoundTag();
        check(!EventBook.canWithdraw(h, FOREST, now, true), "no replacement before encounter");
        EventCalendar.section(h, "encounters").putInt("forest", 2);
        check(!EventBook.canWithdraw(h, FOREST, now, true), "use earned copies first");
        EventBook.withdrawn(h, FOREST, now, false);
        check(EventBook.canWithdraw(h, FOREST, now, false), "no wait between earned copies");
        EventBook.withdrawn(h, FOREST, now + 10, false);
        h = reload(h);
        now += 10;
        check(EventBook.pictureDays(h, FOREST, now) == 7 && EventBook.pictureDays(h, FOREST, now+24000) == 6,
            "cooldown starts at last successful withdrawal");
        check(!EventBook.canWithdraw(h, FOREST, now + WorldDays.WEEK - 1, true), "one tick early");
        now += WorldDays.WEEK;
        check(EventBook.canWithdraw(h, FOREST, now, true), "week elapsed");
        EventBook.withdrawn(h, FOREST, now, true);
        check(!EventBook.canWithdraw(h, FOREST, now, true) && h.getInt("pictures_forest") == 2,
            "replacement resets timer without borrowing a future encounter");
        h.getCompound("encounters").putInt("forest", 3);
        check(EventBook.canWithdraw(h, FOREST, now, false), "new encounter during cooldown");
        h.getCompound("encounters").putInt("storm", 1);
        h.putInt("pictures_storm", 1);
        check(EventBook.canWithdraw(h, STORM, now, true), "legacy copy and independent timers");
    }

    private static void eventGoalIndex() throws IOException {
        var profiles = new VariantProfiles();
        var config = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
        config.set("events.worldEvents", true);
        net.neoforged.fml.config.InMemoryConfig.load(profiles.spec, config);
        var history = new CompoundTag();
        var book = new CompoundTag();
        EventGoal.append(history, profiles, book);
        int mask = book.getInt("eventMask");
        check(Arrays.equals(EventGoal.bookIds(mask, false).toArray(), new int[]{44,45,46,47,48,49,50,52,53,54,55,56,57}),
            "eight victories, four mastery goals and the collection in the book");
        check(Arrays.equals(EventGoal.bookIds(mask, true).toArray(), new int[]{58,59,60})
            && !book.contains("58") && !book.contains("59") && !book.contains("60"), "locked secrets only expose their slots");
        for (var goal : EventGoal.values()) {
            if (goal.victory()) EventCalendar.section(history, "wins").putInt(goal.event.id(), 1);
            else if (goal != EventGoal.CHRONICLER) goal.record(history, 27);
        }
        check(Chronicler.complete(history, profiles, "Alex", 27), "collection from old wins");
        history.putBoolean("claimed_storm", true);
        history.putBoolean("paid_return", true);
        history.putBoolean("paid_vortex", true);
        book = new CompoundTag();
        book.putInt("completed", 43);
        book.putInt("pending", 1);
        EventGoal.append(reload(history), profiles, book);
        check(book.getInt("completed") == 59 && book.getInt("pending") == 14, "combined bestiary counts");
        check(book.getCompound("52").getInt("levels")==8 && book.getCompound("52").getInt("lapis")==24
            && book.getCompound("56").getInt("levels")==9 && book.getCompound("60").getInt("levels")==10,
            "collapse defaults");
        var reduced = new VariantProfiles();
        var disabled = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
        disabled.set("events.worldEvents", true);
        disabled.set("events.collapse", false);
        net.neoforged.fml.config.InMemoryConfig.load(reduced.spec, disabled);
        int without = EventGoal.bookMask(history,reduced);
        check(Integer.bitCount(without)==13 && (mask ^ without)==(EventGoal.COLLAPSE_WIN.bit()
            | EventGoal.MAKE_WAY.bit() | EventGoal.OFFBEAT.bit()),"disabled collapse hides exactly three entries");
        check(EventGoal.bookMask(reload(history),profiles)==mask,"restoring the event preserves earned entries");
        for (var goal : EventGoal.values()) {
            var entry = book.getCompound(Integer.toString(goal.id));
            check(entry.contains("day") && entry.getInt("progress") == (goal == EventGoal.CHRONICLER ? 8 : 1)
                && entry.getBoolean("paid") == Set.of(49,54,58).contains(goal.id), "journal entry " + goal.id);
        }
    }

    private static VariantProfiles calendar(boolean enabled, EnumSet<WorldEvent> available, boolean disableStorm) {
        var profiles = new VariantProfiles();
        var config = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
        config.set("events.worldEvents", enabled);
        for (var event : values()) config.set("events." + event.id(), available.contains(event));
        if (disableStorm) config.set("tempestad.enabled", false);
        net.neoforged.fml.config.InMemoryConfig.load(profiles.spec, config);
        return profiles;
    }

    private static void chronicler() throws IOException {
        var all = calendar(true, EnumSet.allOf(WorldEvent.class), false);
        var off = calendar(false, EnumSet.allOf(WorldEvent.class), false);
        var none = calendar(true, EnumSet.noneOf(WorldEvent.class), false);
        var reduced = calendar(true, EnumSet.of(SAND, FOREST, STORM, COLLAPSE), true);
        check(EventGoal.chroniclerPossible(all) && EventGoal.chroniclerPossible(reduced)
            && !EventGoal.chroniclerPossible(none) && !EventGoal.chroniclerPossible(off),
            "unearned Chronicler needs an active calendar with attainable events");
        var h = new CompoundTag();
        check(!Chronicler.complete(h, none, "Alex", 1) && EventGoal.bookMask(h, none) == 0,
            "empty list cannot grant Chronicler");
        EventBook.award(h, FOREST);
        EventCalendar.section(h, "encounters").putInt("forest", 10);
        check(!Chronicler.complete(h, reduced, "Alex", 2) && Chronicler.entry(h, reduced).getInt("progress") == 0,
            "no credit for encounters or powers");
        var order = List.of(FOREST, SAND, MIST, DEPTHS, VISITORS, STORM, HORIZON, COLLAPSE);
        for (int i = 0; i < order.size(); i++) {
            var e = order.get(i);
            EventCalendar.section(h, "wins").putInt(e.id(), 10);
            Chronicler.firstWin(h, e, 20 + i / 2);
            Chronicler.firstWin(h, e, 80);
            var entry = Chronicler.entry(h, all);
            check(entry.getInt("progress") == i + 1 && entry.getInt("target") == 8, "unique win count " + e);
            check(!Chronicler.complete(h, off, "Alex", 80), "calendar off cannot grant " + e);
            if (i < 7) check(!Chronicler.complete(h, all, "Alex", 80), "missing type " + e);
        }
        var limited = reload(h);
        check(Chronicler.complete(limited, reduced, "Alex", 80), "unavailable variants excluded");
        var signed = Chronicler.award(limited);
        check(signed.getInt("target") == 2 && signed.getInt("progress") == 2
            && Chronicler.order(signed).equals(List.of(FOREST, SAND)) && signed.getCompound("firstWin").size() == 2,
            "only two available types on signed certificate");
        check(Chronicler.complete(h, all, "Alex", 80) && Chronicler.order(Chronicler.award(h)).equals(order),
            "full collection in first-win order including ties");
        var complete = Chronicler.entry(reload(h), reduced);
        check(complete.getInt("target") == 8 && complete.getInt("levels") == 20 && complete.getBoolean("items")
            && complete.getCompound("firstWin").getInt("collapse") == 23, "signed collection survives reduced calendar");
        signed.putBoolean("paid", true);
        signed.putBoolean("viewed", true);
        for (var profiles : List.of(all, off, reduced, none)) {
            var restored = reload(limited);
            check(!Chronicler.complete(restored, profiles, "Steve", 81)
                && Chronicler.entry(restored, profiles).equals(signed)
                && EventGoal.CHRONICLER.paid(restored) && (EventGoal.bookMask(restored, profiles) & EventGoal.CHRONICLER.bit()) != 0,
                "no new edition, animation or payment after reload");
        }
        System.out.println("Chronicler: 8/8, 2/2, disabled, empty, tied dates and immutable edition OK");
    }

    private static void disabledFlash() {
        for (String option : List.of("abilityRange","flashTicks")) {
            var profiles = new VariantProfiles();
            var config = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
            config.set("events.worldEvents",true);
            config.set("flashbang.abilities."+option,0);
            net.neoforged.fml.config.InMemoryConfig.load(profiles.spec,config);
            var history = new CompoundTag();
            var book = new CompoundTag();
            EventGoal.append(history,profiles,book);
            check(book.contains("54") && (book.getInt("eventMask") & EventGoal.LIGHT.bit())==0,
                "disabled flash hides only the unearned secret: "+option);
            EventGoal.LIGHT.record(history,18);
            book = new CompoundTag();
            EventGoal.append(history,profiles,book);
            check(book.getCompound("59").getInt("day")==18 && (book.getInt("eventMask") & EventGoal.LIGHT.bit())!=0,
                "earned secret survives disabled flash: "+option);
        }
    }

    private static void eventGoals() throws IOException {
        var goals = new HashSet<Integer>();
        var profiles = new VariantProfiles();
        var config = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
        config.set("events.worldEvents", true);
        config.set("events.mist", false);
        net.neoforged.fml.config.InMemoryConfig.load(profiles.spec, config);
        check(!EventGoal.available(profiles).contains(MIST), "disabled phenomenon");
        var book = new CompoundTag();
        EventGoal.append(new CompoundTag(), profiles, book);
        check(!book.contains("46") && EventGoal.bookIds(book.getInt("eventMask"), false).count() == 12,
            "disabled phenomenon omitted from the book");
        for (var goal : EventGoal.values()) {
            check(goals.add(goal.id) && EventGoal.find(goal.id) == goal, "unique event goal");
            String path = "/data/hc5core/advancement/events/" + goal.path + ".json";
            try (var in = EventCalendarCheck.class.getResourceAsStream(path)) {
                check(in != null, path);
                var json = com.google.gson.JsonParser.parseReader(new InputStreamReader(in,
                    java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                var display = json.getAsJsonObject("display");
                check(display.get("hidden").getAsBoolean() == goal.secret(), "secret visibility");
                var icon = display.getAsJsonObject("icon");
                check(icon.get("id").getAsString().equals("hc5core:bestiary")
                    && icon.getAsJsonObject("components").get("minecraft:custom_model_data").getAsInt() == goal.id,
                    "event advancement must use its bestiary sprite: " + goal.path);
                check(json.get("parent").getAsString().equals("hc5core:events/" +
                    (goal.victory() || goal == EventGoal.CHRONICLER ? "root" : goal.event.id())), "parallel victories, related powers");
                check(!json.has("rewards"), "no second vanilla reward");
            }
            if (goal == EventGoal.CHRONICLER) continue;
            var h = new CompoundTag();
            EventBook.award(h, goal.event);
            check(goal.day(h) == 0, "test equipment alone is not a win");
            if (goal.victory()) {
                EventCalendar.section(h, "wins").putInt(goal.event.id(), 2);
                EventCalendar.section(h, "firstWin").putInt(goal.event.id(), 27);
                check(goal.entry(h, profiles).getInt("lapis") == (goal.event == COLLAPSE ? 24 : goal.event.legendary() ? 16 : 8), "victory cost");
            } else {
                goal.record(h, 27);
                goal.record(h, 29);
            }
            check(goal.day(h) == 27 && !goal.paid(h), "keep first completion");
            h.putBoolean(goal.victory() ? "claimed_" + goal.event.id() : "paid_" + goal.path, true);
            check(goal.entry(reload(h), profiles).getBoolean("paid"), "one claim across pages after reload");
        }
        check(goals.equals(Set.of(44,45,46,47,48,49,50,52,53,54,55,56,57,58,59,60)), "eight events, stable journal IDs");
        var h = new CompoundTag();
        h.putBoolean("chainMaster", true);
        check(EventGoal.CHAIN.paid(h) && EventGoal.CHAIN.day(h) > 0, "old automatic chain payout");
        var path = new SoulThread.Path("overworld", new net.minecraft.nbt.ListTag());
        for (int i = 0; i <= 255; i++) path.record(new net.minecraft.core.BlockPos(i, 60, 0), 2048);
        path.toggleGuide();
        check(!path.returning, "short route");
        path.toggleGuide();
        path.record(new net.minecraft.core.BlockPos(256,60,0),2048);
        path.toggleGuide();
        check(path.returning, "256 blocks with guide");
        path.toggleGuide();
        check(!path.returning, "guide switched off");
        // Returning to the same junction must restore the exact distance, including at the threshold.
        var loop = new SoulThread.Path("overworld", new net.minecraft.nbt.ListTag());
        for (int i=0; i<=13; i++) loop.record(new net.minecraft.core.BlockPos(i,60,0),2048);
        for (int i=1; i<=172; i++) loop.record(new net.minecraft.core.BlockPos(13+i,60,i),2048);
        for (int i=171; i>=0; i--) loop.record(new net.minecraft.core.BlockPos(13+i,60,i),2048);
        for (int i=14; i<=255; i++) loop.record(new net.minecraft.core.BlockPos(i,60,0),2048);
        loop.toggleGuide();
        check(!loop.returning,"removed detour does not count toward 256");
        loop.record(new net.minecraft.core.BlockPos(256,60,0),2048);
        check(!loop.returning,"early guide activation does not arm the return later");
        loop.toggleGuide();
        loop.toggleGuide();
        check(loop.returning && loop.length==256,"exactly 256 after trimming a diagonal detour: "+loop.length);
        System.out.println("Event achievements: " + goals.size() + " entries, legacy rewards, secrets, routes and painting cooldowns OK");
    }

    private static void configuration() throws IOException {
        var legacyConfig = new VariantProfiles();
        var prior = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
        prior.set("events.worldEvents", false);
        net.neoforged.fml.config.InMemoryConfig.load(legacyConfig.spec, prior);
        check(!legacyConfig.events.enabled.get(), "preserve disabled calendar in existing config");
        for (var event : values())
            check(legacyConfig.events.forEvent(event).protectBlocks.get() == (event == VISITORS), "terrain defaults " + event);
        var profiles = new VariantProfiles();
        var server = com.electronwill.nightconfig.core.CommentedConfig.inMemory();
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
        server.set(path + "protectBlocks", true);
        server.set("events.eventRules.visitors.protectBlocks", false);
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
            check(options.protectBlocks.get() == (e == FOREST), "independent block protection " + e);
            check(options.ranks() == (e.global() && !e.legendary() ? 2 : 3), "rank count " + e);
            check(options.price(0, 1).equals(EventSettings.Price.FREE), "free credit " + e);
            check(options.price(0, 0).xp() == (e.legendary() ? 8 : e.global() ? 10 : 5), "base cost " + e);
            check(options.reward().xp() == (e.legendary() ? 6 : e.global() ? 8 : 3), "bonus " + e);
        }
        var horizon = settings.forEvent(HORIZON);
        check(horizon.maxDepth.get()==20 && horizon.ordinaryLimit.get()==10 && horizon.slots(0,1,0)==8,
            "Horizon surface, monster and wave budgets");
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
        var window = new Window(11, 240000, true, EnumSet.of(FOREST), schedule);
        check(clock.step(window, BOTH).phase().equals("warning") && clock.remaining() == 6, "custom clock");
        check(clock.blocksSleep(20,60,0) && !clock.blocksSleep(21,60,0), "local sleep radius");
        clock = new EventCalendar(reload(data), new Random(4), false);
        EventCalendar.Notice end = null;
        for (int i=1;i<=6;i++) {
            var tick = new Window(11,240000 + 20*i,true,EnumSet.of(FOREST),schedule);
            end = clock.step(tick, i < 5 ? List.of(HOST) : BOTH);
            if (i == 2) check(clock.localAt(20,60,0) == FOREST && clock.localAt(21,60,0) == null,
                "custom area after reload");
        }
        check(end != null && end.winners().equals(Set.of(A)) && clock.due() == 23
            && !clock.blocksSleep(0,60,0), "75 percent participation, next date, sleep cleanup");
        clock = new EventCalendar(ready(), new Random(9), false);
        var day = new Window(60, 1440000, true, EnumSet.of(STORM), schedule);
        check(clock.step(day,BOTH).event() == STORM && clock.remaining() == 90, "global chance and duration cap");
        check(clock.blocksSleep(900,60,0), "global sleep");
        check(clock.step(new Window(60,1440020,true,EnumSet.noneOf(WorldEvent.class),schedule),BOTH)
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
        System.out.println("Event configuration: legacy TOML, 8 rule sets, custom timing, rewards and reload OK");
    }

    private static void depths() throws IOException {
        var data=ready();
        var clock=new EventCalendar(data,new Random(4),false);
        var people=List.of(new Visitor(A,0,60,0,DEPTHS),GUEST);
        for (int t=0;t<=195;t++) {
            clock.step(new Window(18,409000L+20L*t,true,EnumSet.of(DEPTHS)),people);
            if (t==60) {
                clock.markSecret(A, EventGoal.LIGHT);
                clock.markSecret(B, EventGoal.LIGHT);
                clock.died(B);
                clock=new EventCalendar(reload(data),new Random(4),false);
            }
            check(clock.localAt(0,60,0)==(t>=15 && t<195 ? DEPTHS : null),"depths window");
        }
        check(clock.player(A).getInt("learned_depths")==1 && !clock.player(B).contains("learned_depths"),
            "only the survivor receives Soul Thread");
        check(EventGoal.LIGHT.day(clock.player(A)) == 18 && EventGoal.LIGHT.day(clock.player(B)) == 0,
            "ghost secret persists through reload only for survivor");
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
            check(StormRules.strikeFloor(clock.stormPhase())==(i<200?4:6),"storm armor floor");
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
            check(r == 16 + (int)Math.floor(8*t) && r<=24, "growing horizon");
            check(GlobalCombat.radius(HORIZON,40,t)==24, "cap above configured base");
            check(GlobalCombat.pullFactor(HORIZON, r, r, t) > GlobalCombat.pullFactor(HORIZON, 2, r, t), "faster at rim");
            int expected=16+(int)Math.round(16*t);
            check(GlobalCombat.radius(COLLAPSE,16,t)==expected && GlobalCombat.radius(COLLAPSE,40,t)==expected, "collapse growth");
            check(GlobalCombat.radius(null,16,t)==16 && GlobalCombat.radius(STORM,20,t)==20, "distinct fields");
        }
        check(GlobalCombat.radius(COLLAPSE,16,-.1)==16 && GlobalCombat.radius(COLLAPSE,16,1.1)==32,"collapse limits");
        check(GlobalCombat.power(10,false,false)==12.5 && GlobalCombat.power(8,true,false)==12, "collapse radius");
        check(GlobalCombat.power(8,true,true)==24 && GlobalCombat.power(32,true,true)==64, "largest blast and cap");
        check(GlobalCombat.creeperDamage(6)==9 && GlobalCombat.environmentalDamage(16)==48
            && GlobalCombat.environmentalDamage(2)==6,"direct and environmental electricity");
        check(GlobalCombat.blastArmorFactor(-1)==1 && GlobalCombat.blastArmorFactor(0)==1
            && Math.abs(GlobalCombat.blastArmorFactor(4)-.84)<.001
            && Math.abs(GlobalCombat.blastArmorFactor(16)-.36)<.001
            && GlobalCombat.blastArmorFactor(100)==GlobalCombat.blastArmorFactor(16),"specialized armor limits");
        for(float normal : new float[]{7,8,10,32}) for(int type=0;type<3;type++) {
            float boosted=GlobalCombat.power(normal,type!=0,type==2);
            for(float impact : new float[]{0,.1f,.5f,1}) {
                float factor=7*(impact*impact+impact);
                check(Math.abs(GlobalCombat.blastDamage(1+factor*boosted,normal,boosted)-1.5*(1+factor*normal))<.001,
                    "normalize explosion before mitigation");
            }
        }
        check(GlobalCombat.turn(.6,.5)==0 && GlobalCombat.turn(4,.5)>1.2 && GlobalCombat.turn(4,.5)<Math.PI/2
            && GlobalCombat.turn(4,1)<.7,"spiral then contract");
        check(GlobalCombat.chargeInterval(80)==64, "25 percent more frequent");
        check(GlobalCombat.blastDamage(281,8,20)==169.5 && GlobalCombat.blastDamage(0,8,20)==0, "1.5x ordinary damage exactly once");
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
            clock.step(new Window(18,421600L+20L*t,true,EnumSet.of(VISITORS)),people);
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
        for (int t=0;t<=35;t++) clock.step(new Window(18,421600L+20L*t,true,EnumSet.of(VISITORS)),people);
        check(clock.step(new Window(19,432000L,true,EnumSet.of(VISITORS)),people).phase().equals("cancel")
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
            clock.step(new Window(15,337000L+20L*t,true,EnumSet.of(MIST)),visitors);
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

    private static void roaming() throws IOException {
        var data=ready();
        var clock=new EventCalendar(data,new Random(7),false);
        clock.step(morning(0),BOTH);
        for(int t=1;t<=120;t++) {
            List<Visitor> group=t>60 && t<90 || t>90 ? List.of()
                : List.of(new Visitor(A,10*t,60,0,FOREST),new Visitor(B,9000,60,0,null));
            clock.followBiome(group);
            clock.step(morning(t),group);
            if(t==60) {
                check(clock.localAt(600,60,0)==FOREST && clock.localAt(0,60,0)==null,"moving zone");
                check(!clock.participating(B),"no distant join");
                clock=new EventCalendar(reload(data),new Random(7),false);
            }
            if(t==90) check(clock.localAt(900,60,0)==FOREST,"return after 29 s");
            check((clock.current()==FOREST)==(t<120),"30 s biome grace "+t);
        }
    }

    private static void stormVolley() throws IOException {
        var history = new CompoundTag();
        check(StormChain.ready(history, 3, 0), "fresh bow can fire on day one");
        history.putLong("chainAt", 100);
        history.putLong("chainVolley", 96);
        history = reload(history);
        check(!StormChain.ready(history, 149, 148), "cooldown survives reload and weapon changes");
        check(StormChain.ready(history, 150, 148), "50 ticks since impact");
        check(!StormChain.ready(history, 200, 96), "same volley cannot activate twice");
        check(!StormChain.ready(history, 200, 95), "older arrow cannot revive a spent volley");
    }

    private static void galeShot() throws IOException {
        var shot = new CompoundTag();
        shot.putUUID("shooter", A);
        shot.putDouble("x", 50);
        shot.putDouble("y", 70);
        shot.putDouble("z", -8);
        var edge = new Vec3(56, 70, 0);
        check(!BestiaryGoals.galeHit(shot, A, edge), "ordinary arrow");
        shot.putBoolean("gale", true);
        shot = reload(shot);
        check(!BestiaryGoals.galeHit(shot, B, edge), "arrow belongs to the shooter");
        check(!BestiaryGoals.galeHit(shot, A, new Vec3(59.999, 70, -8)), "under ten blocks");
        check(BestiaryGoals.galeHit(shot, A, edge), "exactly ten blocks from launch");
    }

    private static void sandstorm() throws IOException {
        var data = ready();
        var clock = new EventCalendar(data, new Random(4), false);
        var visitors = List.of(new Visitor(A, 0, 60, 0, SAND), GUEST);
        for (int t=0; t<=195; t++) {
            var window = new Window(11, 240000L + 20L*t, true, EnumSet.of(SAND));
            clock.step(window, visitors);
            if (t<195) check(clock.regionalOffset()==t,"regional score alignment after reload "+t);
            if (t==14 || t==195) check(clock.sandReinforcement(true,true)==null, "no off-event reinforcement");
            if (t==15) {
                clock.markSecret(A, EventGoal.VORTEX);
                clock.markSecret(B, EventGoal.VORTEX);
                check(EventGoal.VORTEX.day(clock.player(A)) == 0, "wait for victory");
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
        check(EventGoal.VORTEX.day(clock.player(A)) == 11 && EventGoal.VORTEX.day(clock.player(B)) == 0,
            "vortex belongs to the winning player");
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    private static Window morning(int seconds) {
        return new Window(11, 240000L + 20L * seconds, true, EnumSet.of(FOREST));
    }

    private static CompoundTag ready() {
        var data = new CompoundTag();
        data.putInt("due", 11);
        return data;
    }

    static CompoundTag reload(CompoundTag data) throws IOException {
        var output = new ByteArrayOutputStream();
        NbtIo.write(data, new DataOutputStream(output));
        return NbtIo.read(new DataInputStream(new ByteArrayInputStream(output.toByteArray())));
    }

    private static void activity() throws IOException {
        var sample = new EventActivity();
        var pos = new net.minecraft.core.BlockPos(0,64,0);
        check(sample.activeDistance(pos,50000,1)==0,"login has no prior distance");
        for (int i=1;i<90;i++) check(sample.activeDistance(pos,50000,1)==0,"idle grace");
        check(sample.activeDistance(pos,50000,1)==-1,"90 seconds inactive");
        check(sample.activeDistance(pos,50000,2)==0,"action resumes activity");
        check(sample.activeDistance(pos.offset(32,0,0),52000,3)==-1,"teleport excluded");
        check(sample.activeDistance(pos.offset(33,0,0),52100,4)==100,"no deferred jump credit");
        check(new EventActivity().activeDistance(pos,99000,5)==0,"new sample after sleep or logout");
        var state = new CompoundTag();
        state.putLong("bed", 123);
        EventActivity.progress(state,127,false,0,null,0);
        for (int i = 2; i <= 599; i++) check(EventActivity.progress(state, 128, false, 0, null, 0) == null, "home early");
        check(EventActivity.progress(state, 129, false, 300, FOREST, 1) == null && !state.contains("travel"), "buffer");
        check(EventActivity.progress(state,144,false,300,FOREST,1)==null && state.getInt("outside")==0,"outer buffer");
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

    private static void calendarRegressions() throws IOException {
        var failures = new ArrayList<String>();
        var lucky = new Random(1) { @Override public int nextInt(int max) { return 0; } };
        {
            var data=ready();
            var clock=new EventCalendar(data,lucky,false);
            var wins=EventCalendar.section(clock.player(A),"wins");
            wins.putInt("storm",1);
            wins.putInt("horizon",1);
            var options=EnumSet.of(COLLAPSE,HORIZON,STORM);
            long dusk=49*24000L+12000;
            var night=new Window(50,dusk,true,options);
            check(clock.step(night,BOTH).event()==COLLAPSE && clock.blocksSleep(900,64,0),"collapse at dusk");
            for(int t=1;t<=600;t++) {
                if(t==8 || t==312) {
                    data=reload(data);
                    clock=new EventCalendar(data,lucky,false);
                }
                var notice=clock.step(new Window(50+t/600,dusk+20*t,true,options),BOTH);
                if(t<30) check(clock.combat()==null,"collapse presage");
                if(t==30) check(clock.combat()==COLLAPSE && clock.remaining()==570,"collapse warning");
                if(t==31) {
                    clock.markSecret(A,EventGoal.OFFBEAT);
                    check(!data.getCompound("episode").getCompound("secret").contains(B.toString())
                        && EventGoal.OFFBEAT.day(clock.player(A))==0,"only the runner is pending");
                    clock.markSecret(B,EventGoal.OFFBEAT);
                }
                if(t==300) clock.died(B);
                if(t<600) check(clock.blocksSleep(0,0,0),"block sleep until dawn");
                else check(notice.winners().equals(Set.of(A)) && !clock.blocksSleep(0,0,0),"collapse dawn");
            }
            check(EventGoal.OFFBEAT.day(clock.player(A))==51 && EventGoal.OFFBEAT.day(clock.player(B))==0,
                "escape survives reload, death voids it");
            check(clock.player(A).getInt("learned_collapse")==1 && clock.player(A).getCompound("wins").getInt("collapse")==1
                && clock.player(B).getInt("learned_collapse")==0 && clock.player(B).getCompound("deaths").getInt("collapse")==1
                && data.getInt("count_collapse")==1 && clock.due()==55,"collapse awards once");
            data=ready();
            clock=new EventCalendar(data,lucky,false);
            EventCalendar.section(clock.player(A),"wins").putInt("storm",1);
            EventCalendar.section(clock.player(A),"wins").putInt("horizon",1);
            clock.step(night,BOTH);
            for (int t=1;t<=600;t++) {
                clock.step(new Window(50+t/600,dusk+20*t,true,options),BOTH);
                if (t==5 || t==30) clock.markSecret(t==5 ? B : A,EventGoal.OFFBEAT);
            }
            check(EventGoal.COLLAPSE_WIN.day(clock.player(A))>0 && EventGoal.COLLAPSE_WIN.day(clock.player(B))>0
                && EventGoal.OFFBEAT.day(clock.player(A))>0 && EventGoal.OFFBEAT.day(clock.player(B))==0,
                "two survivors, only one valid escape");
            data=ready();
            clock=new EventCalendar(data,lucky,false);
            EventCalendar.section(clock.player(A),"wins").putInt("storm",1);
            EventCalendar.section(clock.player(A),"wins").putInt("horizon",1);
            clock.step(night,BOTH);
            EventCalendar.Notice end=null;
            for(int t=1;t<=30;t++) end=clock.step(new Window(50,dusk+20*t,true,options),List.of(GUEST));
            check(end.phase().equals("cancel") && clock.due()==11 && !data.contains("previous"),"qualified player left");
            var miss=new Random(1) {
                int rolls;
                @Override public int nextInt(int bound) { rolls++; return 1; }
            };
            data=ready();
            clock=new EventCalendar(data,miss,false);
            EventCalendar.section(clock.player(A),"wins").putInt("storm",1);
            EventCalendar.section(clock.player(A),"wins").putInt("horizon",1);
            data.putInt("legendAfter",55);
            clock.step(new Window(50,dusk-12000,true,options),BOTH);
            clock=new EventCalendar(reload(data),miss,false);
            check(clock.step(night,BOTH)==null && miss.rolls==1,"one percent miss never rerolled");
            check(!unlocked(49,WorldDays::unlock,EnumSet.allOf(WorldEvent.class)).contains(COLLAPSE),"day 49");
            for(var dependency:List.of(HORIZON,STORM,COLLAPSE)) {
                var allowed=EnumSet.allOf(WorldEvent.class);
                allowed.remove(dependency);
                check(!unlocked(50,WorldDays::unlock,allowed).contains(COLLAPSE),"missing "+dependency);
            }
        }
        var data = ready();
        var rolls = new Random(1) {
            int attempts;
            @Override public int nextInt(int bound) { return attempts++ == 0 ? 99 : 0; }
        };
        var clock = new EventCalendar(data, rolls, false);
        clock.step(new Window(51,1200000,true,EnumSet.of(HORIZON)), BOTH);
        clock = new EventCalendar(reload(data), rolls, false);
        clock.step(new Window(51,1212000,true,EnumSet.of(HORIZON)), BOTH);
        if (rolls.attempts != 1 || clock.current() != null) failures.add("night rerolled after reload");
        var cancelled = new Random(1) {
            int attempts;
            @Override public int nextInt(int bound) { return bound==100 && attempts++ == 0 ? 99 : 0; }
        };
        data=ready();
        clock=new EventCalendar(data,cancelled,false);
        var available=EnumSet.of(HORIZON,FOREST);
        clock.step(new Window(51,1200000,true,available), BOTH);
        check(clock.current()==FOREST,"local fallback after failed night roll");
        clock.cancel();
        clock=new EventCalendar(reload(data),cancelled,false);
        clock.step(new Window(51,1212000,true,available), BOTH);
        check(cancelled.attempts==1 && clock.current()==FOREST,"no reroll after cancelled local warning");

        data = ready();
        clock = new EventCalendar(data, lucky, false);
        for (int t=0;t<=195;t++) {
            if (t==40) clock.died(B);
            clock.step(morning(t), t<50 ? List.of(HOST) : BOTH);
        }
        if (clock.player(B).getCompound("wins").getInt("forest") != 1)
            failures.add("death before joining");
        data = ready();
        clock = new EventCalendar(data, lucky, false);
        for (int t=0;t<=40;t++) {
            var group = t<5 ? BOTH : List.<Visitor>of();
            clock.followBiome(group);
            clock.step(morning(t), group);
        }
        if (clock.current()!=null || clock.due()!=11 || data.contains("count_forest"))
            failures.add("empty warning spent next date");
        check(failures.isEmpty(), "calendar regressions " + failures);
    }

    private static void participationAndRecovery() throws IOException {
        for (int seconds : new int[]{89, 90}) {
            var data = ready();
            var clock = new EventCalendar(data, new Random(4), false);
            EventCalendar.Notice end = null;
            for (int t=0;t<=195;t++) {
                end = clock.step(morning(t), t > 195 - seconds ? BOTH : List.of(HOST));
                if (t==150) clock = new EventCalendar(reload(data),new Random(4),false);
            }
            check(end.winners().contains(B) == (seconds==90), "minimum active seconds " + seconds);
            check(clock.player(B).getCompound("encounters").getInt("forest")==1,
                "one encounter even below the participation threshold");
        }
        var data = ready();
        var clock = new EventCalendar(data,new Random(7),false);
        for (int t=0;t<=35;t++) {
            var group = t>=10 && t<29 ? List.<Visitor>of() : BOTH;
            clock.followBiome(group);
            clock.step(morning(t),group);
            if (t==20) {
                check(clock.due()==11 && clock.localAt(0,60,0)==null, "wait during empty omen");
                data=reload(data);
                clock=new EventCalendar(data,new Random(7),false);
            }
            if (t==29) check(clock.remaining()==180 && data.getInt("count_forest")==1,"return starts once");
        }
        check(clock.reinforcementDue(5) && !clock.reinforcementDue(5),"initial reinforcement");
        clock = new EventCalendar(reload(data),new Random(4),false);
        for(int i=0;i<3;i++) check(!clock.reinforcementDue(5),"no extra reinforcement on restart");
        check(clock.reinforcementDue(5),"remaining cooldown preserved");
        clock.retryReinforcement();
        check(!clock.reinforcementDue(5) && !clock.reinforcementDue(5) && clock.reinforcementDue(5),
            "short retry after unsuccessful regional reinforcement");
        clock.cancel();
        check(!clock.player(A).contains("wins"), "administrative cancellation");

        {
            var e = COLLAPSE;
            data=ready();
            clock=new EventCalendar(data,new Random(4),false);
            clock.begin(e,HOST,new Window(51,1212000,true,EnumSet.of(e)),BOTH);
            data.getCompound("episode").putBoolean("manualEncounter",true);
            EventCalendar.Notice end=null;
            for (int t=1;t<=600;t++) {
                end=clock.step(new Window(51,1212000+t*20,true,EnumSet.of(e)),BOTH);
                if(t==clock.warning()+10) {
                    check(clock.current()==e && clock.combat()==COLLAPSE,"lab available "+e);
                    clock.markSecret(A,EventGoal.OFFBEAT);
                    check(!data.getCompound("episode").contains("secret"),"no escape credit in preview");
                    clock.died(B);
                }
            }
            check(end != null && end.phase().equals("end") && end.winners().isEmpty() && !data.contains("players")
                && clock.due()==11 && !data.contains("previous"), "isolated preview "+e);
        }
        System.out.println("Calendar regressions: previews, night roll, empty omen, 89/90 seconds and cooldown reload OK");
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
        var win = new Window(51, 1200000, true, EnumSet.of(COLLAPSE, FOREST));
        var lucky = new Random(1) { @Override public int nextInt(int max) { return 0; } };
        var rare = ready();
        clock = new EventCalendar(rare, lucky, false);
        EventCalendar.section(clock.player(A), "wins").putInt("storm", 2);
        EventCalendar.section(clock.player(B), "wins").putInt("horizon", 1);
        check(!EventCalendar.qualified(COLLAPSE,clock.player(A).getCompound("wins"))
            && !EventCalendar.qualified(COLLAPSE,clock.player(B).getCompound("wins")), "no pooled wins");
        check(clock.step(win, BOTH).event() == FOREST, "do not pool wins or repeat same kind");
        clock.cancel();
        check(clock.step(win, BOTH) == null, "no reroll in same window");
        rare = ready();
        clock = new EventCalendar(rare, lucky, false);
        var wins = EventCalendar.section(clock.player(A), "wins");
        wins.putInt("storm", 1);
        wins.putInt("horizon", 1);
        check(EventCalendar.qualified(COLLAPSE,wins), "both legendary wins on one player");
        var playable = EnumSet.of(COLLAPSE, HORIZON, FOREST);
        rare.putInt("legendAfter",55);
        check(clock.step(new Window(51,1200000,true,playable), BOTH) == null
            && rare.getString("reserved").equals("collapse"), "reserve playable dusk");
        clock = new EventCalendar(reload(rare), new Random(36), false);
        check(clock.step(new Window(51,1212000,true,playable), BOTH).event() == COLLAPSE,
            "reserved night survives reload");
        check(clock.step(new Window(51, 1212020, true, EnumSet.noneOf(WorldEvent.class)), BOTH)
            .phase().equals("cancel"), "disabled while active");
        var day24 = new Window(24, 552000, true, EnumSet.of(STORM));
        clock = new EventCalendar(ready(), lucky, false);
        check(clock.step(day24, BOTH).event() == STORM, "eligible storm");
        for(int second=1;second<=599;second++) {
            var notice=clock.step(new Window(24,552000+20L*second,true,EnumSet.of(STORM)),BOTH);
            if(second<15) check(clock.combat()==null,"no storm during warning");
            if(second==15) check(clock.stormPhase()==1 && clock.remaining()==584,"storm starts after 15 s");
            if(second<599) {
                int segment=second<15 ? 0 : 1+(second-15)/117;
                int start=segment==0 ? 0 : 15+117*(segment-1);
                check(clock.stormPhase()==segment && clock.stormPhaseElapsed()==second-start,"storm music sync "+second);
            }
            if(second==310) clock.died(B);
            if(second==599) check(notice!=null && notice.winners().equals(Set.of(A)),"storm ends before dusk");
        }
        check(clock.player(A).getInt("learned_storm")==1 && clock.player(B).getInt("learned_storm")==0,
            "only surviving participants learn Storm Chain");
        check(clock.combat()==null && clock.stormPhase()==0,"no lingering storm");
        long dusk = 26*24000L + 12000;
        var horizonNight = new Window(27, dusk, true, EnumSet.of(HORIZON));
        check(HorizonTimeline.TRAVEL_TICKS==8 && HorizonTimeline.WARNING==100,"independent travel and suction");
        check(HorizonTimeline.SEPARATION>=12 && HorizonTimeline.CORE==1,"clear gap and core");
        for(int age=0;age<=HorizonTimeline.END;age++) {
            double radius=HorizonTimeline.wellRadius(age);
            check(radius>=3 && radius<=5 && radius>=HorizonTimeline.wellRadius(age-1),"well growth");
            if(age>=40) check(radius==5,"maximum well radius");
        }
        check(!HorizonTimeline.crush(19) && HorizonTimeline.crush(20) && !HorizonTimeline.crush(21)
            && HorizonTimeline.crush(35),"core grace and damage cadence");
        var longLift=new HorizonTimeline.Lift(70,2.35,HorizonTimeline.hold(2,180,135));
        check(longLift.duration()==188 && longLift.y(0)==70 && longLift.y(188)==70,"lift and return");
        for (int i=14;i<174;i++)
            check(Math.abs(longLift.y(i)-72.35)<.19,"eight seconds suspended at tick "+i);
        check(HorizonTimeline.hold(2,180,0)==40 && HorizonTimeline.hold(3,240,80)==50
            && HorizonTimeline.hold(4,60,35)==60,"progressive holds");
        check(HorizonTimeline.hold(2,120,90)==160,"custom phase timing preserves long hold");
        var stateH = ready();
        clock = new EventCalendar(stateH, lucky, false);
        check(clock.step(horizonNight, BOTH).event() == HORIZON && clock.blocksSleep(900,0,0), "global sleep lock");
        int waves = 0;
        for (int second=1; second<=600; second++) {
            var notice = clock.step(new Window(27, dusk + second*20, true, EnumSet.of(HORIZON)), BOTH);
            if (second < 600) {
                int length = second<45 ? 45 : second<300 ? 255 : second<540 ? 240 : 60;
                int start = second<45 ? 0 : second<300 ? 45 : second<540 ? 300 : 540;
                check(clock.horizonPhaseLength()==length && clock.horizonPhaseRemaining()==start+length-second,
                    "score follows horizon phase after reload");
                int phase=clock.horizonPhase();
                check(HorizonTimeline.duration(phase)==new int[]{0,120,180,240,60}[phase],"Horizon recording length");
                int slot=HorizonTimeline.wellSlot(phase,length,second-start);
                if (phase==1 || second-start+23>length) check(slot==0,"quiet edges");
                if (second==65 || second==340 || second==420 || second==510 || second==542)
                    check(slot==1,"well volley at "+second);
                if (second==342 || second==544) check(slot==2,"flank portal");
                if (second==344 || second==546) check(slot==3,"opposite flank");
                for (int lead : new int[]{0,2}) {
                    int cue=switch(second+lead) {
                        case 15,30,45,109,236 -> 1;
                        case 300,380,460 -> 2;
                        case 540,560,575,585,590 -> 3;
                        case 595 -> 4;
                        default -> 0;
                    };
                    check(HorizonTimeline.pulse(phase,length,second-start+lead)==cue,
                        "Horizon cue and anticipation at "+second);
                }
            }
            if (second < 45) check(clock.combat()==null && clock.horizonPhase()==1, "45-second omen");
            if (second == 45) check(clock.combat()==HORIZON && clock.remaining()==555, "full night");
            if (second == 1 || second == 45 || second == 300 || second == 540)
                check(clock.horizonPhaseRemaining() == (second == 1 ? 44 : second == 45 ? 255 : second == 300 ? 240 : 60),
                    "Horizon phase countdown");
            if (second == 270) clock = new EventCalendar(stateH.copy(), lucky, false);
            if (second == 300) check(clock.horizonPhase()==3, "midnight");
            if (clock.horizonWave(0)) waves++;
            check(!clock.horizonWave(0), "no replay");
            if (second == 400) clock.died(B);
            if (second == 600) check(notice.winners().equals(Set.of(A)), "dawn");
        }
        check(waves==3 && clock.horizonPhase()==0 && !clock.blocksSleep(0,0,0), "three waves and cleanup");
        check(clock.player(A).getInt("learned_horizon")==1 && !clock.player(B).contains("learned_horizon"), "survival");
        for (var event : WorldEvent.values()) {
            var history = new CompoundTag();
            EventBook.award(history, event);
            check(history.getInt("learned_" + event.id()) == 1, "free rank I on first win " + event);
            history.putInt("used_" + event.id(), 1);
            EventBook.award(history, event);
            check(history.getInt("learned_" + event.id()) == 2 && history.getInt("used_" + event.id()) == 1,
                "second win adds another rank I " + event);
        }
        clock = new EventCalendar(ready(), lucky, false);
        clock.step(horizonNight, BOTH);
        for (int second=1; second<=721; second++) clock.step(horizonNight,BOTH);
        check(clock.current()==null && !clock.player(A).contains("learned_horizon"), "safety timeout");
        var cooling = ready();
        cooling.putInt("legendAfter", 31);
        clock = new EventCalendar(cooling, lucky, false);
        check(clock.step(day24, BOTH) == null, "shared legendary rest");
        check(WorldEvent.values().length == 8 && WorldEvent.find("moon") == null, "eight events");
        check(WorldEvent.fromPacket(7) == null && WorldEvent.fromPacket(8) == COLLAPSE, "legacy book packets");
        var legacy = ready();
        EventCalendar.section(legacy, "episode").putString("type", "moon");
        legacy.putString("reserved", "moon");
        legacy.putLong("reservedSlot", 101);
        var history = clock.player(A).copy();
        history.putInt("learned_sand", 2);
        EventCalendar.section(legacy, "players").put(A.toString(), history.copy());
        legacy = reload(legacy);
        check(EventCalendar.migrate(legacy), "mark migrated calendar dirty");
        legacy = reload(legacy);
        check(!EventCalendar.migrate(legacy), "retired preview migration is idempotent");
        clock = new EventCalendar(legacy, lucky, false);
        check(!legacy.contains("episode") && !legacy.contains("reserved") && !legacy.contains("reservedSlot")
            && clock.due() == 11 && history.equals(legacy.getCompound("players").getCompound(A.toString())), "retired preview migration");
        check(clock.step(new Window(51, 1212000, true, EnumSet.of(HORIZON)), BOTH) != null && clock.current() == HORIZON,
            "retired preview does not block next night");
        var home = new Visitor(A, 128, 65, 0, VISITORS, 0, 64, 0);
        var beyond = new Visitor(B, 129, 65, 0, null);
        clock = new EventCalendar(ready(), lucky, false);
        var visitorNight = new Window(18, 420000, true, EnumSet.of(VISITORS));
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

    private static void interruptions() throws IOException {
        var saved = ready();
        var resumed = new EventCalendar(saved, new Random(123), false);
        resumed.step(morning(0), BOTH);
        for (int i = 1; i < 15; i++) resumed.step(morning(i), BOTH);
        saved = reload(saved);
        resumed = new EventCalendar(saved, new Random(124), false);
        check(resumed.step(morning(15), BOTH).phase().equals("start") && resumed.remaining() == 180,
            "restart one second before combat");
        int due = resumed.due();
        check(resumed.cancel().phase().equals("cancel") && resumed.cancel() == null, "cancel once");
        resumed = new EventCalendar(reload(saved), new Random(125), false);
        check(resumed.current() == null && resumed.due() == due && resumed.step(morning(16), BOTH) == null,
            "cancelled episode stays closed after reload");
        for (var player : java.util.List.of(A, B))
            check(!resumed.player(player).contains("wins") && !resumed.player(player).contains("learned_forest"),
                "cancelled combat grants no rewards");

        var clock = new EventCalendar(ready(), new Random(123), false);
        clock.step(morning(0), BOTH);
        check(clock.step(morning(10), BOTH).phase().equals("cancel") && clock.due() == 11, "time jump");
        clock = new EventCalendar(ready(), new Random(123), false);
        clock.step(morning(0), BOTH);
        for (int i = 1; i < 30; i++) {
            clock.followBiome(List.of());
            check(clock.step(morning(i), List.of())==null && clock.current()==FOREST, "grace from first second");
        }
        clock.followBiome(List.of());
        check(clock.step(morning(30), List.of()).phase().equals("cancel") && clock.due()==11, "empty region");
        clock = new EventCalendar(ready(), new Random(123), false);
        clock.player(A).putInt("walked",100000);
        clock.player(B).putInt("walked",50000);
        clock.step(morning(0), BOTH);
        var river = List.of(new Visitor(A, 5,60,0,null),GUEST);
        for (int i=1;i<=15;i++) {
            clock.followBiome(river);
            clock.step(morning(i),river);
        }
        check(clock.remaining()==180 && !clock.player(A).contains("walked")
            && clock.player(B).getInt("walked")==50000,"crossing a river only consumes the host trip");
        clock = new EventCalendar(ready(), new Random(123), false);
        var cave = new Visitor(A,0,60,0,DEPTHS);
        clock.begin(DEPTHS,cave,new Window(20,456000,true,EnumSet.of(DEPTHS)),List.of(cave));
        for(int i=1;i<15;i++) clock.step(new Window(20,456000+i*20,true,EnumSet.of(DEPTHS)),List.of());
        check(clock.step(new Window(20,456300,true,EnumSet.of(DEPTHS)),List.of()).phase().equals("cancel"),
            "empty fixed area");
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
