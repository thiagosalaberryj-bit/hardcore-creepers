package ar.hardcorecreepers.core;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Server-side pursuit. The launch point and destination are fixed before the warning starts. */
public final class Kamikaze {
    public interface View { boolean hc5$airborne(); }

    private static final int WARNING = 16, RISE = 12;
    private static final Map<ServerLevel, ArrayDeque<Ember>> trails = new WeakHashMap<>();
    private static final Map<Player, Long> lastBurn = new WeakHashMap<>();
    private record Ember(Vec3 pos, long expires) {}

    private Vec3 previous, stride;
    private int age, duration, retry;
    private double height, drop;

    public boolean airborne() { return stride != null && age > 0; }

    public boolean tick(Creeper c, ServerLevel level) {
        if (stride != null) return true;
        if (!(c.getTarget() instanceof Player p) || !p.isAlive() || p.isCreative() || p.isSpectator()
            || !c.onGround() || c.isInWater() || c.isInLava() || c.isPassenger() || c.isIgnited()
            || c.getSwellDir() > 0 || !c.canAttack(p)) {
            previous = null;
            return false;
        }
        Vec3 here = c.position();
        if (previous == null || previous.distanceToSqr(here) > 4) previous = here;
        while (previous.distanceToSqr(here) >= .25) {
            var fire = new Ember(previous, level.getGameTime() + 60);
            trails.computeIfAbsent(level, ignored -> new ArrayDeque<>()).add(fire);
            flame(level, previous);
            previous = previous.add(here.subtract(previous).normalize().scale(.5));
        }

        Vec3 delta = p.position().subtract(here);
        double distance = delta.horizontalDistance();
        if (distance < 7 || distance > 10 || delta.y > 3 || c.tickCount < retry || !c.hasLineOfSight(p)) return false;
        retry = c.tickCount + 5;
        height = distance * .5;
        drop = height - delta.y;
        duration = RISE + (int)Math.ceil(RISE * Math.sqrt(drop / height));
        Vec3 step = new Vec3(delta.x / duration, 0, delta.z / duration);
        // Reject low ceilings and walls. Actual movement still collides with blocks placed later.
        for (int i = 1; i < duration; i++) {
            var box = c.getBoundingBox().move(step.scale(i).add(0, altitude(i), 0));
            if (!level.noCollision(c, box)) return false;
        }
        stride = step;
        age = -WARNING;
        c.getNavigation().stop();
        c.playSound(SoundEvents.FIRECHARGE_USE, .9f, .7f);
        if (c.getTags().contains("hc5_ai_demo"))
            p.displayClientMessage(Component.translatable("hc5core.ai.leap"), true);
        return true;
    }

    private double altitude(int tick) {
        boolean rising = tick <= RISE;
        double t = (tick - RISE) / (double)(rising ? RISE : duration - RISE);
        return height - (rising ? height : drop) * t * t;
    }

    public boolean moving() { return stride != null; }

    public void travel(Creeper c) {
        var level = (ServerLevel)c.level();
        c.getNavigation().stop();
        c.setDeltaMovement(Vec3.ZERO);
        c.fallDistance = 0;
        if (++age <= 0) {
            level.sendParticles(ParticleTypes.FLAME, c.getX(), c.getY() + .1, c.getZ(), 5, .3, .05, .3, .025);
            return;
        }
        if (age == 1) {
            c.playSound(SoundEvents.FIRECHARGE_USE, 1, 1.5f);
            Sandstorm.tornado(level, c);
        }
        double dy = Math.max(-3, altitude(age) - altitude(age - 1));
        // If the target was in the air or the ground disappeared, keep falling vertically.
        c.move(MoverType.SELF, (age <= duration ? stride : Vec3.ZERO).add(0, dy, 0));
        c.fallDistance = 0;
        flame(level, c.position());
    }

    public static void afterLanding(Creeper c) {
        if (c.level() instanceof ServerLevel level) Sandstorm.landed(level, c);
    }

    public boolean landed(Creeper c) {
        return airborne() && age > RISE && (c.onGround() || c.isInWater() || c.isInLava());
    }

    private static void flame(ServerLevel level, Vec3 pos) {
        level.sendParticles(ParticleTypes.SMALL_FLAME, pos.x, pos.y + .1, pos.z, 3, .11, .03, .11, .012);
    }

    static void trailTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var fire = trails.get(level);
        if (fire == null) return;
        long now = level.getGameTime();
        while (!fire.isEmpty() && fire.peek().expires <= now) fire.remove();
        if (fire.isEmpty()) {
            trails.remove(level);
            return;
        }
        for (var ember : fire) {
            if ((ember.expires - now) % 6 == 0) flame(level, ember.pos);
        }
        for (var p : level.players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator() || now < lastBurn.getOrDefault(p, 0L)) continue;
            var feet = p.getBoundingBox().inflate(.35, .3, .35);
            for (var ember : fire) {
                if (Math.abs(p.getY() - ember.pos.y) <= .35 && feet.contains(ember.pos)) {
                    lastBurn.put(p, now + 20);
                    p.hurt(level.damageSources().inFire(), 2);
                    break;
                }
            }
        }
    }
}
