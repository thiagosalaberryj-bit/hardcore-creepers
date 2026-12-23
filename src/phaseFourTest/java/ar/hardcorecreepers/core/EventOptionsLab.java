package ar.hardcorecreepers.core;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen;

/** Open the actual NeoForge client section in a disposable world, with Done returning to play. */
final class EventOptionsLab extends ConfigurationSectionScreen {
    private static final String KEY = "eventPresentation";

    private EventOptionsLab(Context section) {
        super(section, Component.translatable("hc5core.configuration." + KEY));
    }

    static void open(Minecraft mc) {
        var client = ModConfigs.getConfigSet(ModConfig.Type.CLIENT).stream()
            .filter(c -> c.getSpec() == BlastPreferences.SPEC).findFirst().orElseThrow();
        var top = Context.top(client.getModId(), mc.screen, client, (context, key, element) -> element);
        UnmodifiableConfig values = BlastPreferences.SPEC.getValues().get(KEY);
        UnmodifiableConfig specs = BlastPreferences.SPEC.getSpec().get(KEY);
        var section = Context.section(top, mc.screen, values.entrySet(), specs.valueMap(), KEY);
        mc.setScreen(new EventOptionsLab(section));
        System.out.println("EVENTLAB opened " + mc.screen.getTitle().getString() + " sections=" + values.size());
    }
}
