package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Diploma;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class DiplomaRenderer implements BlockEntityRenderer<Diploma.Record> {
    private final Font font;
    private DiplomaRenderer(BlockEntityRendererProvider.Context context) { font = context.getFont(); }

    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Diploma.TYPE.get(), DiplomaRenderer::new);
    }

    @Override public void render(Diploma.Record record, float partial, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
        var data = record.details();
        if (data.isEmpty()) return;
        var face = record.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        pose.pushPose();
        pose.translate(.5, .5, .5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - face.toYRot()));
        pose.translate(0, 0, .435);
        pose.scale(-1f/128, -1f/128, 1f/128);
        line(pose, buffers, light, -31, 1, 0x174730, Component.translatable("hc5core.book.certificate"));
        line(pose, buffers, light, -15, 1.38f, 0x862b1b, Component.literal(data.getString("owner")));
        line(pose, buffers, light, -1, .86f, 0x603a21, Component.translatable("hc5core.book.goal.7.name"));
        line(pose, buffers, light, 12, .8f, 0x443721, Component.translatable("hc5core.book.level", data.getLong("day"))
            .append(" · ").append(Component.translatable("hc5core.profile." + data.getString("profile"))));
        line(pose, buffers, light, 22, .8f, 0x443721, Component.translatable("hc5core.book.kills").append(" " + data.getInt("kills") + " · ")
            .append(Component.translatable("hc5core.book.deaths")).append(" " + data.getInt("deaths")));
        pose.popPose();
    }

    private void line(PoseStack pose, MultiBufferSource buffers, int light, int y, float max, int color, Component text) {
        int width = font.width(text);
        float size = Math.min(max, 98f / Math.max(width, 1));
        pose.pushPose();
        pose.translate(0, y, 0);
        pose.scale(size, size, size);
        font.drawInBatch(text, -width / 2f, -4, 0xff000000 | color, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
        pose.popPose();
    }
}
