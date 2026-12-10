package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Core;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.github.flemmli97.improvedmobs.common.events.EventCalls", remap = false)
abstract class ImprovedMobsDamageMixin {
    @Inject(method = "hurtEvent", at = @At("HEAD"), cancellable = true, remap = false)
    private static void hc5$skipManagedExplosion(LivingEntity victim, DamageSource source, float damage,
                                                CallbackInfoReturnable<Float> result) {
        if (Core.managedExplosion(source) != null) result.setReturnValue(damage);
    }
}
