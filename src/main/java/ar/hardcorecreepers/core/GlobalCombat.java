package ar.hardcorecreepers.core;

import java.util.Arrays;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.entity.Entity;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** Transient overrides only. Never modify the profile, the fuse trigger or the saved ExplosionRadius. */
public final class GlobalCombat {
    private GlobalCombat() {}

    static WorldEvent event(ServerLevel level) {
        return level.dimension() == Level.OVERWORLD ? WorldEvents.get(level.getServer()).natural.combat() : null;
    }

    static WorldEvent event(Creeper c) {
        var tags = c.getTags();
        if (!(c.level() instanceof ServerLevel level) || !tags.contains("hc5_ready")
            || tags.contains("hc4_blast") || tags.contains("hc5_ai_demo") || tags.contains("hc4_test")) return null;
        return event(level);
    }

    public static boolean collapse(Creeper c) {
        return event(c) == COLLAPSE && (c.getTags().contains("hc4_singularidad") || c.getTags().contains("hc4_tempestad"));
    }

    static void distribution(WorldEvent event, double[] chances) {
        if (event != STORM && event != HORIZON && event != COLLAPSE) return;
        int storm = CreeperBlast.Variant.TEMPESTAD.ordinal(), horizon = CreeperBlast.Variant.SINGULARIDAD.ordinal();
        boolean s = event != HORIZON && chances[storm] > 0;
        boolean h = event != STORM && chances[horizon] > 0;
        Arrays.fill(chances, 0);
        if (s) chances[storm] = h ? .5 : 1;
        if (h) chances[horizon] = s ? .5 : 1;
    }

    static int radius(WorldEvent event, int base, double progress) {
        if (event == COLLAPSE) return 16 + (int)Math.round(16 * Math.clamp(progress, 0, 1));
        if (event != HORIZON) return base;
        int start = Math.min(base, 24);
        return start + (int)Math.floor((24 - start) * Math.clamp(progress, 0, 1));
    }

    static double pullFactor(WorldEvent event, double distance, int radius, double progress) {
        if (event == COLLAPSE) return 1.25;
        if (event != HORIZON) return 1;
        return 1 + .35 * progress + .85 * Math.clamp(distance / radius, 0, 1);
    }

    // Rotate the same horizontal impulse toward the tangent. Tighten the spiral
    // near the core and in the last fifth of the fuse, without adding speed.
    static float turn(double distance, double progress) {
        double core = Math.clamp((distance - .6) / 1.8, 0, 1);
        double finish = Math.clamp((progress - .8) / .2, 0, 1);
        return (float)(core * (1.28 - .69 * finish * finish));
    }

    public static int chargeInterval(int ticks) {
        return Math.max(1, Math.round(ticks / 1.25f));
    }

    public static float power(float normal, boolean singularity, boolean charged) {
        if (!singularity) return Math.min(64, normal * 1.25f);
        return Math.min(64, charged ? Math.max(24, normal * 3) : normal * 1.5f);
    }

    static float damage(float ordinary) { return 3 * ordinary; }

    // Vanilla damage = 1 + power * exposure curve. Preserve the larger footprint but
    // evaluate that curve at ordinary power before tripling a single pre-armor hit.
    static float triple(float raw, float normal, float power) {
        return raw <= 0 || power <= 0 ? 0 : damage(1 + (raw - 1) * normal / power);
    }

    public static EntityBasedExplosionDamageCalculator collapseBlast(Creeper source, float normal) {
        return new EntityBasedExplosionDamageCalculator(source) {
            @Override public float getEntityDamageAmount(Explosion explosion, Entity victim) {
                return triple(super.getEntityDamageAmount(explosion, victim), normal, explosion.radius());
            }
        };
    }
}
