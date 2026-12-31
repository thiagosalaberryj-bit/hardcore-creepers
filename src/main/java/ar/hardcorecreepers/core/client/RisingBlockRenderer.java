package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.RisingBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class RisingBlockRenderer extends EntityRenderer<RisingBlock> {
    private RisingBlockRenderer(EntityRendererProvider.Context ctx) { super(ctx); }
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(RisingBlock.TYPE.get(),RisingBlockRenderer::new);
    }
    @Override public ResourceLocation getTextureLocation(RisingBlock e) { return InventoryMenu.BLOCK_ATLAS; }
    @Override public void render(RisingBlock e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        pose.pushPose();
        pose.translate(-.5,0,-.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(e.material(),pose,buffers,light,OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
    }
}
