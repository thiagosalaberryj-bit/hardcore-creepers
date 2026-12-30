package ar.hardcorecreepers.core.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** Bookmarks fit along the top edge on narrow screens. */
final class BookRibbon extends Button {
    enum Section {
        GUIDE("guide", 0xff346540, new int[]{0xff,0x99,0x99,0xe7,0xc3,0xc3,0xdb,0xff}),
        GOALS("goals", 0xffae6c14, new int[]{0x3e,0x7f,0x55,0x3e,0x08,0x08,0x3e}),
        RECORD("record", 0xff96372b, new int[]{0x01,0x01,0x05,0x15,0x15,0x55,0x55}),
        EVENTS("events", 0xff634087, new int[]{0x3c,0x76,0xe7,0xcf,0xf3,0xe7,0x6e,0x3c});

        final Component title;
        final int color;
        final int[] icon;

        Section(String key, int color, int[] icon) {
            this.title = Component.translatable("hc5core.book." + key);
            this.color = color;
            this.icon = icon;
        }
    }

    private final Section section;
    private final boolean selected;

    BookRibbon(int x, int y, boolean compact, Section section, boolean selected, Runnable action) {
        super(x, y, compact ? 21 : 22, compact ? 15 : 25, section.title, b -> action.run(), DEFAULT_NARRATION);
        this.section = section;
        this.selected = selected;
        setTooltip(Tooltip.create(section.title));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean highlight = selected || isHoveredOrFocused();
        int edge = highlight ? 0xffffd678 : 0xff44231b;
        g.fill(x, y, x + w, y + h, edge);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, section.color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, 0x40ffffff);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, 0x40000000);
        int scale = h > 16 ? 2 : 1;
        int size = section.icon.length;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if ((section.icon[row] & (1 << (size - col - 1))) == 0) continue;
                int u = x + (w - size * scale) / 2 + col * scale;
                int v = y + (h - size * scale) / 2 + row * scale;
                g.fill(u, v, u + scale, v + scale, highlight ? 0xfffff5c9 : 0xffedcf91);
            }
        }
    }
}
