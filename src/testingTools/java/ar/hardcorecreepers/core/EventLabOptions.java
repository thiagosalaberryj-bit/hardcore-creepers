package ar.hardcorecreepers.core;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen;

final class EventLabOptions extends ConfigurationSectionScreen {
    private static final String SECTION = "eventPresentation";

    private EventLabOptions(Context context) {
        super(context, Component.translatable("hc5core.configuration." + SECTION));
    }

    static void open(Minecraft client) {
        var spec = BlastPreferences.SPEC;
        var config = ModConfigs.getConfigSet(ModConfig.Type.CLIENT).stream()
            .filter(entry -> entry.getSpec() == spec).findFirst().orElseThrow();
        var root = Context.top(config.getModId(), client.screen, config, (ctx, key, value) -> value);
        UnmodifiableConfig values = spec.getValues().get(SECTION);
        UnmodifiableConfig schema = spec.getSpec().get(SECTION);
        client.setScreen(new EventLabOptions(Context.section(root, client.screen, values.entrySet(), schema.valueMap(), SECTION)));
    }
}
