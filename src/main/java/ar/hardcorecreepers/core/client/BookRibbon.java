package ar.hardcorecreepers.core.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** The same three bookmarks fit along the top edge on narrow screens. */
final class BookRibbon extends Button {
    enum Section {
        GUIDE("guide", 0xff346540, new int[]{0x00,0x77,0x77,0x77,0x77,0x77,0x08}),
        GOALS("goals", 0xffae6c14, new int[]{0x3e,0x7f,0x55,0x3e,0x08,0x08,0x3e}),
        RECORD("record", 0xff96372b, new int[]{0x03,0x03,0x1b,0x1b,0x7b,0x7b,0x7b});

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
        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 7; col++) {
                if ((section.icon[row] & (64 >> col)) == 0) continue;
                int u = x + (w - 7 * scale) / 2 + col * scale;
                int v = y + (h - 7 * scale) / 2 + row * scale;
                g.fill(u, v, u + scale, v + scale, highlight ? 0xfffff5c9 : 0xffedcf91);
            }
        }
    }
}
