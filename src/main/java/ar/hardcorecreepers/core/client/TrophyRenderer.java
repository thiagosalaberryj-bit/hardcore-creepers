package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import ar.hardcorecreepers.core.Trophies;
import ar.hardcorecreepers.core.TrophyBlock;
import ar.hardcorecreepers.core.TrophyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class TrophyRenderer implements BlockEntityRenderer<TrophyEntity> {
    private static final ResourceLocation SKIN = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png");
    private static final ResourceLocation GOLD = ResourceLocation.parse("hc5core:textures/entity/tempestad_gold.png");
    private static final ResourceLocation CHARGED = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");
    private final CreeperModel<Creeper> model;
    private final CreeperModel<Creeper> aura;
    private final Font font;

    public TrophyRenderer(BlockEntityRendererProvider.Context context) {
        model = new CreeperModel<>(context.bakeLayer(ModelLayers.CREEPER));
        aura = new CreeperModel<>(context.bakeLayer(ModelLayers.CREEPER_ARMOR));
        font = context.getFont();
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Trophies.TYPE.get(), TrophyRenderer::new);
    }

    @Override
    public AABB getRenderBoundingBox(TrophyEntity trophy) {
        return new AABB(trophy.getBlockPos()).expandTowards(0, 1, 0);
    }

    @Override
    public void render(TrophyEntity trophy, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Variant v = trophy.variant();
        float scale = .5f * TrophyBlock.scale(v);
        var facing = trophy.getBlockState().getValue(TrophyBlock.FACING);
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        pose.pushPose();
        pose.translate(0, .5 + scale * 1.5, 0);
        pose.scale(-scale, -scale, scale);
        var skin = RenderType.entityCutoutNoCull(trophy.gold() ? GOLD : SKIN);
        model.renderToBuffer(pose, buffers.getBuffer(skin), light, overlay);
        // Same layer, UV scroll and tint as CreeperPowerLayer, without spawning a mob.
        if (v == Variant.TEMPESTAD && trophy.getLevel() != null) {
            float offset = (trophy.getLevel().getGameTime() % 100 + partial) * .01f;
            aura.renderToBuffer(pose, buffers.getBuffer(RenderType.energySwirl(CHARGED, offset, offset)),
                light, OverlayTexture.NO_OVERLAY, 0xff808080);
        }
        var mc = Minecraft.getInstance();
        var camera = mc.gameRenderer.getMainCamera();
        double distance = camera.getPosition().distanceToSqr(trophy.getBlockPos().getCenter());
        pose.popPose();
        if (distance < 16*16) {
            line(pose, buffers, name(trophy), 5.1f, .013f, light);
            line(pose, buffers, shortCount(trophy.kills()), 2.78f, .0148f, light);
        }
        pose.popPose();
        if (distance < 8*8 && mc.player != null && mc.player.isShiftKeyDown() && !mc.options.hideGui && mc.screen == null) {
            var text = name(trophy);
            float width = font.width(text);
            float size = Math.min(.014f, .86f / Math.max(1, width));
            pose.pushPose();
            pose.translate(.5, .76 + scale * 1.625, .5);
            pose.mulPose(camera.rotation());
            pose.scale(size, -size, size);
            font.drawInBatch(text, -width/2, -4, trophy.gold() ? 0xffffdb60 : 0xffffffff, true,
                pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            pose.popPose();
        }
    }

    private void line(PoseStack pose, MultiBufferSource buffers, Component text, float y, float max, int light) {
        int width = font.width(text);
        float scale = Math.min(max, .668f / Math.max(1, width));
        pose.pushPose();
        pose.translate(0, y / 16, -.431);
        pose.scale(-scale, -scale, scale);
        font.drawInBatch(text, -width / 2f, -3.5f, 0xff291306, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
        pose.popPose();
    }

    private static Component name(TrophyEntity trophy) {
        return Component.translatable(trophy.gold() ? "hc5core.trophy.gold" : "hc5core.variant." + trophy.variant().getSerializedName());
    }

    private static boolean spanish() { return Minecraft.getInstance().options.languageCode.startsWith("es"); }

    private static String exact(int n) {
        if (n < 1000) return Integer.toString(n);
        return NumberFormat.getIntegerInstance(spanish() ? Locale.GERMANY : Locale.US).format(n);
    }

    private static Component count(int n) {
        return Component.translatable(n == 1 ? "hc5core.trophy.kill" : "hc5core.trophy.kills", exact(n));
    }

    private Component shortCount(int n) {
        if (n < 10000) {
            var value = count(n);
            return font.width(value) <= 55 ? value : Component.literal(exact(n));
        }
        int divisor = n >= 1_000_000_000 ? 1_000_000_000 : n >= 1_000_000 ? 1_000_000 : 1000;
        String suffix = divisor == 1000 ? "thousand" : divisor == 1_000_000 ? "million" : "billion";
        int decimal = n % divisor / (divisor / 10);
        String number = Integer.toString(n / divisor);
        if (decimal > 0) number += (spanish() ? "," : ".") + decimal;
        return Component.translatable("hc5core.trophy." + suffix, number);
    }

    @SubscribeEvent
    public static void inspect(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.options.hideGui || mc.screen != null ||
            !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        var pos = hit.getBlockPos();
        if (mc.level.getBlockState(pos).getBlock() instanceof TrophyBlock.Top) pos = pos.below();
        if (!(mc.level.getBlockState(pos).getBlock() instanceof TrophyBlock)
            || !(mc.level.getBlockEntity(pos) instanceof TrophyEntity trophy)) return;
        var gui = event.getGuiGraphics();
        var title = name(trophy);
        var info = Component.empty();
        if (!trophy.ownerName().isEmpty())
            info.append(Component.translatable("hc5core.trophy.owner", trophy.ownerName())).append(" · ");
        info.append(count(trophy.kills()));
        int x = gui.guiWidth() / 2;
        int w = Math.max(mc.font.width(title), mc.font.width(info)) / 2 + 8;
        gui.fill(x - w, 7, x + w, 35, 0xc5181213);
        gui.fill(x - w, 7, x + w, 8, 0xffe3ac46);
        gui.drawCenteredString(mc.font, title, x, 11, 0xffffd469);
        gui.drawCenteredString(mc.font, info, x, 23, 0xfffff3d8);
    }
}
