package ar.hardcorecreepers.core;

import java.util.EnumMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class EventLabMenu extends Screen {
    private static final WorldEvent[] EVENTS = WorldEvent.values();
    private static final EnumMap<WorldEvent,Integer> BIOMES = new EnumMap<>(WorldEvent.class);
    private static EventLabKit kit = EventLabKit.PROTECTION;
    private static volatile EventLab last;
    private static int lastStartTick;
    private int page;

    private EventLabMenu() { super(Component.literal("Fenómenos · Supervivencia")); }

    @SubscribeEvent
    public static void login(ClientPlayerNetworkEvent.LoggingIn input) {
        last = null;
        if (Boolean.getBoolean("hc5.eventLab") && Minecraft.getInstance().getSingleplayerServer() != null)
            input.getPlayer().displayClientMessage(Component.literal("Pruebas · J Eventos y kits   K Repetir   O Ajustes"), false);
    }

    @SubscribeEvent
    public static void key(InputEvent.Key input) {
        if (!Boolean.getBoolean("hc5.eventLab") || input.getAction() != GLFW.GLFW_PRESS || input.getModifiers() != 0) return;
        var mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        if (mc.screen != null || mc.player == null || server == null || server.isPublished()) return;
        switch (input.getKey()) {
            case GLFW.GLFW_KEY_J -> mc.setScreen(new EventLabMenu());
            case GLFW.GLFW_KEY_K -> {
                if (last == null) mc.setScreen(new EventLabMenu());
                else launch(last);
            }
            case GLFW.GLFW_KEY_O -> EventLabOptions.open(mc);
        }
    }

    private static void submit(Consumer<ServerPlayer> action) {
        var mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) return;
        var id = mc.player.getUUID();
        mc.setScreen(null);
        server.execute(() -> {
            var player = server.getPlayerList().getPlayer(id);
            if (player != null && !server.isPublished() && server.isSingleplayerOwner(player.getGameProfile()))
                action.accept(player);
        });
    }

    private static void launch(EventLab selection) {
        var chosen = kit;
        submit(player -> {
            // A long biome search can queue multiple key presses before the next server tick.
            int tick = player.server.getTickCount();
            if (last != null && tick == lastStartTick) return;
            if (selection.start(player, chosen)) {
                lastStartTick = tick;
                last = selection;
            }
        });
    }

    private void button(Component label, int x, int y, int w, Button.OnPress onPress) {
        addRenderableWidget(Button.builder(label, onPress).bounds(x, y, w, 18).build());
    }

    @Override protected void init() {
        int rows = rows();
        int pages = Math.ceilDiv(EVENTS.length, rows);
        page = Math.min(page, pages - 1);
        int left = width / 2 - 150;
        button(Component.literal("Kit · " + kit.label + "  ›"), left, 25, 300, b -> {
            var options = EventLabKit.values();
            kit = options[(kit.ordinal() + 1) % options.length];
            rebuildWidgets();
        });
        for (int i = 0; i < rows && page*rows+i < EVENTS.length; i++) {
            var event = EVENTS[page*rows+i];
            var choices = EventLabSite.choices(event);
            int index = BIOMES.getOrDefault(event, 0);
            var terrain = choices.isEmpty() ? null : choices.get(index);
            int y = 48 + i*20;
            button(Component.translatable("hc5core.events." + event.id()), left, y, terrain == null ? 300 : 190,
                b -> launch(new EventLab(event, terrain)));
            if (terrain != null) button(Component.literal(terrain.label() + "  ›"), left+193, y, 107, b -> {
                BIOMES.put(event, (index + 1) % choices.size());
                rebuildWidgets();
            });
        }
        if (pages > 1) {
            button(Component.literal("‹"), left, height-53, 40, b -> { page = (page+pages-1)%pages; rebuildWidgets(); });
            button(Component.literal("›"), left+260, height-53, 40, b -> { page = (page+1)%pages; rebuildWidgets(); });
        }
        button(Component.literal("Detener"), left+44, height-53, 104, b -> submit(EventLab::stop));
        button(Component.literal("Reponer kit"), left+152, height-53, 104, b -> {
            var chosen = kit;
            submit(p -> p.sendSystemMessage(Component.literal(chosen.equip(p) ? "Kit repuesto." : "Falta espacio para el kit.")));
        });
        button(Component.literal("Volver"), left, height-31, 300, b -> onClose());
    }

    private int rows() { return Math.max(1, (height - 105) / 20); }

    @Override public void render(GuiGraphics g, int x, int y, float delta) {
        super.render(g, x, y, delta);
        int pages = Math.ceilDiv(EVENTS.length, rows());
        var heading = pages > 1 ? title.copy().append("   " + (page+1) + "/" + pages) : title;
        g.drawCenteredString(font, heading, width/2, 10, 0xffffcf83);
    }
}
