package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Short server-side maneuvers. Swelling and swimming always take priority. */
public final class CreeperTactics extends Goal {
    private final Creeper mob;
    private Variant variant;
    private UUID opponent;
    private Vec3 lastSeen, anchor;
    private int sightTick, nextCheck, expires, side, blockedSince, waitUntil, nextDash;
    private boolean tracking;
    private int nextRoute, retryRoute;
    private Vec3 routedPosition;
    private boolean ambushSpent;
    private Path path;
    private double pace;
    private String action;

    public CreeperTactics(Creeper mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    static boolean fighting(Player player) {
        return (player.getLastHurtMob() != null && player.tickCount - player.getLastHurtMobTimestamp() < 100)
            || (player.getLastHurtByMob() != null && player.tickCount - player.getLastHurtByMobTimestamp() < 100);
    }

    private boolean available(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && mob.canAttack(p)
            && !mob.isIgnited() && mob.getSwellDir() <= 0 && !mob.isPassenger()
            && !mob.isInWater() && !mob.isInLava() && Core.tacticsEnabled(mob, variant);
    }

    @Override
    public boolean canUse() {
        if (!(mob.getTarget() instanceof Player p) || !mob.getTags().contains("hc5_ready")) {
            opponent = null;
            return false;
        }
        Variant current = Variant.of(mob.getTags());
        if (variant != current || !p.getUUID().equals(opponent)) {
            opponent = p.getUUID();
            variant = current;
            side = (mob.getId() & 1) == 0 ? 1 : -1;
            lastSeen = null;
            nextCheck = blockedSince = waitUntil = 0;
            ambushSpent = false;
        }
        if (!available(p)) {
            opponent = null;
            return false;
        }
        int now = mob.tickCount;
        if (now < nextCheck) return false;
        nextCheck = now + 4;
        if (variant == Variant.TEMPESTAD) return false; // Its movement is tied to actual charges.
        double d = mob.distanceTo(p);
        if (!mob.getSensing().hasLineOfSight(p)) {
            if (variant == Variant.FLASHBANG || (variant == Variant.CAZADOR && lastSeen != null
                && now - sightTick < Core.hunterMemoryTicks())) {
                tracking = true;
                return true;
            }
            if (lastSeen == null) return false;
            if (variant == Variant.DEMOLEDOR && d <= 6 && now - sightTick <= 60
                && !Core.cancelable(mob) && wallAhead()) {
                if (blockedSince == 0 || mob.position().distanceToSqr(anchor) > 0.36) {
                    blockedSince = now;
                    anchor = mob.position();
                } else if (now - blockedSince >= 30) {
                    return hold("Obstáculo confirmado · mecha encendida", 1);
                }
            } else blockedSince = 0;
            return false;
        }
        blockedSince = 0;
        Vec3 previous = lastSeen;
        int elapsed = now - sightTick;
        lastSeen = p.position();
        sightTick = now;
        if (d <= 3 || d > 24 || !mob.onGround()) return false;
        Vec3 forward = horizontal(lastSeen.subtract(mob.position())).normalize();
        Vec3 across = new Vec3(-forward.z, 0, forward.x).scale(side);
        return switch (variant) {
            case NORMAL -> {
                nextCheck = now + 24;
                // Only the second creeper steps aside. A solitary normal keeps its original AI.
                if (d < 6 || d > 14) yield false;
                var group = mob.level().getEntitiesOfClass(Creeper.class,
                    mob.getBoundingBox().inflate(1.6, 1, 1.6), other -> other.getId() < mob.getId()
                    && other.isAlive() && other.getTarget() == p);
                if (group.isEmpty()) yield false;
                double offset = group.getFirst().position().subtract(mob.position()).dot(across) > 0 ? -2 : 2;
                yield route(mob.position().add(forward.scale(4)).add(across.scale(offset)), 1, 10, "Abriendo espacio");
            }
            case ACECHADOR -> {
                Vec3 facing = horizontal(p.getLookAngle()).normalize();
                if (d < 6 || d > 18 || facing.dot(forward) > 0.4) yield false;
                // Always gain ground, even if the player turns during the approach.
                nextCheck = now + 24;
                Vec3 point = mob.position().add(forward.scale(Math.min(6, d - 2))).add(across.scale(3));
                yield route(point, 1, 12, "Rodeando por el flanco");
            }
            case EMBOSCADOR -> {
                if (mob.hurtTime > 0 || d <= 7 || now >= waitUntil && waitUntil > 0) ambushSpent = true;
                if (ambushSpent || d > 18) yield false;
                if (waitUntil == 0) {
                    nextCheck = now + 10;
                    if (!nearLeaves()) yield false;
                    waitUntil = now + 60;
                }
                yield hold("Al acecho entre las hojas", waitUntil - now);
            }
            case DEMOLEDOR, CAZADOR, TEMPESTAD -> false;
            case KAMIKAZE -> d <= 7 && now >= nextDash && route(lastSeen, 1.45, 12, "Kamikaze · Embestida");
            case FANTASMA -> {
                if (!mob.isInvisible() || d < 5) yield false;
                side *= -1;
                yield route(mob.position().add(forward.scale(4)).add(across.scale(2.5)), 1, 12, "Desvío invisible");
            }
            case CORRUPTOR -> {
                if (previous == null || elapsed <= 0 || elapsed > 16) yield false;
                Vec3 movement = horizontal(lastSeen.subtract(previous)).scale(1.0 / elapsed);
                if (movement.lengthSqr() < 0.003 || movement.lengthSqr() > 1) yield false;
                Vec3 lead = movement.scale(Math.min(12, 3 / movement.length()));
                yield route(lastSeen.add(lead), 1, 10, "Interceptando tu carrera");
            }
            case FLASHBANG -> fighting(p) && route(lastSeen, 1, 10, "Objetivo en combate");
        };
    }

    private static Vec3 horizontal(Vec3 v) {
        return new Vec3(v.x, 0, v.z);
    }

    private boolean wallAhead() {
        Vec3 eye = mob.getEyePosition();
        Vec3 end = lastSeen.add(0, 1, 0);
        var hit = mob.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, mob));
        return hit.getType() == HitResult.Type.BLOCK && eye.distanceToSqr(hit.getLocation()) <= 4;
    }

    private boolean nearLeaves() {
        BlockPos center = mob.blockPosition();
        for (var pos : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 2, 2))) {
            if (mob.level().hasChunkAt(pos) && mob.level().getBlockState(pos).is(BlockTags.LEAVES)) return true;
        }
        return false;
    }

    private boolean hold(String name, int ticks) {
        action = name;
        expires = mob.tickCount + ticks;
        path = null;
        return true;
    }

    private boolean route(Vec3 dest, double speed, int ticks, String name) {
        nextCheck = Math.max(nextCheck, mob.tickCount + 10);
        BlockPos goal = BlockPos.containing(dest);
        if (!mob.level().hasChunkAt(goal) || !mob.isWithinRestriction(goal)) return false;
        Path candidate = mob.getNavigation().createPath(goal, 0);
        if (candidate == null || candidate.isDone() || !candidate.canReach()) return false;
        action = name;
        path = candidate;
        pace = speed;
        expires = mob.tickCount + ticks;
        return true;
    }

    @Override
    public void start() {
        if (tracking) {
            nextRoute = retryRoute = mob.tickCount;
            routedPosition = null;
            if (variant == Variant.CAZADOR) {
                mob.level().playSound(null, mob.blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.HOSTILE, .9f, .75f);
                announce("Cazador · Te perdió de vista. Busca tu última posición");
            }
            return;
        }
        if (path == null) mob.getNavigation().stop();
        else mob.getNavigation().moveTo(path, pace);
        // Ignite through the normal fuse. Do not edit blocks or bypass terrain protection.
        if (variant == Variant.DEMOLEDOR) mob.ignite();
        if (variant == Variant.KAMIKAZE) {
            nextDash = mob.tickCount + 40;
            mob.playSound(SoundEvents.FIRECHARGE_USE, .65f, 1.35f);
        }
        announce(action);
    }

    private void announce(String text) {
        if (mob.getTags().contains("hc5_ai_demo") && mob.getTarget() instanceof Player p) {
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("IA · " + text), true);
        }
    }

    @Override
    public boolean canContinueToUse() {
        if (!(mob.getTarget() instanceof Player p) || !p.getUUID().equals(opponent)
            || !available(p) || Variant.of(mob.getTags()) != variant) return false;
        boolean visible = mob.getSensing().hasLineOfSight(p);
        if (tracking) return !visible && (variant != Variant.CAZADOR
            || mob.tickCount - sightTick < Core.hunterMemoryTicks());
        if (mob.tickCount >= expires || (path != null && mob.getNavigation().isDone())) return false;
        if (!visible || mob.distanceToSqr(p) < 9) return false;
        if (variant == Variant.ACECHADOR && mob.distanceToSqr(p) < 25) return false;
        if (variant == Variant.EMBOSCADOR && (mob.hurtTime > 0 || mob.distanceToSqr(p) <= 49)) {
            ambushSpent = true;
            return false;
        }
        return variant != Variant.FANTASMA || mob.isInvisible();
    }

    @Override
    public void tick() {
        if (!(mob.getTarget() instanceof Player p)) return;
        if (tracking && variant == Variant.CAZADOR) {
            searchLastSeen();
            return;
        }
        mob.getLookControl().setLookAt(p, 30, 30);
        if (tracking && mob.tickCount >= nextRoute) {
            // Reuse an active path. Back off when the player is far away or sealed in.
            var nav = mob.getNavigation();
            boolean moved = routedPosition == null || p.distanceToSqr(routedPosition) >= 1;
            if (moved || (nav.isDone() && mob.tickCount >= retryRoute)) {
                routedPosition = p.position();
                if (mob.isWithinRestriction(p.blockPosition())) nav.moveTo(p, 1);
                retryRoute = mob.tickCount + 40;
            }
            nextRoute = mob.tickCount + (mob.distanceToSqr(p) > 1024 ? 20 : 10);
            if (mob.getTags().contains("hc5_ai_demo")) {
                announce("Flashbang · Te rastrea sin verte a " + Math.round(mob.distanceTo(p)) + " bloques");
            }
        } else if (variant == Variant.KAMIKAZE) {
            ((ServerLevel)mob.level()).sendParticles(ParticleTypes.SMALL_FLAME, mob.getX(), mob.getY() + .15,
                mob.getZ(), 7, .2, .1, .2, .025);
        }
    }

    private void searchLastSeen() {
        mob.getLookControl().setLookAt(lastSeen.x, lastSeen.y + 1, lastSeen.z);
        if (mob.tickCount < nextRoute) return;
        nextRoute = mob.tickCount + 10;
        var nav = mob.getNavigation();
        if (mob.position().distanceToSqr(lastSeen) < 2.25) {
            nav.stop();
        } else if (nav.isDone() && mob.tickCount >= retryRoute && mob.isWithinRestriction(BlockPos.containing(lastSeen))) {
            nav.moveTo(lastSeen.x, lastSeen.y, lastSeen.z, 1);
            retryRoute = mob.tickCount + 20;
        }
        if (mob.getTags().contains("hc5_ai_demo")) {
            ((ServerLevel)mob.level()).sendParticles(ParticleTypes.ANGRY_VILLAGER,
                lastSeen.x, lastSeen.y + .4, lastSeen.z, 2, .15, .1, .15, 0);
            int remaining = Core.hunterMemoryTicks() - (mob.tickCount - sightTick);
            announce("Cazador · Última posición marcada · " + Math.ceilDiv(remaining, 20) + " s");
        }
    }

    @Override
    public void stop() {
        tracking = false;
        mob.getNavigation().stop();
        path = null;
    }
}
