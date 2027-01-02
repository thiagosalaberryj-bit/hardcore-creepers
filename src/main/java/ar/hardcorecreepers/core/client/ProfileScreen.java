package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Balance;
import java.util.EnumMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class ProfileScreen extends Screen {
    private static Balance pending;
    private final EnumMap<Balance, Button> options = new EnumMap<>(Balance.class);
    private final Balance current;
    private Balance selected;

    private ProfileScreen(Balance active) {
        super(tr("title"));
        current = selected = active;
    }

    private static Component tr(String id, Object... args) {
        return Component.translatable("hc5core.profile." + id, args);
    }

    public static void request(String id) {
        for (Balance value : Balance.values()) if (value.id().equals(id)) pending = value;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (pending != null && mc.player != null && mc.player.isAlive() && mc.screen == null && mc.getOverlay() == null) {
            mc.setScreen(new ProfileScreen(pending));
            pending = null;
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { pending = null; }

    @Override
    protected void init() {
        int x = width / 2 - 142, y = height / 2 - 104;
        int i = 0;
        for (Balance value : Balance.values()) {
            Button button = Button.builder(tr(value.id()), b -> select(value))
                .bounds(x + (i % 2) * 144, y + 44 + (i / 2) * 23, 140, 20).build();
            options.put(value, addRenderableWidget(button));
            i++;
        }
        select(selected);
        addRenderableWidget(Button.builder(tr("settings"), b -> minecraft.setScreen(new ConfigurationScreen(
            ModList.get().getModContainerById("hc5core").orElseThrow(), this))).bounds(x, y + 161, 140, 20).build());
        addRenderableWidget(Button.builder(tr("apply"), b -> {
            var connection = minecraft.getConnection();
            if (connection != null) {
                String prefix = connection.getCommands().getRoot().getChild("hc5") == null ? "hc5_profile " : "hc5 perfil ";
                connection.sendCommand(prefix + selected.id());
            }
            onClose();
        }).bounds(x + 144, y + 161, 140, 20).build());
    }

    private void select(Balance value) {
        selected = value;
        options.forEach((v, b) -> b.setMessage(v == selected
            ? Component.literal("▶ ").append(tr(v.id())).withColor(0xADFF83) : tr(v.id())));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        int cx = width / 2, y = height / 2 - 104;
        g.drawCenteredString(font, "HARDCORE CREEPERS", cx, y, 0xA7EB7A);
        g.drawCenteredString(font, title, cx, y + 15, 0xFFFFFF);
        g.drawCenteredString(font, tr("active", tr(current.id())), cx, y + 29, 0xCCCCCC);
        g.fill(cx - 142, y + 93, cx + 142, y + 155, 0xB4101115);
        g.fill(cx - 142, y + 93, cx - 140, y + 155, 0xFF91CB62);
        int lineY = y + 100;
        for (var line : font.split(tr(selected.id() + ".info"), 268)) {
            g.drawCenteredString(font, line, cx, lineY, 0xFFFFFF);
            lineY += 10;
        }
        boolean im = ModList.get().isLoaded("improvedmobs");
        g.drawCenteredString(font, tr(im ? "imOn" : "imOff"), cx, y + 140, im ? 0xA7EB7A : 0xBBBBBB);
        g.drawCenteredString(font, tr("return"), cx, y + 189, 0xDDDDDD);
    }
}
