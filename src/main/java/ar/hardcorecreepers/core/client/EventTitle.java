package ar.hardcorecreepers.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelAccessor;

/** Only the mod's event notices use this layout. Leave the game's title and its timings alone. */
public final class EventTitle {
    private record Notice(ClientLevel level, Component title, Component subtitle, int start,
                          int fadeIn, int stay, int fadeOut) {}

    private static Notice current;

    private EventTitle() {}

    public static void show(Component title, Component subtitle, int fadeIn, int stay, int fadeOut) {
        var mc = Minecraft.getInstance();
        current = new Notice(mc.level, title, subtitle, mc.gui.getGuiTicks(), fadeIn, stay, fadeOut);
    }

    static void unload(LevelAccessor level) {
        if (current != null && current.level == level) current = null;
    }

    // Allow 40 GUI pixels for the hotbar, 90 for chat and 24 for the clock.
    static int clockY(int height, int left, int chatWidth) {
        return height - (height < 360 || left < chatWidth + 12 ? 154 : 112);
    }

    // The one-line regional clock fits even in the 20 pixels above a full-height chat.
    static int regionalTimerY(int height, int left, int chatWidth, int chatHeight) {
        int normal = clockY(height, left, chatWidth) + 12;
        return left < chatWidth + 12 ? Math.min(normal, height - 40 - chatHeight - 12) : normal;
    }

    record Layout(int center, int titleScale, int subtitleScale) {}

    static Layout layout(int height) {
        // Keep the first 32 pixels clear for advancement toasts, even at the minimum GUI height.
        int topOfClock = height - 154;
        if (height < 270) return new Layout(topOfClock - 21, 3, 1);
        return new Layout(Math.min(height / 2, topOfClock - 36), 4, 2);
    }

    static float scale(int width, int pixels, int maximum) {
        float fit = (width - 20f) / Math.max(1, pixels);
        return fit < 1 ? fit : Math.min(maximum, (int) fit);
    }

    static void draw(Minecraft mc, GuiGraphics graphics, float partialTick) {
        var notice = current;
        if (notice == null || notice.level != mc.level) return;
        float age = mc.gui.getGuiTicks() - notice.start + partialTick;
        float left = notice.fadeIn + notice.stay + notice.fadeOut - age;
        if (left <= 0) {
            current = null;
            return;
        }
        int alpha = (int) (255 * Math.min(1, Math.min(age / notice.fadeIn, left / notice.fadeOut)));
        if (alpha <= 8) return;
        int color = alpha << 24 | 0xffffff;
        var layout = layout(graphics.guiHeight());
        line(graphics, mc.font, notice.title, layout.center, layout.titleScale, -10, color);
        line(graphics, mc.font, notice.subtitle, layout.center, layout.subtitleScale, 3, color);
    }

    private static void line(GuiGraphics g, Font font, Component text, int center, int maxScale, int y, int color) {
        int width = font.width(text);
        float scale = scale(g.guiWidth(), width, maxScale);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(g.guiWidth() / 2, center, 0);
        pose.scale(scale, scale, 1);
        g.drawStringWithBackdrop(font, text, -width / 2, y, width, color);
        pose.popPose();
    }
}
