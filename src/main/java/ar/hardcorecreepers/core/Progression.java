package ar.hardcorecreepers.core;

import net.minecraft.server.MinecraftServer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import java.util.Comparator;
import net.minecraft.world.scores.Scoreboard;

final class Progression {
    private static final int LEGACY_START = 25;
    private static final int STAT_CAP = 250;
    private static final int APPEARANCE_CAP = 500;
    private static final int TICKS_PER_INTERVAL = 2400;
    private static final int PROGRESS_PER_INTERVAL = 45; // thousandths of a difficulty point
    private static final int MAX_TICKS = ticksAt(APPEARANCE_CAP);
    private final VariantProfiles profiles;
    private long previousDayTime;

    Progression(VariantProfiles profiles) {
        this.profiles = profiles;
    }

    void start(MinecraftServer server) {
        previousDayTime = server.overworld().getDayTime();
    }

    void update(MinecraftServer server) {
        var board = server.getScoreboard();
        long dayTime = server.overworld().getDayTime();
        long delta = Math.clamp(dayTime - previousDayTime, 0L, Integer.MAX_VALUE);
        previousDayTime = dayTime;
        int ticks = Core.read(board, "#progress_ticks", -1);
        boolean automatic = Core.read(board, "#override", -1) == -1;
        boolean first = Core.read(board, "#daily_calendar", 0) == 0;
        if (first) {
            ticks = new LegacyProgress(ticks, Core.read(board, "#progress_from_zero", 0) != 0,
                Core.read(board, "#cap_active", -1), Core.read(board, "#cap_ticks", 0),
                Core.read(board, "#d", 0)).calendarTicks(dayTime, automatic, profiles.initialDifficulty.get());
            Core.write(board, "#progress_from_zero", 1);
            Core.write(board, "#daily_calendar", 1);
        } else if (automatic && !server.getPlayerList().getPlayers().isEmpty()) {
            long scaled = delta * Math.round(profiles.progressionRate.get() * 1000)
                + Core.read(board, "#progress_fraction", 0);
            ticks = (int)Math.min(Integer.MAX_VALUE, ticks + scaled / 1000);
            Core.write(board, "#progress_fraction", (int)(scaled % 1000));
        }
        Core.write(board, "#progress_ticks", ticks);
        int day = 1 + ticks / WorldDays.LENGTH;
        int previous = Core.read(board, "#calendar_day", day);
        Core.write(board, "#calendar_day", day);
        // Profile pace affects stats only. Unlocks always follow the shared calendar.
        Core.write(board, "#auto_appearance", WorldDays.difficulty(day));
        Core.write(board, "#auto_stats", Growth.points(day, profiles.balance.rate, profiles.balance.cap));
        Core.write(board, "#stat_cap", Math.min(profiles.balance.cap, profiles.difficultyCap.get()));
        if (!first && automatic && day > previous && Core.read(board, "#enabled", 1) == 1
            && profiles.notifications.get()) {
            announce(server, previous, day);
        }
    }

    // A world unlock must not reveal an undiscovered entry. Use the same colors as the mob labels.
    static ChatFormatting color(CreeperBlast.Variant variant) {
        return switch (variant) {
            case NORMAL -> ChatFormatting.GREEN;
            case ACECHADOR -> ChatFormatting.YELLOW;
            case EMBOSCADOR -> ChatFormatting.DARK_GREEN;
            case DEMOLEDOR -> ChatFormatting.GOLD;
            case CAZADOR -> ChatFormatting.RED;
            case KAMIKAZE -> ChatFormatting.DARK_RED;
            case FANTASMA -> ChatFormatting.AQUA;
            case CORRUPTOR -> ChatFormatting.DARK_PURPLE;
            case TEMPESTAD -> ChatFormatting.BLUE;
            case FLASHBANG -> ChatFormatting.WHITE;
            case SINGULARIDAD -> ChatFormatting.LIGHT_PURPLE;
        };
    }

    private void announce(MinecraftServer server, int previous, int day) {
        Arrays.stream(CreeperBlast.Variant.values())
            .filter(v -> v != CreeperBlast.Variant.NORMAL && profiles.enabled(v.getSerializedName()))
            .sorted(Comparator.comparingInt(v -> profiles.unlock(v.getSerializedName())))
            .forEach(v -> {
                int unlock = profiles.unlock(v.getSerializedName());
                if (unlock <= previous || unlock > day) return;
                var message = Component.translatable("hc5core.book.unlock.text").withStyle(color(v));
                for (var player : server.getPlayerList().getPlayers()) player.sendSystemMessage(message);
            });
    }

    static int day(Scoreboard board) {
        int manual = Core.read(board, "#override", -1);
        return manual < 0 ? Core.read(board, "#calendar_day", 1) : WorldDays.dayAt(manual);
    }

    // Only used on first load. Missing scores distinguish new worlds from older clocks.
    record LegacyProgress(int ticks, boolean fromZero, int capActive, int capTicks, int difficulty) {
        int calendarTicks(long dayTime, boolean automatic, int initial) {
            int elapsed;
            if (ticks >= 0) {
                int offset = ticksAt(LEGACY_START);
                elapsed = fromZero ? ticks : Math.min(ticks, MAX_TICKS - offset) + offset;
            } else if (capActive == 1) {
                int cap = ticksAt(STAT_CAP);
                elapsed = cap + Math.clamp(capTicks, 0, MAX_TICKS - cap);
            } else if (capActive >= 0 || difficulty > 0) {
                elapsed = ticksAt(automatic ? Math.clamp(difficulty, 0, STAT_CAP) : LEGACY_START);
            } else {
                elapsed = (WorldDays.dayAt(initial) - 1) * WorldDays.LENGTH;
            }
            return Math.clamp(Math.max(dayTime, elapsed), 0, Integer.MAX_VALUE);
        }
    }

    private static int ticksAt(int difficulty) {
        int numerator = difficulty * 1000 * TICKS_PER_INTERVAL;
        return Math.ceilDiv(numerator, PROGRESS_PER_INTERVAL);
    }
}
