package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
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

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (checked) return;
        checked = true;
        var server = event.getServer();
        try {
            var directory = server.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString();
            if (!directory.matches("phase-two-[0-9]+")) throw new IllegalStateException("Not a test world");
            var state = WorldEvents.get(server);
            var clock = state.natural;
            var one = new Visitor(new UUID(123, 1), 0, 60, 0, WorldEvent.FOREST);
            var two = new Visitor(new UUID(123, 2), 3, 60, 2, null);
            var players = List.of(one, two);
            if (clock.current() == null && clock.due() == 0) {
                clock.step(new Window(1, 0, true, false, EnumSet.noneOf(WorldEvent.class)), players);
                for (int s = 0; s <= 100; s++) clock.step(window(s), players);
                clock.died(two.id());
                if (clock.remaining() != 95) throw new IllegalStateException("Incorrect remaining time");
                System.out.println("PHASE_TWO SAVED due=" + clock.due() + " remaining=" + clock.remaining());
            } else {
                if (clock.current() != WorldEvent.FOREST || clock.remaining() != 95)
                    throw new IllegalStateException("Wrong saved episode");
                int due = clock.due();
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
            server.halt(false);
        }
    }
}
