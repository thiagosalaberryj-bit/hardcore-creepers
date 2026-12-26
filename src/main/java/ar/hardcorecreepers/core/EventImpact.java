package ar.hardcorecreepers.core;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Only these environmental strikes cap equipment mitigation. Keep the original damage type
 * and pass through the normal health, resistance, absorption and death hooks once. */
class EventImpact extends DamageSource {
    private final float minimum;

    EventImpact(DamageSource type,float minimum) {
        super(type.typeHolder());
        this.minimum=minimum;
    }

    static void limitMitigation(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer) || !(event.getSource() instanceof EventImpact hit)
            || hit.minimum<=0) return;
        event.addReductionModifier(Reduction.ARMOR,(damage,reduction) ->
            Math.min(reduction,Math.max(0,damage.getNewDamage()-hit.minimum)));
        event.addReductionModifier(Reduction.ENCHANTMENTS,(damage,reduction) -> {
            // Resistance is applied between armor and enchantments. Scale the floor by the
            // fraction it let through, without restoring blocked or already absorbed damage.
            float remaining=damage.getNewDamage();
            float beforeEffects=remaining+damage.getReduction(Reduction.MOB_EFFECTS);
            if (beforeEffects<=0) return reduction;
            float minimum=hit.minimum*(remaining/beforeEffects);
            return Math.min(reduction,Math.max(0,remaining-minimum));
        });
    }
}
