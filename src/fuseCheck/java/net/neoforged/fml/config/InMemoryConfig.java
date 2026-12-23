package net.neoforged.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Test-only adapter. The loader's sealed config has a package-private constructor. */
public final class InMemoryConfig {
    private InMemoryConfig() {}

    public static void load(ModConfigSpec spec, CommentedConfig values) {
        spec.correct(values);
        if (!spec.isCorrect(values)) throw new AssertionError("Config must be corrected before loading");
        spec.acceptConfig(new LoadedConfig(values, null, null));
    }
}
