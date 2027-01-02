package ar.hardcorecreepers.core.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

/** One translucent pass drawn before the HUD, only while a sand wave affects the player. */
@EventBusSubscriber(modid="hc5core", value=Dist.CLIENT)
public final class SandGust {
    private static ShaderInstance shader;

    @SubscribeEvent public static void register(RegisterShadersEvent event) throws java.io.IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.parse("hc5core:sand_gust"), DefaultVertexFormat.POSITION), s -> shader = s);
    }

    static void draw(GuiGraphics gui, float seconds, float alpha, float particles) {
        if (shader == null || gui.guiHeight() == 0) return;
        gui.flush();
        var previous = RenderSystem.getShader();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        try {
            shader.safeGetUniform("Gust").set(seconds,alpha,gui.guiWidth()/(float)gui.guiHeight(),particles);
            RenderSystem.setShader(() -> shader);
            var quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION);
            quad.addVertex(-1,-1,0);
            quad.addVertex(1,-1,0);
            quad.addVertex(1,1,0);
            quad.addVertex(-1,1,0);
            BufferUploader.drawWithShader(quad.buildOrThrow());
        } finally {
            RenderSystem.setShader(() -> previous);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }
}
