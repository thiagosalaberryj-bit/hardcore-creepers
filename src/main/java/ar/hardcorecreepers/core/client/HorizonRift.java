package ar.hardcorecreepers.core.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;

/** Both cloud passes and the sky evaluate the same tear along a world-space ray. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class HorizonRift {
    private static ShaderInstance sky,clouds;

    @SubscribeEvent public static void shaders(RegisterShadersEvent e) throws java.io.IOException {
        var resources=e.getResourceProvider();
        e.registerShader(new ShaderInstance(resources,ResourceLocation.parse("hc5core:horizon_sky"),
            DefaultVertexFormat.POSITION),s -> sky=s);
        e.registerShader(new ShaderInstance(resources,ResourceLocation.parse("hc5core:horizon_clouds"),
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL),s -> clouds=s);
    }

    public static ShaderInstance cloudShader(ShaderInstance vanilla) {
        float alpha=HorizonSky.opacity();
        if (alpha<=0 || clouds==null || HorizonSky.opening()<4.4) return vanilla;
        var mc=Minecraft.getInstance();
        var camera=mc.gameRenderer.getMainCamera();
        if (camera.getFluidInCamera()!=FogType.NONE || mc.player==null ||
            mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.DARKNESS)) return vanilla;
        alpha*=1-Math.min(1f,GasMist.inside(camera)/.75f);
        clouds.safeGetUniform("Rift").set((float)HorizonSky.opening(),alpha);
        clouds.safeGetUniform("StepCorrection").set(EventSkyView.inverseStep(camera));
        return clouds;
    }

    static void draw(Matrix4f view,float alpha,float field,float motion,float force,float pulse) {
        if (sky==null || HorizonSky.opening()<4.4) return;
        sky.safeGetUniform("Rift").set((float)HorizonSky.opening(),alpha);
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
