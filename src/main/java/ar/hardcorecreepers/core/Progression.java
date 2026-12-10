package ar.hardcorecreepers.core;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.scores.Scoreboard;

final class Progression {
    private static final int LEGACY_START = 25;
    private static final int STAT_CAP = 250;
    private static final int APPEARANCE_CAP = 500;
    private static final int TICKS_PER_INTERVAL = 2400;
    private static final int PROGRESS_PER_INTERVAL = 45; // thousandths of a difficulty point
    private static final int MAX_TICKS = ticksAt(APPEARANCE_CAP);
    private long previousDayTime;

    void start(MinecraftServer server) {
        previousDayTime = server.overworld().getDayTime();
    }

    void update(MinecraftServer server) {
        var board = server.getScoreboard();
        long dayTime = server.overworld().getDayTime();
        long delta = Math.clamp(dayTime - previousDayTime, 0L, MAX_TICKS);
        previousDayTime = dayTime;
        int ticks = Core.read(board, "#progress_ticks", -1);
        boolean automatic = Core.read(board, "#override", -1) == -1;
        if (Core.read(board, "#progress_from_zero", 0) == 0) {
            if (ticks < 0) {
                ticks = migratePrototype(board, automatic);
            } else {
                // V5.4 stored only the time elapsed after its initial 25 points.
                ticks = Math.min(ticks, MAX_TICKS - ticksAt(LEGACY_START)) + ticksAt(LEGACY_START);
            }
            Core.write(board, "#progress_from_zero", 1);
        } else if (automatic && !server.getPlayerList().getPlayers().isEmpty()) {
            ticks = (int) Math.min(MAX_TICKS, ticks + delta);
        }
        Core.write(board, "#progress_ticks", ticks);
        int appearance = (int) ((long) ticks * PROGRESS_PER_INTERVAL / (1000 * TICKS_PER_INTERVAL));
        Core.write(board, "#auto_appearance", appearance);
    }

    private static int migratePrototype(Scoreboard board, boolean automatic) {
        if (Core.read(board, "#cap_active", 0) == 1) {
            int elapsed = Math.clamp(Core.read(board, "#cap_ticks", 0), 0, MAX_TICKS - ticksAt(STAT_CAP));
            return ticksAt(STAT_CAP) + elapsed;
        }
        int previous = automatic ? Core.read(board, "#d", 0) : LEGACY_START;
        return ticksAt(Math.clamp(previous, 0, STAT_CAP));
    }

    private static int ticksAt(int difficulty) {
        int numerator = difficulty * 1000 * TICKS_PER_INTERVAL;
        return Math.ceilDiv(numerator, PROGRESS_PER_INTERVAL);
    }
}
