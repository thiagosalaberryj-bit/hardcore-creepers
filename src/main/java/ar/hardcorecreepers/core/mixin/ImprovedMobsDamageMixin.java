package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Core;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.github.flemmli97.improvedmobs.common.events.EventCalls", remap = false)
abstract class ImprovedMobsDamageMixin {
    // Improved Mobs adds the riding goals on load, before natural variants get their tags.
    // Cancelling EntityMountEvent alone still lets the goals summon a ride.
    @Inject(method = "onEntityLoad(Lnet/minecraft/world/entity/Mob;)V", at = @At("RETURN"),
        remap = false, require = 0)
    private static void hc5$removeRidingGoals(Mob mob, CallbackInfo ci) {
        if (!(mob instanceof Creeper)) return;
        mob.goalSelector.removeAllGoals(goal -> switch (goal.getClass().getName()) {
            case "io.github.flemmli97.improvedmobs.common.entities.ai.FlyRidingGoal",
                 "io.github.flemmli97.improvedmobs.common.entities.ai.WaterRidingGoal" -> true;
            default -> false;
        });
    }

    @Inject(method = "hurtEvent", at = @At("HEAD"), cancellable = true, remap = false)
    private static void hc5$skipManagedExplosion(LivingEntity victim, DamageSource source, float damage,
                                                CallbackInfoReturnable<Float> result) {
        if (Core.managedExplosion(source) != null) result.setReturnValue(damage);
    }
}
