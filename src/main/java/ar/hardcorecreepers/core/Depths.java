package ar.hardcorecreepers.core;

import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Depths {
    private static final ResourceLocation AFFINITY = ResourceLocation.parse("hc5core:dark_affinity");
    private record Boost(long episode, long expires) {}
    private static final WeakHashMap<Creeper, Boost> accelerated = new WeakHashMap<>();

    private static void bonus(AttributeInstance attr, double amount, boolean active) {
        if (attr == null || attr.hasModifier(AFFINITY) == active) return;
        if (active) attr.addTransientModifier(new AttributeModifier(AFFINITY, amount,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else attr.removeModifier(AFFINITY);
    }

    public static void tick(Creeper ghost, ServerLevel level) {
        if (ghost.tickCount % 5 != 0 && !accelerated.containsKey(ghost)) return;
        boolean active = WorldEvents.localAt(level, ghost.blockPosition()) == WorldEvent.DEPTHS;
        if (active) ghost.addTag("hc5_depths");
        else ghost.removeTag("hc5_depths");
        var boost = accelerated.get(ghost);
        boolean fast = active && boost != null && boost.expires > level.getGameTime()
            && boost.episode == WorldEvents.get(level.getServer()).natural.serial();
        if (!fast) accelerated.remove(ghost);
        bonus(ghost.getAttribute(Attributes.FOLLOW_RANGE), .25, active);
        bonus(ghost.getAttribute(Attributes.MOVEMENT_SPEED), .30, fast);
    }

    static Set<ServerPlayer> burst(ServerLevel level, Vec3 origin, List<ServerPlayer> players) {
        var clock = WorldEvents.get(level.getServer()).natural;
        if (clock.current() != WorldEvent.DEPTHS) return Set.of();
        var viewers = players.stream().filter(p -> WorldEvents.localAt(level,p.blockPosition()) == WorldEvent.DEPTHS)
            .collect(Collectors.toSet());
        // A thin spot in the ceiling over the detonating mob must not blind a viewer
        // who is still in the encounter. Vision and blast range are checked in Flashbang.
        if (viewers.isEmpty() && WorldEvents.localAt(level, net.minecraft.core.BlockPos.containing(origin)) != WorldEvent.DEPTHS)
            return Set.of();
        for (var p : viewers) Wind.signal(p, Wind.BLACKOUT, 80, origin);
        for (var ghost : level.getEntitiesOfClass(Creeper.class, new AABB(origin, origin).inflate(16),
            c -> c.isAlive() && c.getTags().contains("hc4_fantasma") && c.distanceToSqr(origin) <= 256
                && WorldEvents.localAt(level, c.blockPosition()) == WorldEvent.DEPTHS)) {
            accelerated.put(ghost, new Boost(clock.serial(), level.getGameTime() + 80));
        }
        return viewers;
    }

    static void killed(ServerPlayer player, Creeper ghost, long flashEpisode) {
        var level = player.serverLevel();
        var clock = WorldEvents.get(player.server).natural;
        // The outline follows the viewer. Only the speed boost requires a cave above the ghost.
        if (clock.serial() != flashEpisode || ghost.level() != level || player.distanceToSqr(ghost) > 256
            || !player.hasLineOfSight(ghost) || WorldEvents.localAt(level, player.blockPosition()) != WorldEvent.DEPTHS) return;
        clock.markSecret(player.getUUID(), EventGoal.LIGHT);
    }

    private Depths() {}
}
