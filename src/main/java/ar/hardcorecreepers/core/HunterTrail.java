package ar.hardcorecreepers.core;

import java.util.ArrayDeque;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** One pursuit shared by the target and movement goals. Only confirmed clues guide navigation. */
public final class HunterTrail {
    private record Print(Vec3 point, int tick) {}
    static final int RANGE = 16, CHANCE_PERCENT = 35;
    private static final int INTERVAL = 100, ATTEMPTS = 2;
    private ArrayDeque<Print> prints;
    private UUID target;
    private Vec3 clue, previous;
    private int seenAt, extension, attempts, nextSniff, sniffEnd;

    void clear() {
        target = null;
        clue = previous = null;
        if (prints != null) prints.clear();
        extension = attempts = nextSniff = sniffEnd = 0;
    }

    void seen(Player player, int now) {
        seen(player.getUUID(), player.position(), now);
    }

    void seen(UUID id, Vec3 position, int now) {
        clear();
        target = id;
        previous = clue = position;
        seenAt = now;
    }

    Vec3 clue() { return clue; }

    int remaining(int now) {
        return remaining(now, Core.hunterMemoryTicks());
    }

    private int remaining(int now, int memory) {
        return Math.max(0, memory + extension - (now - seenAt));
    }

    boolean searching(Player player, int now) {
        return player.getUUID().equals(target) && remaining(now) > 0;
    }

    boolean follow(Player player, int now) {
        return follow(player.getUUID(), player.position(), now, Core.hunterMemoryTicks(),
            player.onGround() && !player.isShiftKeyDown() && !player.isPassenger());
    }

    // A footprint is a candidate, never a confirmed clue until a successful sniff.
    boolean follow(UUID id, Vec3 position, int now, int memory, boolean leavesPrint) {
        if (!id.equals(target) || remaining(now, memory) == 0 || position.distanceToSqr(previous) > 64)
            return false;
        previous = position;
        if (prints == null && !leavesPrint) return true;
        if (prints == null) prints = new ArrayDeque<>();
        while (!prints.isEmpty() && now - prints.getLast().tick() > 60) prints.removeLast();
        if (leavesPrint && (prints.isEmpty() || previous.distanceToSqr(prints.getFirst().point()) >= .64))
            prints.addFirst(new Print(previous, now));
        return true;
    }

    void sniff(Creeper mob, Player player) {
        int now = mob.tickCount;
        if (attempts >= ATTEMPTS || now < nextSniff || !searching(player, now)) return;
        if (sniffEnd == 0) {
            sniffEnd = now + 10;
            mob.playSound(SoundEvents.FOX_SNIFF, .9f, .75f);
            ((ServerLevel) mob.level()).sendParticles(ParticleTypes.ANGRY_VILLAGER,
                mob.getX(), mob.getEyeY(), mob.getZ(), 3, .18, .12, .18, 0);
        }
        Vec3 nose = mob.position().add(mob.getForward().multiply(1, 0, 1).normalize());
        mob.getLookControl().setLookAt(nose.x, mob.getY(), nose.z, 35, 45);
        if (now < sniffEnd) return;
        sniffEnd = 0;
        attempts++;
        nextSniff = now + INTERVAL;
        boolean prey = CorruptorGas.prey(mob,player);
        int range = prey ? 32 : RANGE;
        if (player.distanceToSqr(mob) <= range * range && prints != null) {
            for (var print : prints) {
                Vec3 point = print.point();
                if (now - print.tick() < 6 || point.distanceToSqr(clue) < 2.25
                    || mob.distanceToSqr(point) > range * range) continue;
                BlockPos pos = BlockPos.containing(point);
                if (!mob.level().hasChunkAt(pos) || !mob.isWithinRestriction(pos)) break;
                var path = mob.getNavigation().createPath(pos, 0);
                if (path != null && path.canReach() && mob.getRandom().nextFloat() < (prey ? .75f : CHANCE_PERCENT / 100f)) {
                    clue = point;
                    prints.clear();
                    extension = Math.min(Core.hunterMemoryTicks(), INTERVAL);
                    mob.getNavigation().moveTo(path, 1);
                    return;
                }
                break;
            }
        }
        if (attempts == ATTEMPTS) clear();
    }
}
