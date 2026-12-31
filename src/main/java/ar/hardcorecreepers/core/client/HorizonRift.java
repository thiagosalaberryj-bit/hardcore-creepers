package ar.hardcorecreepers.core.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;

/** Project the tear along a world-space ray. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class HorizonRift {
    private static ShaderInstance sky;

    @SubscribeEvent public static void shaders(RegisterShadersEvent e) throws java.io.IOException {
        var resources=e.getResourceProvider();
        e.registerShader(new ShaderInstance(resources,ResourceLocation.parse("hc5core:horizon_sky"),
            DefaultVertexFormat.POSITION),s -> sky=s);
    }

    static void draw(Matrix4f view,float open,float alpha,float field,float motion,float force,float pulse) {
        if (sky==null || open<4.4f) return;
        sky.safeGetUniform("Rift").set(open,alpha);
        sky.safeGetUniform("Starlight").set(field);
        sky.safeGetUniform("Evolution").set(motion,force,pulse);
        sky.safeGetUniform("SkyView").set(view);
        RenderSystem.setShader(() -> sky);
        var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION);
        for (int d:new int[]{-16,16}) {
            b.addVertex(d,-16,-16); b.addVertex(d,16,-16); b.addVertex(d,16,16); b.addVertex(d,-16,16);
            b.addVertex(-16,d,-16); b.addVertex(16,d,-16); b.addVertex(16,d,16); b.addVertex(-16,d,16);
            b.addVertex(-16,-16,d); b.addVertex(16,-16,d); b.addVertex(16,16,d); b.addVertex(-16,16,d);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }
}
