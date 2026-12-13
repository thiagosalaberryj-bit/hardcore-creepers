package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Bestiary;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class BestiaryToast implements Toast {
    private final String token;
    private Component title, body;
    private int goal;
    private long started = -1;

    private BestiaryToast(String token) { this.token = token; }
    @Override public Object getToken() { return token; }

    public static void show(String kind, String id) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        // Coalesce discoveries in a busy fight. World and completion notices keep their own slots.
        boolean achievement = kind.equals("goalUnlocked");
        String token = id.isEmpty() || achievement ? kind : "discovery";
        BestiaryToast toast = mc.getToasts().getToast(BestiaryToast.class, token);
        boolean fresh = toast == null;
        if (fresh) toast = new BestiaryToast(token);
        toast.title = Component.translatable("hc5core.book." + kind);
        toast.goal = achievement ? Integer.parseInt(id) : 0;
        toast.body = achievement ? Component.translatable("hc5core.book.goal." + id + ".name")
            : id.isEmpty() ? Component.translatable("hc5core.book." + kind + ".text")
            : Component.translatable("hc5core.variant." + id);
        toast.started = -1;
        if (fresh) mc.getToasts().addToast(toast);
    }

    @Override
    public Visibility render(GuiGraphics g, ToastComponent toasts, long ms) {
        if (started < 0) started = ms;
        if (toasts.getMinecraft().screen instanceof BestiaryScreen) return Visibility.HIDE;
        var font = toasts.getMinecraft().font;
        g.blitSprite(ResourceLocation.withDefaultNamespace("toast/advancement"), 0, 0, width(), height());
        g.renderFakeItem(goal == 0 ? Bestiary.BOOK.toStack() : GoalIcons.at(goal), 8, 8);
        g.drawString(font, title, 30, 7, 0xffffcf59, false);
        String text = body.getString();
        if (font.width(text) > width() - 34) text = font.plainSubstrByWidth(text, width() - 42) + "…";
        g.drawString(font, text, 30, 18, 0xffffffff, false);
        return ms - started < 4500 * toasts.getNotificationDisplayTimeMultiplier() ? Visibility.SHOW : Visibility.HIDE;
    }
}
