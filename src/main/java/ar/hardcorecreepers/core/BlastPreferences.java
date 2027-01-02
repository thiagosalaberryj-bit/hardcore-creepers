package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import java.util.EnumMap;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Local presentation only. No client classes are loaded by dedicated servers. */
public final class BlastPreferences {
    private static final EnumMap<Variant, BlastPreferences> PROFILES = new EnumMap<>(Variant.class);
    public static final ModConfigSpec SPEC;
    public static final EventPreferences EVENTS;
    private static final ModConfigSpec.BooleanValue DARK_FLASH;
    private static final ModConfigSpec.DoubleValue RINGING_VOLUME;
    public enum Outline { NEARBY, VISIBLE, ALWAYS }
    public static final ModConfigSpec.EnumValue<Outline> OUTLINE;
    public static final ModConfigSpec.BooleanValue THREAD_LIGHT;
    static {
        var builder = new ModConfigSpec.Builder();
        EVENTS = new EventPreferences(builder);
        THREAD_LIGHT = builder.comment("Show a soft glow on the floor below Soul Thread flames.")
            .define("threadLight", true);
        OUTLINE = builder.comment("Hunter and Kamikaze outlines: nearby threats, visible only, or always.")
            .defineEnum("threatOutline", Outline.NEARBY);
        builder.push(Variant.FLASHBANG.getSerializedName());
        DARK_FLASH = builder.comment("Use a dark screen and subdued particles for Flashbang. Duration is unchanged.")
            .define("darkFlash", false);
        RINGING_VOLUME = builder.comment("Flashbang ringing only. 0 mutes it, 1 keeps the original volume.")
            .defineInRange("ringingVolume", 1.0, 0, 1);
        builder.pop();
        for (Variant variant : Variant.values()) {
            builder.push(variant.getSerializedName());
            PROFILES.put(variant, new BlastPreferences(builder, variant));
            builder.pop();
        }
        SPEC = builder.build();
    }

    private final ModConfigSpec.DoubleValue amount, size, duration, volume;
    private final ModConfigSpec.ConfigValue<String> color;

    private final ModConfigSpec.DoubleValue cameraShake;

    private BlastPreferences(ModConfigSpec.Builder builder, Variant variant) {
        cameraShake = variant == Variant.DEMOLEDOR ? builder.defineInRange("cameraShake", 0.0, 0, 1) : null;
        amount = builder.defineInRange("particleAmount", 1.0, 0, 2);
        size = builder.defineInRange("particleSize", 1.0, .25, 3);
        duration = builder.defineInRange("particleDuration", 1.0, .25, 3);
        color = builder.comment("Default palette or a six-digit RGB hex color, e.g. A060FF.")
            .define("particleColor", "default", value -> value instanceof String s
                && (s.equals("default") || s.matches("[0-9A-Fa-f]{6}")));
        volume = builder.defineInRange("explosionVolume", 1.0, 0, 1);
    }

    public static BlastPreferences of(Variant variant) {
        return PROFILES.get(variant);
    }

    public static boolean darkFlash() { return DARK_FLASH.get(); }
    public static float ringingVolume() { return RINGING_VOLUME.get().floatValue(); }

    public float amount() { return amount.get().floatValue(); }
    public float size() { return size.get().floatValue(); }
    public float duration() { return duration.get().floatValue(); }
    public float shake() { return cameraShake == null ? 0 : cameraShake.get().floatValue(); }
    public float volume() { return volume.get().floatValue(); }
    public int color() {
        String rgb = color.get();
        return rgb.equals("default") ? -1 : Integer.parseInt(rgb, 16);
    }
}
