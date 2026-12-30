package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Diploma;
import ar.hardcorecreepers.core.EventGoal;
import ar.hardcorecreepers.core.WorldEvent;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** A read-only copy of the placed certificate. Never look up the viewer's own progress. */
public final class CertificateScreen extends Screen {
    private static final ResourceLocation FRAME = ResourceLocation.parse("hc5core:textures/block/chronicler_certificate.png");
    private final CompoundTag dates;
    private final List<WorldEvent> events;
    private final String owner;

    private CertificateScreen(Diploma.Record record) {
        super(Component.translatable("hc5core.book.goal.57.name"));
        var data = record.details();
        dates = data.getCompound("firstWin").copy();
        events = record.events();
        owner = data.getString("owner");
    }

    public static void open(Diploma.Record record) {
        Minecraft.getInstance().setScreen(new CertificateScreen(record));
    }

    @Override public boolean isPauseScreen() { return false; }

    private Component date(WorldEvent event) {
        int day = dates.getInt(event.id());
        return day > 0 ? Component.translatable("hc5core.book.level", day) : Component.literal("—");
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        int x = width / 2, y = (height - 232) / 2;
        g.blit(FRAME, x - 150, y, 0, 0, 300, 232, 300, 232);
        g.drawCenteredString(font, title, x, y + 22, 0xffffca75);
        g.drawCenteredString(font, Component.translatable("hc5core.chronicler.signature", owner,
            events.size(), events.size()), x, y + 35, 0xfffff1d6);
        g.drawCenteredString(font, Component.translatable("hc5core.chronicler.range", date(events.getFirst()),
            date(events.getLast())), x, y + 48, 0xffebb799);
        int start = y + 65 + (8 - events.size()) * 7;
        for (int i = 0; i < events.size(); i++) {
            var event = events.get(i);
            int row = start + i * 15;
            g.renderFakeItem(GoalIcons.at(EventGoal.emblem(event)), x - 117, row);
            g.drawString(font, Component.translatable("hc5core.events." + event.id()), x - 96, row + 4, 0xffffeed4);
            var day = date(event);
            g.drawString(font, day, x + 117 - font.width(day), row + 4, 0xffffca75);
        }
    }
}
