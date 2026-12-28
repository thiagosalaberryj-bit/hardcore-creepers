package ar.hardcorecreepers.core.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Obtain the same interpolated step transform that Minecraft put in the projection. */
@Mixin(GameRenderer.class)
public interface StormViewInvoker {
    @Invoker("bobView")
    void hc5$stepTransform(PoseStack pose, float partialTick);
}
