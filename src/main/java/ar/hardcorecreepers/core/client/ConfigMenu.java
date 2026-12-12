package ar.hardcorecreepers.core.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class ConfigMenu {
    private ConfigMenu() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        ModList.get().getModContainerById("hc5core").orElseThrow()
            .registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
