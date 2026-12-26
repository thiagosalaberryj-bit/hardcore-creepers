package ar.hardcorecreepers.core;

import java.util.List;
import java.util.WeakHashMap;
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
    private static final WeakHashMap<Creeper, Long> accelerated = new WeakHashMap<>();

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
        boolean fast = active && accelerated.getOrDefault(ghost, 0L) > level.getGameTime();
        if (!fast) accelerated.remove(ghost);
        bonus(ghost.getAttribute(Attributes.FOLLOW_RANGE), .25, active);
        bonus(ghost.getAttribute(Attributes.MOVEMENT_SPEED), .30, fast);
    }

    static boolean burst(ServerLevel level, Vec3 origin, List<ServerPlayer> players) {
        if (WorldEvents.get(level.getServer()).natural.current() != WorldEvent.DEPTHS) return false;
        var viewers = players.stream().filter(p -> WorldEvents.localAt(level,p.blockPosition()) == WorldEvent.DEPTHS).toList();
        // A thin spot in the ceiling over the detonating mob must not blind a viewer
        // who is still in the encounter. Vision and blast range are checked in Flashbang.
        if (viewers.isEmpty() && WorldEvents.localAt(level, net.minecraft.core.BlockPos.containing(origin)) != WorldEvent.DEPTHS)
            return false;
        for (var p : viewers) Wind.signal(p, Wind.BLACKOUT, 80, origin);
        for (var ghost : level.getEntitiesOfClass(Creeper.class, new AABB(origin, origin).inflate(16),
            c -> c.isAlive() && c.getTags().contains("hc4_fantasma") && c.distanceToSqr(origin) <= 256
                && WorldEvents.localAt(level, c.blockPosition()) == WorldEvent.DEPTHS)) {
            accelerated.put(ghost, level.getGameTime() + 80);
        }
        return true;
    }

    static void killed(ServerPlayer player, Creeper ghost) {
        var level = player.serverLevel();
        // The outline is centered on the viewer, independent of the speed buff near the blast.
        if (ghost.level() != level || !player.hasEffect(Flashbang.FLASHED) || player.distanceToSqr(ghost) > 256 || !player.hasLineOfSight(ghost)
            || WorldEvents.localAt(level, player.blockPosition()) != WorldEvent.DEPTHS
            || WorldEvents.localAt(level, ghost.blockPosition()) != WorldEvent.DEPTHS) return;
        WorldEvents.get(player.server).natural.markSecret(player.getUUID(), EventGoal.LIGHT);
    }

    private Depths() {}
}
