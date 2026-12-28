package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Stride;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Both movement prediction and server collision checks use the equipped pair. */
@Mixin(LivingEntity.class)
abstract class StrideMixin {
    @org.spongepowered.asm.mixin.injection.Inject(method="jumpFromGround",at=@At("HEAD"),cancellable=true)
    private void hc5$gravity(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (((LivingEntity)(Object)this).hasEffect(ar.hardcorecreepers.core.GForce.EFFECT)) ci.cancel();
    }

    @ModifyReturnValue(method="maxUpStep", at=@At("RETURN"))
    private float hc5$step(float original) {
        return original < 1 && (Object)this instanceof Player p && Stride.active(p) > 0 ? 1 : original;
    }

    @ModifyReturnValue(method="getFrictionInfluencedSpeed", at=@At("RETURN"))
    private float hc5$groundSprint(float original) {
        if ((Object)this instanceof Player p && p.onGround() && p.isSprinting())
            return original * (1 + Stride.bonusPercent(Stride.active(p)) / 100f);
        return original;
    }
}
