package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Diploma;
import ar.hardcorecreepers.core.EventGoal;
import ar.hardcorecreepers.core.WorldEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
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
        var events = record.events();
        if (!events.isEmpty()) {
            line(pose, buffers, light, -16, 1, 0xffca75, Component.translatable("hc5core.book.goal.57.name"));
            line(pose, buffers, light, -2, 1.35f, 0xfff1d6, Component.literal(data.getString("owner")));
            line(pose, buffers, light, 9, .8f, 0xe9bd9c, Component.translatable("hc5core.chronicler.inscription"));
            line(pose, buffers, light, 17, .8f, 0xe9bd9c, Component.translatable("hc5core.chronicler.world"));
            for (int i = 0; i < events.size(); i++) {
                // Read clockwise along the copper frame, leaving the bottom seal clear.
                int columns = Math.min(4, events.size());
                float x = i < columns ? (i - (columns - 1) / 2f) * 23 : LOWER_ROW[i - columns];
                emblem(events.get(i), pose, buffers, light, overlay, x, i < columns ? -35 : 33);
            }
            pose.popPose();
            return;
        }
        line(pose, buffers, light, -31, 1, 0x174730, Component.translatable("hc5core.book.certificate"));
        line(pose, buffers, light, -15, 1.38f, 0x862b1b, Component.literal(data.getString("owner")));
        line(pose, buffers, light, -1, .86f, 0x603a21, Component.translatable("hc5core.book.goal.7.name"));
        line(pose, buffers, light, 12, .8f, 0x443721, Component.translatable("hc5core.book.level", data.getLong("day"))
            .append(" · ").append(Component.translatable("hc5core.profile." + data.getString("profile"))));
        line(pose, buffers, light, 22, .8f, 0x443721, Component.translatable("hc5core.book.kills").append(" " + data.getInt("kills") + " · ")
            .append(Component.translatable("hc5core.book.deaths")).append(" " + data.getInt("deaths")));
        pose.popPose();
    }

    private static final int[] LOWER_ROW = {42, 21, -21, -42};

    private static void emblem(WorldEvent event, PoseStack pose, MultiBufferSource buffers, int light,
                                int overlay, float x, float y) {
        var texture = ResourceLocation.parse("hc5core:textures/item/goals/" + EventGoal.emblem(event) + ".png");
        var vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        for (int i = 0; i < 4; i++) {
            int u = i < 2 ? 0 : 1, v = i == 1 || i == 2 ? 0 : 1;
            vertices.addVertex(pose.last(), x + 16*u - 8, y + 16*v - 8, 0).setColor(0xffffffff)
                .setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose.last(), 0, 0, -1);
        }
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
