package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.client.MistVisuals;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Dim only the sky contribution. Block lights, night vision and server light levels stay vanilla. */
@Mixin(LightTexture.class)
abstract class MistLightMixin {
    @ModifyExpressionValue(method="updateLightTexture",at=@At(value="INVOKE",ordinal=0,
        target="Lorg/joml/Vector3f;lerp(Lorg/joml/Vector3fc;F)Lorg/joml/Vector3f;"))
    private org.joml.Vector3f hc5$collapseLight(org.joml.Vector3f light) {
        return ar.hardcorecreepers.core.CollapseAtmosphere.skylight(light);
    }

    @ModifyExpressionValue(method="updateLightTexture", at=@At(value="INVOKE", ordinal=1,
        target="Lnet/minecraft/client/renderer/LightTexture;getBrightness(Lnet/minecraft/world/level/dimension/DimensionType;I)F"))
    private float hc5$blockLight(float brightness) {
        return brightness * ar.hardcorecreepers.core.client.DepthsVisuals.light();
    }

    @ModifyExpressionValue(method="updateLightTexture", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/multiplayer/ClientLevel;getSkyDarken(F)F"))
    private float hc5$mistSkylight(float daylight) {
        float storm = ar.hardcorecreepers.core.client.StormSky.strength();
        if (storm>0) return Mth.lerp(storm, daylight, ar.hardcorecreepers.core.client.StormSky.daylight());
        return Mth.lerp(MistVisuals.intensity(), daylight, .15f + .18f * daylight);
    }
}
