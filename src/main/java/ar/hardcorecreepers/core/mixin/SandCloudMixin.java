package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.client.WindVisuals;
import ar.hardcorecreepers.core.client.MistVisuals;
import ar.hardcorecreepers.core.client.GasMist;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class SandCloudMixin {
    // Use vanilla precipitation, splashes and roof acoustics without touching the world's weather timers.
    @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method={"renderSnowAndRain","tickRain"},
        at=@At(value="INVOKE",target="Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"))
    private float hc5$stormRain(float rain) {
        return Math.max(rain, ar.hardcorecreepers.core.client.StormSky.rain());
    }

    @org.spongepowered.asm.mixin.injection.ModifyArg(method = "tickRain", index = 3, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/ClientLevel;playLocalSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
    private float hc5$rainVolume(float volume) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null || level.getRainLevel(1) > 0 || ar.hardcorecreepers.core.client.StormSky.rain() <= 0) return volume;
        return volume * ar.hardcorecreepers.core.BlastPreferences.EVENTS.storm.ambient()
            * ar.hardcorecreepers.core.client.EventMusic.stormEffects(false);
    }

    @Inject(method="doesMobEffectBlockSky", at=@At("RETURN"), cancellable=true)
    private void hc5$gasSky(Camera camera, CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValue() && GasMist.hidesSky(camera)) result.setReturnValue(true);
    }

    // Guard the call itself. Sodium can replace the body of renderClouds at HEAD.
    @com.llamalad7.mixinextras.injector.v2.WrapWithCondition(method="renderLevel", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/renderer/LevelRenderer;renderClouds(Lcom/mojang/blaze3d/vertex/PoseStack;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FDDD)V"))
    private boolean hc5$showClouds(LevelRenderer renderer, com.mojang.blaze3d.vertex.PoseStack pose,
            org.joml.Matrix4f view, org.joml.Matrix4f projection, float partial, double x, double y, double z) {
        return !GasMist.hidesSky(Minecraft.getInstance().gameRenderer.getMainCamera())
            && !ar.hardcorecreepers.core.CollapseAtmosphere.coversClouds()
            && ar.hardcorecreepers.core.client.HorizonSky.opacity()<=0
            && !(ar.hardcorecreepers.core.client.StormSky.strength()>.45f
                && ar.hardcorecreepers.core.BlastPreferences.EVENTS.stormClouds.get());
    }

    // The distance fog can completely replace the cloud tint when viewing from low elevations.
    @Inject(method = "renderClouds", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/FogRenderer;levelFogColor()V", shift = At.Shift.AFTER))
    private void hc5$stormcloudFog(CallbackInfo callback) {
        float mist = MistVisuals.intensity();
        if (mist > 0) {
            float[] fog = RenderSystem.getShaderFogColor();
            RenderSystem.setShaderFogColor(Mth.lerp(mist,fog[0],.13f),Mth.lerp(mist,fog[1],.08f),Mth.lerp(mist,fog[2],.21f));
            return;
        }
        float t = WindVisuals.intensity();
        if (t == 0) return;
        float[] fog = RenderSystem.getShaderFogColor();
        RenderSystem.setShaderFogColor(Mth.lerp(t, fog[0], .39f), Mth.lerp(t, fog[1], .12f),
            Mth.lerp(t, fog[2], .145f));
    }

    @Inject(method = "renderClouds", at = @At("TAIL"))
    private void hc5$stormrestoreFog(CallbackInfo callback) {
        if (WindVisuals.intensity() > 0 || MistVisuals.intensity() > 0) FogRenderer.levelFogColor();
    }
}
