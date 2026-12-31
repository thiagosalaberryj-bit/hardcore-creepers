package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class PulseIslandRenderer extends EntityRenderer<PulseIsland> {
    private PulseIslandRenderer(EntityRendererProvider.Context ctx) { super(ctx); }
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(RisingBlock.ISLAND.get(),PulseIslandRenderer::new);
    }
    @Override public ResourceLocation getTextureLocation(PulseIsland e) { return InventoryMenu.BLOCK_ATLAS; }

    @Override public void render(PulseIsland e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        var renderer=Minecraft.getInstance().getBlockRenderer();
        // At touchdown, hide overlapping faces just inside the restored ground.
        pose.pushPose();
        var origin=e.blockPosition().above(3);
        if(!e.level().getBlockState(origin).getCollisionShape(e.level(),origin).isEmpty())
            pose.translate(0,-.01,0);
        int[] cells=e.shape();
        for(int i=0;i+3<cells.length;i+=4) {
            pose.pushPose();
            pose.translate(cells[i]-.5,3+cells[i+1],cells[i+2]-.5);
            renderer.renderSingleBlock(Block.stateById(cells[i+3]),pose,buffers,light,OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            pose.popPose();
        }
        pose.popPose();
    }
}
