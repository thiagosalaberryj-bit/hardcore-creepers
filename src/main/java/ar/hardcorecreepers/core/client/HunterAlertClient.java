package ar.hardcorecreepers.core.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class HunterAlertClient {
    private static final int DURATION = 26;
    private static int hunter = -1;
    private static long started;

    private HunterAlertClient() {}

    public static void show(int id) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        long now = level.getGameTime();
        // Several hunters can acquire the same player on the same tick.
        if (hunter != -1 && now >= started && now - started < 60) return;
        hunter = id;
        started = now;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        hunter = -1;
    }

    @SubscribeEvent
    public static void name(RenderNameTagEvent event) {
        if (event.getEntity().getId() != hunter || !(event.getEntity() instanceof Creeper c)) return;
        long age = c.level().getGameTime() - started;
        if (age < 0 || age >= 14) return;
        String text = Component.translatable("hc5core.variant.cazador").getString();
        if (!event.getContent().getString().equals(text)) return;
        // Resolve the scrambled letters from left to right without changing the actual name.
        int cut = Math.min(text.length(), (int)age);
        var label = Component.literal(text.substring(0, cut)).withStyle(ChatFormatting.BOLD, ChatFormatting.RED);
        if (cut < text.length()) {
            label.append(Component.literal(text.substring(cut)).withStyle(ChatFormatting.OBFUSCATED, ChatFormatting.DARK_RED));
        }
        event.setContent(label);
    }

    @SubscribeEvent
    public static void draw(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (hunter == -1 || mc.level == null || mc.player == null || !mc.player.isAlive()
            || mc.player.isSpectator() || mc.options.hideGui) return;
        float age = mc.level.getGameTime() - started + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        if (age < 0 || age >= DURATION) return;
        int alpha = Math.round(255 * Math.min(1, (DURATION - age) / 10));
        if (alpha < 4) return;
        float shake = Math.max(0, 1 - age / 9);
        float scale = 1.25f + .38f * shake * shake;
        var gui = event.getGuiGraphics();
        var text = Component.translatable("hc5core.hunter.spotted").withStyle(ChatFormatting.BOLD);
        var pose = gui.pose();
        pose.pushPose();
        pose.translate(gui.guiWidth() * .5f + shake * Mth.sin(age * 3.1f) * 2,
            gui.guiHeight() * .30f + shake * Mth.cos(age * 4.2f), 0);
        pose.scale(scale, scale, 1);
        int x = -mc.font.width(text) / 2;
        gui.drawString(mc.font, text, x + 1, 1, alpha << 24 | 0x340209, false);
        gui.drawString(mc.font, text, x, 0, alpha << 24 | 0xFF4141, false);
        pose.popPose();
    }
}
