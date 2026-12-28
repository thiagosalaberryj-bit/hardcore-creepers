package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.CollapseStudy;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightTexture.class)
abstract class StudyLightMixin {
    // This multiplier affects sky light. Torches and block light keep their hue.
    @ModifyExpressionValue(method="updateLightTexture",at=@At(value="INVOKE",ordinal=0,
        target="Lorg/joml/Vector3f;lerp(Lorg/joml/Vector3fc;F)Lorg/joml/Vector3f;"))
    private Vector3f hc5$skyColor(Vector3f color) {
        return CollapseStudy.skylight(color);
    }
}
