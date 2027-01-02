package ar.hardcorecreepers.core;

import java.util.EnumMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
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
    private static int chosenDay;
    private EventLabDay settings;
    private EditBox dayInput;
    private final EnumMap<WorldEvent,Button> events = new EnumMap<>(WorldEvent.class);

    private EventLabMenu() {
        super(Component.literal("Fenómenos · Supervivencia"));
        // Read the world profile on the server, including changes made via /hc5 perfil.
        submit(false, this::refreshProfile);
    }

    private void refreshProfile(ServerPlayer player) {
        var current = EventLabDay.snapshot(player);
        var mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.screen != this) return;
            settings = current;
            if (chosenDay == 0) chosenDay = current.initial();
            rebuildWidgets();
        });
    }

    @SubscribeEvent
    public static void login(ClientPlayerNetworkEvent.LoggingIn input) {
        last = null;
        chosenDay = 0;
        if (Minecraft.getInstance().getSingleplayerServer() != null)
            input.getPlayer().displayClientMessage(Component.literal("Pruebas · J Eventos y kits   K Repetir   ")
                .append(Component.keybind("key.hc5core.event_settings")).append(" Ajustes"), false);
    }

    @SubscribeEvent
    public static void key(InputEvent.Key input) {
        if (input.getAction() != GLFW.GLFW_PRESS || input.getModifiers() != 0) return;
        var mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        if (mc.screen != null || mc.player == null || server == null || server.isPublished()) return;
        switch (input.getKey()) {
            case GLFW.GLFW_KEY_J -> mc.setScreen(new EventLabMenu());
            case GLFW.GLFW_KEY_K -> {
                if (last == null) mc.setScreen(new EventLabMenu());
                else launch(last);
            }
        }
    }

    private static void submit(Consumer<ServerPlayer> action) {
        submit(true, action);
    }

    private static void submit(boolean close, Consumer<ServerPlayer> action) {
        var mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) return;
        var id = mc.player.getUUID();
        if (close) mc.setScreen(null);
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

    private Button button(Component label, int x, int y, int w, Button.OnPress onPress) {
        return addRenderableWidget(Button.builder(label, onPress).bounds(x, y, w, 18).build());
    }

    private int day() {
        return dayInput.getValue().isEmpty() ? 0 : Integer.parseInt(dayInput.getValue());
    }

    private void adjustDay(int offset) {
        int value = Math.clamp((day() == 0 ? chosenDay : day()) + offset, 1, EventLabDay.MAX);
        dayInput.setValue(Integer.toString(value));
        setFocused(null);
    }

    private void updateEvents() {
        int day = day();
        if (day > 0) chosenDay = day;
        events.forEach((event, button) -> {
            int first = settings.unlocks().get(event);
            var title = Component.translatable("hc5core.events." + event.id());
            button.active = first > 0 && day >= first;
            var label = first == 0 ? Component.literal("× ").append(title)
                : day < first ? Component.literal("Día " + first + " · ").append(title) : title;
            button.setMessage(label);
            button.setTooltip(Tooltip.create(Component.literal(first == 0 ? "Desactivado en la configuración"
                : "Disponible desde el día " + first)));
        });
    }

    @Override protected void init() {
        events.clear();
        if (settings == null) return;
        int rows = rows();
        int pages = Math.ceilDiv(EVENTS.length, rows);
        page = Math.min(page, pages - 1);
        int left = width / 2 - 150;
        for (var profile : Balance.values()) {
            var label = Component.translatable("hc5core.profile." + profile.id());
            if (profile == Balance.CUSTOM) label.append(" · " + EventLab.hearts(profile) + " ♥");
            if (profile == settings.profile()) label = Component.literal("▶ ").append(label).withColor(0xADFF83);
            int i = profile.ordinal();
            button(label, left + (i % 2) * 152, 24 + (i / 2) * 20, 148, b ->
                submit(false, player -> {
                    EventLab.chooseProfile(player, profile);
                    refreshProfile(player);
                }));
        }
        button(Component.literal("Kit · " + kit.label + "  ›"), left, 65, 300, b -> {
            var options = EventLabKit.values();
            kit = options[(kit.ordinal() + 1) % options.length];
            rebuildWidgets();
        });
        button(Component.literal("−10"), left + 25, 86, 28, b -> adjustDay(-10));
        button(Component.literal("−1"), left + 55, 86, 22, b -> adjustDay(-1));
        dayInput = new EditBox(font, left + 80, 87, 46, 16, Component.literal("Día del mundo"));
        dayInput.setMaxLength(5);
        dayInput.setFilter(s -> s.isEmpty() || s.matches("[1-9][0-9]{0,4}") && Integer.parseInt(s) <= EventLabDay.MAX);
        dayInput.setValue(Integer.toString(chosenDay));
        dayInput.setResponder(s -> updateEvents());
        dayInput.setTooltip(Tooltip.create(Component.literal("Escribí el día de prueba. Al terminar se recupera el progreso anterior."
            + (settings.damage() ? "" : " * Daño progresivo desactivado."))));
        addRenderableWidget(dayInput);
        button(Component.literal("+1"), left + 129, 86, 22, b -> adjustDay(1));
        button(Component.literal("+10"), left + 153, 86, 28, b -> adjustDay(10));
        for (int i = 0; i < rows && page*rows+i < EVENTS.length; i++) {
            var event = EVENTS[page*rows+i];
            var choices = EventLabSite.choices(event);
            int index = BIOMES.getOrDefault(event, 0);
            var terrain = choices.isEmpty() ? null : choices.get(index);
            int y = 109 + i*20;
            events.put(event, button(Component.empty(), left, y, terrain == null ? 300 : 190,
                b -> launch(new EventLab(event, terrain, day()))));
            if (terrain != null) button(Component.literal(terrain.label() + "  ›"), left+193, y, 107, b -> {
                BIOMES.put(event, (index + 1) % choices.size());
                rebuildWidgets();
            });
        }
        updateEvents();
        if (pages > 1) {
            button(Component.literal("‹"), left, height-53, 40, b -> { page = (page+pages-1)%pages; rebuildWidgets(); });
            button(Component.literal("›"), left+260, height-53, 40, b -> { page = (page+1)%pages; rebuildWidgets(); });
        }
        button(Component.literal("Detener"), left+44, height-53, 104, b -> submit(EventLab::stop));
        button(Component.literal("Reponer kit"), left+152, height-53, 104, b -> {
            var chosen = kit;
            submit(p -> p.sendSystemMessage(Component.literal(chosen.equip(p) ? "Kit y vida repuestos." : "Falta espacio para el kit.")));
        });
        button(Component.literal("Volver"), left, height-31, 300, b -> onClose());
    }

    private int rows() { return Math.max(1, (height - 166) / 20); }

    @Override public void render(GuiGraphics g, int x, int y, float delta) {
        super.render(g, x, y, delta);
        int pages = Math.ceilDiv(EVENTS.length, rows());
        var heading = pages > 1 ? title.copy().append("   " + (page+1) + "/" + pages) : title;
        g.drawCenteredString(font, heading, width/2, 10, 0xffffcf83);
        if (settings == null) return;
        int left = width/2 - 150;
        g.drawString(font, "Día", left + 2, 91, 0xffffffff);
        String points = day() == 0 ? "Elegí un día" : "Dificultad " + settings.points(day()) + "/" + settings.cap();
        if (!settings.damage()) points += " *";
        g.drawCenteredString(font, points, left + 241, 91, 0xffffcf83);
    }
}
