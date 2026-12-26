package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server abilities. Only bounded numbers and fixed tokens enter the datapack macros. */
final class CombatSettings {
    static final int GAS_RADIUS = 32;
    private final ModConfigSpec.BooleanValue cancelable;
    final ModConfigSpec.BooleanValue variantAI;
    private final ModConfigSpec.BooleanValue terrainDamage;
    final ModConfigSpec.IntValue shieldBlock;
    private final ModConfigSpec.DoubleValue knockback, penetration;
    private final List<Effect> effects = new ArrayList<>();
    private ModConfigSpec.IntValue range, tunnelRange, cooldown, duration;
    ModConfigSpec.IntValue triggerDistance, slowLevel;
    ModConfigSpec.DoubleValue gravity, finalScale;
    ModConfigSpec.IntValue chargeIntervalSeconds, searchSeconds;

    CombatSettings(ModConfigSpec.Builder builder, String id) {
        builder.push("abilities");
        variantAI = builder.comment("Use this variant's tactics when enhancedAI is enabled.")
            .define("variantAI", true);
        terrainDamage = id.equals("flashbang") ? null : builder
            .comment("Allow this variant to break blocks within the existing mobGriefing and blast limits.")
            .define("terrainDamage", !id.equals("corruptor"));
        cancelable = builder.define("cancelableFuse", switch (id) {
            case "normal", "acechador", "demoledor", "kamikaze", "corruptor", "singularidad" -> false;
            default -> true;
        });
        shieldBlock = builder.comment("Percentage of a frontal blast blocked before armor, without Bulwark.")
            .defineInRange("shieldBlock", switch (id) {
                case "acechador" -> 65;
                case "emboscador", "fantasma" -> 50;
                case "demoledor" -> 5;
                case "kamikaze" -> 40;
                case "cazador" -> 35;
                case "corruptor" -> 30;
                case "tempestad" -> 10;
                case "singularidad" -> 15;
                default -> 100;
            }, 0, 100);
        knockback = builder.defineInRange("blastKnockback", 1.0, 0, 5);
        double floor = switch (id) {
            case "acechador" -> .25;
            case "emboscador" -> .40;
            case "demoledor", "tempestad" -> .80;
            case "cazador", "corruptor" -> .50;
            case "kamikaze" -> .65;
            case "fantasma" -> .90;
            default -> 0;
        };
        penetration = builder.defineInRange("coverPenetration", floor, 0, 1);
        switch (id) {
            case "singularidad" -> {
                triggerDistance = builder.defineInRange("triggerDistance", 8, 3, 8);
                range = builder.defineInRange("abilityRange", 16, 4, 40);
                gravity = builder.defineInRange("gravity", .17, .01, .4);
                finalScale = builder.defineInRange("finalScale", 2.1, .4, 4);
                slowLevel = builder.defineInRange("slowLevel", 3, 1, 5);
            }
            case "tempestad" -> chargeIntervalSeconds = builder
                .comment("Seconds between Tempestad pursuit charges with variant AI. First charge on contact.")
                .defineInRange("chargeIntervalSeconds", 4, 3, 5);
            case "emboscador" -> {
                proximity(builder, 4, 300);
                effect(builder, "slowness", 4, 4);
                effect(builder, "blindness", 3, 1);
                effect(builder, "poison", 12, 2);
            }
            case "cazador" -> {
                searchSeconds = builder.comment("Seconds spent searching the last visible position after losing sight.")
                    .defineInRange("searchSeconds", 5, 1, 30);
                proximity(builder, 4, 240);
                effect(builder, "weakness", 6, 2);
            }
            case "kamikaze" -> {
                proximity(builder, 4, 300);
                effect(builder, "slowness", 3, 3);
            }
            case "fantasma" -> {
                proximity(builder, 6, 400);
                effect(builder, "darkness", 12, 1);
                effect(builder, "blindness", 4, 1);
                effect(builder, "slowness", 5, 2);
            }
            case "corruptor" -> {
                range = builder.comment("Gas radius in blocks from the explosion in open terrain.")
                    .defineInRange("abilityRange", GAS_RADIUS, 1, 64);
                tunnelRange = builder.comment("Maximum path length in narrow passages. At least the open radius.")
                    .defineInRange("tunnelRange", 64, 1, 96);
                duration = builder.comment("Base gas lifetime in ticks before profile scaling (600 = 30 seconds).")
                    .defineInRange("cloudTicks", 600, 20, 2400);
                effect(builder, "weakness", 15, 3);
                effect(builder, "hunger", 15, 4);
                effect(builder, "nausea", 8, 1);
                effect(builder, "wither", 5, 2);
            }
            case "flashbang" -> {
                range = builder.defineInRange("abilityRange", 5, 0, 32);
                duration = builder.defineInRange("flashTicks", 100, 0, 1200);
            }
        }
        builder.pop();
    }

    private void proximity(ModConfigSpec.Builder builder, int radius, int ticks) {
        range = builder.defineInRange("abilityRange", radius, 1, 32);
        cooldown = builder.defineInRange("cooldownTicks", ticks, 5, 12000);
    }

    private record Effect(String name, ModConfigSpec.IntValue seconds, ModConfigSpec.IntValue level) {}

    private void effect(ModConfigSpec.Builder builder, String name, int seconds, int level) {
        builder.push(name);
        effects.add(new Effect(name, builder.defineInRange("effectSeconds", seconds, 1, 600),
            builder.defineInRange("effectLevel", level, 0, 10)));
        builder.pop();
    }

    CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        if (range != null) tag.putInt("range", range.get());
        if (tunnelRange != null) tag.putInt("tunnelRange", tunnelRange.get());
        if (triggerDistance != null) {
            tag.putInt("trigger", triggerDistance.get());
            tag.putInt("slow", slowLevel.get());
            tag.putDouble("finalScale", finalScale.get());
        }
        if (cooldown != null) tag.putInt("cooldown", cooldown.get());
        if (duration != null) tag.putInt("duration", duration.get());
        for (Effect effect : effects) {
            String key = effect.name();
            int level = effect.level().get();
            if (level > 0) tag.putBoolean(key, true);
            tag.putInt(key + "Seconds", effect.seconds().get());
            tag.putInt(key + "Amplifier", Math.max(0, level - 1));
        }
        return tag;
    }

    boolean cancelable() { return cancelable.get(); }
    boolean terrainDamage() { return terrainDamage != null && terrainDamage.get(); }
    double knockback() { return knockback.get(); }
    float penetration() { return penetration.get().floatValue(); }
    int range() { return range.get(); }
    boolean flashEnabled() { return duration() > 0 && range() > 0; }
    int duration() { return duration.get(); }
}
