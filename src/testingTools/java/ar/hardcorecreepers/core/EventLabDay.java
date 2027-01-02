package ar.hardcorecreepers.core;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.IntPredicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Snapshot for the client. All reads of live config and scores happen on the server. */
@EventBusSubscriber(modid = "hc5core")
public record EventLabDay(Balance profile, int cap, boolean damage, int initial, Map<WorldEvent,Integer> unlocks) {
    static final int MAX = Integer.MAX_VALUE / WorldDays.LENGTH;
    private static final String TRIAL = "hc5labTrial";

    static EventLabDay snapshot(ServerPlayer player) {
        var profiles = BestiaryGoals.settings();
        var board = player.server.getScoreboard();
        var days = new EnumMap<WorldEvent,Integer>(WorldEvent.class);
        int initial = Math.max(50, Progression.day(board));
        for (var event : WorldEvent.values()) {
            int first = firstDay(day -> profiles.events.available(day, profiles).contains(event));
            days.put(event, first);
            initial = Math.max(initial, first);
        }
        return new EventLabDay(profiles.balance, Math.min(profiles.balance.cap, profiles.difficultyCap.get()),
            Core.read(board, "#growth_damage", 1) == 1, Math.min(initial, MAX), Map.copyOf(days));
    }

    // Use the actual availability rules, including dependencies and custom unlock days.
    static int firstDay(IntPredicate available) {
        if (!available.test(MAX)) return 0;
        int low = 1, high = MAX;
        while (low < high) {
            int mid = (low + high) / 2;
            if (available.test(mid)) high = mid;
            else low = mid + 1;
        }
        return low;
    }

    int points(int day) { return Growth.points(day, profile.rate, cap); }

    static void begin(MinecraftServer server, int day, long solarTime) {
        var board = server.getScoreboard();
        var state = WorldEvents.get(server);
        var trial = new CompoundTag();
        trial.putInt("day", day);
        Progress.read(board).save(trial);
        Progress.start(day).apply(board);
        // The jump to night must not add half a day (or more with accelerated progression).
        long skip = Math.max(0, solarTime - server.overworld().getDayTime());
        trial.putInt("skip", (int) skip);
        state.data.put(TRIAL, trial);
        state.setDirty();
        server.overworld().setDayTime(solarTime);
    }

    record Progress(int ticks, int fraction) {
        static Progress read(Scoreboard board) {
            return new Progress(Core.read(board, "#progress_ticks", 0), Core.read(board, "#progress_fraction", 0));
        }

        static Progress start(int day) { return new Progress((day - 1) * WorldDays.LENGTH, 0); }
        int day() { return 1 + ticks / WorldDays.LENGTH; }

        void apply(Scoreboard board) {
            Core.write(board, "#calendar_day", day());
            Core.write(board, "#progress_ticks", ticks);
            Core.write(board, "#progress_fraction", fraction);
        }

        void save(CompoundTag tag) {
            tag.putInt("ticks", ticks);
            tag.putInt("fraction", fraction);
        }

        static Progress load(CompoundTag tag) { return new Progress(tag.getInt("ticks"), tag.getInt("fraction")); }
    }

    static void restore(MinecraftServer server) {
        var state = WorldEvents.get(server);
        if (!state.data.contains(TRIAL)) return;
        Progress.load(state.data.getCompound(TRIAL)).apply(server.getScoreboard());
        state.data.remove(TRIAL);
        state.setDirty();
    }

    @SubscribeEvent
    public static void closing(ServerStoppingEvent event) {
        var server = event.getServer();
        if (server.isDedicatedServer() || !WorldEvents.get(server).data.contains(TRIAL)) return;
        if (WorldEvents.get(server).data.getCompound("episode").getBoolean("manualEncounter"))
            WorldEvents.stop(server);
        restore(server);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeTick(ServerTickEvent.Pre event) {
        var server = event.getServer();
        if (server.isDedicatedServer() || server.getScoreboard().getObjective(Core.SYSTEM) == null) return;
        var state = WorldEvents.get(server);
        if (!state.data.contains(TRIAL)) return;
        if (!state.data.getCompound("episode").getBoolean("manualEncounter")) {
            restore(server);
            return;
        }
        var trial = state.data.getCompound(TRIAL);
        var board = server.getScoreboard();
        Progress.start(trial.getInt("day")).apply(board);
        int skip = trial.getInt("skip");
        if (skip > 0) {
            // Progression.update accounts in thousandths of a tick. Offset only our own time change.
            long rate = Math.round(BestiaryGoals.settings().progressionRate.get() * 1000);
            Core.write(board, "#progress_fraction", (int) (-skip * rate));
            trial.remove("skip");
            state.setDirty();
        }
    }

    @SubscribeEvent
    public static void damageTaken(LivingDamageEvent.Post hit) {
        if (!(hit.getEntity() instanceof ServerPlayer player) || hit.getNewDamage() <= 0
            || player.server.isDedicatedServer() || player.server.isPublished()
            || !player.server.isSingleplayerOwner(player.getGameProfile())) return;
        var data = WorldEvents.get(player.server).data;
        if (!data.contains(TRIAL) || !data.getCompound("episode").getBoolean("manualEncounter")) return;
        var source = hit.getSource().getEntity();
        var name = source instanceof Creeper creeper && creeper.getTags().contains("hc4_managed")
            ? Component.translatable("hc5core.variant." + CreeperBlast.Variant.of(creeper.getTags()).getSerializedName())
            : source != null ? source.getDisplayName() : Component.literal(hit.getSource().getMsgId());
        player.displayClientMessage(Component.literal("Día " + data.getCompound(TRIAL).getInt("day") + " · ")
            .append(name).append(Component.literal(String.format(java.util.Locale.ROOT,
                "  −%.2f ♥", hit.getNewDamage() / 2)).withColor(0xFF7777)), true);
    }
}
