package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import ar.hardcorecreepers.core.EventCalendar.Visitor;
import ar.hardcorecreepers.core.EventCalendar.Window;

@EventBusSubscriber(modid = "hc5core")
public final class PhaseTwoRestart {
    private static boolean checked;
    private static Window window(int sec) {
        return new Window(20, 456000L + 20L * sec, true, false, EnumSet.of(WorldEvent.FOREST));
    }

    private static void beds(ServerLevel level) {
        var foot = new BlockPos(4, 70, 4);
        var head = foot.east();
        var other = foot.south(3);
        var bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
        for (var pos : List.of(foot,other)) {
            level.setBlock(pos.below(),Blocks.STONE.defaultBlockState(),2);
            level.setBlock(pos.east().below(),Blocks.STONE.defaultBlockState(),2);
            level.setBlock(pos,bed.setValue(BedBlock.PART,BedPart.FOOT),2);
            level.setBlock(pos.east(),bed.setValue(BedBlock.PART,BedPart.HEAD),2);
        }
        var state = new CompoundTag();
        EventActivity.bind(state,level,foot);
        state.putInt("home",412);
        state.putInt("walked",50000);
        EventActivity.bind(state,level,other);
        if (!head.equals(EventActivity.home(state,level)) || state.getInt("home")!=412)
            throw new IllegalStateException("Second bed replaced home");
        level.removeBlock(head,false);
        EventActivity.bind(state,level,other);
        if (!other.east().equals(EventActivity.home(state,level)) || state.getInt("home")!=0
                || state.getInt("walked")!=50000) throw new IllegalStateException("Bed move lost progress");
        System.out.println("PHASE_TWO BEDS head, camp, move and trip OK");
    }

    private static Window night(int sec) {
        return new Window(27, 636000L + 20L * sec, true, false, EnumSet.of(WorldEvent.HORIZON));
    }

    private static void horizon(ServerLevel level, EventCalendar clock, List<Visitor> players) {
        var a = players.getFirst();
        var b = players.getLast();
        if (clock.current()==null && clock.due()==0) {
            clock.begin(WorldEvent.HORIZON,a,night(0),players);
            for (int s=1;s<=270;s++) clock.step(night(s),players);
            if (!clock.horizonWave(0) || !clock.blocksSleep(0,60,0))
                throw new IllegalStateException("Missing first wave or sleep lock");
            clock.died(b.id());
            level.setDayTime(night(270).solarTicks()+7);
            System.out.println("PHASE_TWO HORIZON SAVED due="+clock.due()+" remaining="+clock.remaining());
            return;
        }
        if (clock.horizonPhase()!=2 || clock.remaining()!=330 || clock.horizonWave(0) || !clock.blocksSleep(0,60,0))
            throw new IllegalStateException("Horizon phase, wave or sleep lock lost");
        int due=clock.due(), waves=0;
        EventCalendar.Notice end=null;
        for(int s=271;s<=600;s++) {
            var w=night(s);
            end=clock.step(new Window(w.day(),w.solarTicks()+7,true,false,w.available()),players);
            if(clock.horizonWave(0)) waves++;
        }
        if (waves!=2 || end==null || !end.winners().equals(Set.of(a.id())) || clock.blocksSleep(0,60,0)
            || clock.due()!=due || clock.player(a.id()).getInt("learned_horizon")!=1
            || clock.player(b.id()).contains("wins")) throw new IllegalStateException("Invalid Horizon result");
        System.out.println("PHASE_TWO HORIZON RELOADED due="+due+" waves=2 winners=1 sleepReleased=true OK");
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (checked) return;
        var server = event.getServer();
        boolean waiting = false;
        try {
            var directory = server.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString();
            if (!directory.matches("phase-two-[0-9]+")) throw new IllegalStateException("Not a test world");
            var state = WorldEvents.get(server);
            var clock = state.natural;
            var one = new Visitor(new UUID(123, 1), 0, 60, 0, WorldEvent.FOREST);
            var two = new Visitor(new UUID(123, 2), 3, 60, 2, null);
            var players = List.of(one, two);
            if (Boolean.getBoolean("hc5core.phaseCheckMigration")) {
                var board = server.getScoreboard();
                if (Core.read(board,"#calendar_day",0)!=20 || Core.read(board,"#progress_ticks",0)!=456123
                    || Core.read(board,"#progress_fraction",0)!=317)
                    throw new IllegalStateException("2.1.0 progression changed during migration");
                if (clock.current()==null && !state.data.isEmpty())
                    throw new IllegalStateException("Unexpected prior calendar");
                System.out.println("PHASE_TWO MIGRATION day=20 ticks=456123 fraction=317 OK");
            }
            if (Boolean.getBoolean("hc5core.phaseCheckEmpty")) {
                int t = server.getTickCount();
                if (t==1) {
                    if (!BestiaryGoals.settings().events.enabled.get())
                        throw new IllegalStateException("Expected private world config");
                    Core.write(server.getScoreboard(),"#progress_ticks",26*24000);
                    Core.write(server.getScoreboard(),"#calendar_day",27);
                    server.overworld().setDayTime(night(0).solarTicks());
                    clock.begin(WorldEvent.HORIZON,one,night(0),players);
                }
                if (t<300) {
                    if (clock.current()!=WorldEvent.HORIZON || !clock.blocksSleep(0,60,0)
                        || state.data.getCompound("episode").getInt("empty")!=t/20)
                        throw new IllegalStateException("Incorrect empty-server grace at tick "+t);
                    waiting = true;
                    return;
                }
                if (clock.current()!=null || clock.blocksSleep(0,60,0) || clock.due()!=0 || state.data.contains("players"))
                    throw new IllegalStateException("Empty-server cancellation failed");
                System.out.println("PHASE_TWO EMPTY 15s sleepReleased=true progress=false OK");
            } else if (Boolean.getBoolean("hc5core.phaseCheckHorizon")) {
                horizon(server.overworld(),clock,players);
            } else if (clock.current() == null && clock.due() == 0) {
                beds(server.overworld());
                clock.step(new Window(1, 0, true, false, EnumSet.noneOf(WorldEvent.class)), players);
                for (int s = 0; s <= 100; s++) clock.step(window(s), players);
                clock.died(two.id());
                if (!clock.reinforcementDue(8) || clock.reinforcementDue(8))
                    throw new IllegalStateException("Missing reinforcement delay");
                if (clock.remaining() != 95) throw new IllegalStateException("Incorrect remaining time");
                System.out.println("PHASE_TWO SAVED due=" + clock.due() + " remaining=" + clock.remaining());
            } else {
                if (clock.current() != WorldEvent.FOREST || clock.remaining() != 95)
                    throw new IllegalStateException("Wrong saved episode");
                int due = clock.due();
                if (clock.reinforcementDue(8) || clock.player(two.id()).getCompound("deaths").getInt("forest")!=1)
                    throw new IllegalStateException("Lost cooldown or death");
                for (int s = 101; s < 195; s++) clock.step(window(s), players);
                var end = clock.step(window(195), players);
                if (!end.winners().equals(Set.of(one.id())) || clock.due() != due || clock.current() != null
                    || clock.player(one.id()).getCompound("wins").getInt("forest") != 1
                    || clock.player(two.id()).contains("wins")) throw new IllegalStateException("Invalid result");
                System.out.println("PHASE_TWO RELOADED due=" + due + " winners=1 deaths=1 OK");
            }
            state.setDirty();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "hc5_events status");
        } finally {
            if (!waiting) {
                checked = true;
                server.halt(false);
            }
        }
    }
}
