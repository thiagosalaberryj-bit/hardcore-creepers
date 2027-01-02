package ar.hardcorecreepers.core.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class ConfigMenu {
    private static final KeyMapping EVENT_SETTINGS = new KeyMapping("key.hc5core.event_settings",
        KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, "key.categories.hc5core");

    private ConfigMenu() {}

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(EVENT_SETTINGS);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        while (EVENT_SETTINGS.consumeClick()) {
            var client = Minecraft.getInstance();
            if (client.screen == null && client.getOverlay() == null && client.level != null
                    && client.player != null && client.player.isAlive()) {
                EventSettingsScreen.open(client);
            }
        }
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        ModList.get().getModContainerById("hc5core").orElseThrow()
            .registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
