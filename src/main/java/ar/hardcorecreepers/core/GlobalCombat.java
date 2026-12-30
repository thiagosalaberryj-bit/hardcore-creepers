package ar.hardcorecreepers.core;

import java.util.Arrays;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.enchantment.Enchantments;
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

    static float environmentalDamage(float ordinary) { return 3 * ordinary; }
    static float creeperDamage(float ordinary) { return 1.5f * ordinary; }

    // Shared by every managed creeper, including the charged Collapse burst.
    static double blastArmorFactor(int levels) {
        return 1 - .04 * Math.clamp(levels,0,16);
    }

    public static int blastLevels(ServerPlayer player) {
        var protection=player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.BLAST_PROTECTION);
        int levels=0;
        for (var piece:player.getArmorSlots())
            levels+=Math.clamp(piece.getEnchantmentLevel(protection),0,4);
        return levels;
    }

    // Vanilla damage = 1 + power * exposure curve. Preserve the larger footprint but
    // evaluate that curve at ordinary power before applying the event multiplier.
    static float blastDamage(float raw, float normal, float power) {
        return raw <= 0 || power <= 0 ? 0 : creeperDamage(1 + (raw - 1) * normal / power);
    }

    public static EntityBasedExplosionDamageCalculator collapseBlast(Creeper source, float normal) {
        return new EntityBasedExplosionDamageCalculator(source) {
            @Override public float getEntityDamageAmount(Explosion explosion, Entity victim) {
                float raw = super.getEntityDamageAmount(explosion, victim);
                if (victim instanceof ServerPlayer && GlobalCombat.collapse(source))
                    return Core.playerBlast(source, explosion.radius(), victim.position().distanceTo(explosion.center()),
                        raw, normal);
                return blastDamage(raw, normal, explosion.radius());
            }
        };
    }
}
