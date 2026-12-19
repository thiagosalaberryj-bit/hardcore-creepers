package ar.hardcorecreepers.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** The selected bookmark expands in place. All four together fill the page. */
final class EntryTab extends Button {
    private static final int[][] ICONS = {
        {0x0c6,0x1ef,0x1ff,0x1ff,0x0fe,0x07c,0x038,0x010,0x000}, // heart
        {0x00c,0x018,0x030,0x070,0x0fe,0x01c,0x018,0x030,0x060}, // bolt
        {0x010,0x038,0x07c,0x038,0x07c,0x0fe,0x1ff,0x010,0x038}, // pine
        {0x0fe,0x0c2,0x0de,0x0c2,0x0de,0x0c2,0x0fe,0x082,0x0fe}  // journal
    };
    private final int icon;
    private final boolean selected;

    EntryTab(int x, int y, int width, Component name, int icon, boolean selected, Runnable action) {
        super(x, y, width, 21, name, b -> action.run(), DEFAULT_NARRATION);
        this.icon = icon;
        this.selected = selected;
        if (!selected) setTooltip(Tooltip.create(name));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
        int x = getX(), y = getY(), w = getWidth(), bottom = y + getHeight();
        boolean hover = isHoveredOrFocused();
        int ink = hover ? 0xffffedc2 : selected ? 0xff26533c : 0xff842f21;
        g.fill(x, y, x + w, bottom, hover ? 0xff77452d : selected ? 0x2662300c : 0x1062300c);
        if (icon > 0) g.fill(x, y + 3, x + 1, bottom - 4, 0x55835231);
        g.fill(x, bottom - (selected ? 2 : 1), x + w, bottom, selected ? 0xff26533c : 0xffbc905e);
        var font = Minecraft.getInstance().font;
        int start = x + (w - 9 - (selected ? 4 + font.width(getMessage()) : 0)) / 2;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if ((ICONS[icon][row] & (0x100 >> col)) != 0)
                    g.fill(start + col, y + 5 + row, start + col + 1, y + 6 + row, ink);
            }
        }
        if (selected) g.drawString(font, getMessage(), start + 13, y + 6, ink, false);
    }
}
