package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.client.WindVisuals;
import ar.hardcorecreepers.core.client.MistVisuals;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
abstract class SandSkyMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void hc5$stormcopperSky(CallbackInfoReturnable<Vec3> result) {
        float strength = WindVisuals.intensity();
        if (strength > 0) result.setReturnValue(result.getReturnValue().lerp(new Vec3(.91, .29, .065), .82 * strength));
        float mist = MistVisuals.intensity();
        if (mist > 0) result.setReturnValue(result.getReturnValue().lerp(new Vec3(.26, .14, .36), .82*mist));
    }
    @Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
    private void hc5$stormsmoke(CallbackInfoReturnable<Vec3> result) {
        float strength = WindVisuals.intensity();
        if (strength > 0) result.setReturnValue(result.getReturnValue().lerp(new Vec3(.51, .17, .15), strength));
        float mist = MistVisuals.intensity();
        if (mist > 0) result.setReturnValue(result.getReturnValue().lerp(new Vec3(.14,.085,.21),mist));
    }
}
