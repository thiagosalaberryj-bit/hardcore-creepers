package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.LunarStudy;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(LevelRenderer.class)
abstract class LunarStudyMixin {
    @ModifyConstant(method="renderSky",constant=@Constant(floatValue=20.0F))
    private float hc5$radius(float radius) {
        return radius*LunarStudy.scale();
    }

    @WrapOperation(method="renderSky",
        slice=@Slice(from=@At(value="FIELD",target="Lnet/minecraft/client/renderer/LevelRenderer;MOON_LOCATION:Lnet/minecraft/resources/ResourceLocation;")),
        at=@At(value="INVOKE",ordinal=0,target="Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"))
    private void hc5$lunarStudy(MeshData mesh, Operation<Void> original) {
        var old=RenderSystem.getShader();
        var shader=LunarStudy.shader();
        if (shader==null) { original.call(mesh); return; }
        try {
            RenderSystem.setShader(() -> shader);
            original.call(mesh);
        } finally {
            RenderSystem.setShader(() -> old);
        }
    }
}
