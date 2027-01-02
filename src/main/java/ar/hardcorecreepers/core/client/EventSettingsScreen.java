package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen;

final class EventSettingsScreen extends ConfigurationSectionScreen {
    private static final String SECTION = "eventPresentation";

    private EventSettingsScreen(Context context) {
        super(context, Component.translatable("hc5core.configuration." + SECTION));
    }

    static void open(Minecraft client) {
        var spec = BlastPreferences.SPEC;
        if (!spec.isLoaded()) return;
        var config = ModConfigs.getConfigSet(ModConfig.Type.CLIENT).stream()
            .filter(entry -> entry.getSpec() == spec).findFirst().orElse(null);
        if (config == null) return;
        var root = Context.top(config.getModId(), client.screen, config, (ctx, key, value) -> value);
        UnmodifiableConfig values = spec.getValues().get(SECTION);
        UnmodifiableConfig schema = spec.getSpec().get(SECTION);
        client.setScreen(new EventSettingsScreen(Context.section(root, client.screen, values.entrySet(), schema.valueMap(), SECTION)));
    }
}
