package ar.hardcorecreepers.core;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.ModConfigSpec;

final class VariantProfiles {
    private static final ResourceLocation STORAGE = ResourceLocation.fromNamespaceAndPath("hc4", "variant_profiles");

    final ModConfigSpec spec;
    private final Map<String, Settings> profiles = new LinkedHashMap<>();

    VariantProfiles() {
        var builder = new ModConfigSpec.Builder();
        // HP, speed, follow range, scale, knockback resistance, damage, base power, fuse ticks.
        profiles.put("normal", new Settings(builder, "normal", 20, 0.25, 16, 1, 0, 1.5, 3, 30));
        profiles.put("acechador", new Settings(builder, "acechador", 30, 0.5, 96, 0.65, 0.6, 1.8, 4, 40));
        profiles.put("emboscador", new Settings(builder, "emboscador", 40, 0.375, 40, 0.85, 0, 2.3, 4, 20));
        profiles.put("demoledor", new Settings(builder, "demoledor", 120, 0.3, 128, 1.8, 0.95, 4.5, 12, 60));
        profiles.put("cazador", new Settings(builder, "cazador", 80, 0.4375, 80, 1.2, 0, 2.4, 5, 15));
        profiles.put("kamikaze", new Settings(builder, "kamikaze", 60, 0.5, 64, 1.1, 0.5, 1.7, 6, 10));
        profiles.put("fantasma", new Settings(builder, "fantasma", 24, 0.4, 48, 0.55, 0, 5, 3, 5));
        profiles.put("corruptor", new Settings(builder, "corruptor", 70, 0.325, 32, 1.3, 0.25, 2.3, 5, 40));
        profiles.put("tempestad", new Settings(builder, "tempestad", 100, 0.3375, 48, 1.5, 0.5, 1.5, 5, 60));
        profiles.put("flashbang", new Settings(builder, "flashbang", 1, 0.75, 128, 1, 0, 0.25, 1, 5));
        spec = builder.build();
    }

    int publish(MinecraftServer server) {
        var storage = server.getCommandStorage();
        CompoundTag previous = storage.get(STORAGE);
        CompoundTag values = new CompoundTag();
        profiles.forEach((id, settings) -> {
            var profile = settings.toTag();
            profile.putString("variant", id);
            values.put(id, profile);
        });
        int revision = previous.getInt("revision");
        if (revision > 0 && values.equals(previous.getCompound("values"))) return revision;

        var root = new CompoundTag();
        root.put("values", values);
        root.putInt("revision", Math.max(0, revision) + 1);
        storage.set(STORAGE, root);
        return root.getInt("revision");
    }

    private static final class Settings {
        private final ModConfigSpec.DoubleValue maxHealth;
        private final ModConfigSpec.DoubleValue movementSpeed;
        private final ModConfigSpec.DoubleValue followRange;
        private final ModConfigSpec.DoubleValue scale;
        private final ModConfigSpec.DoubleValue knockbackResistance;
        private final ModConfigSpec.DoubleValue damageMultiplier;
        private final ModConfigSpec.IntValue baseExplosionPower;
        private final ModConfigSpec.IntValue fuseTicks;

        Settings(ModConfigSpec.Builder builder, String id, double health, double speed, double range,
                 double size, double knockback, double damage, int power, int fuse) {
            builder.push(id);
            maxHealth = builder.comment("Base maximum health in HP. One heart equals 2 HP.")
                .defineInRange("maxHealth", health, 1, 1024);
            movementSpeed = builder.comment("Base movement speed before modifiers.")
                .defineInRange("movementSpeed", speed, 0, 2);
            followRange = builder.comment("Base target follow range in blocks.")
                .defineInRange("followRange", range, 1, 256);
            scale = builder.comment("Entity size relative to a vanilla creeper.")
                .defineInRange("scale", size, 0.0625, 4);
            knockbackResistance = builder.comment("Knockback resistance, from 0 (none) to 1 (full).")
                .defineInRange("knockbackResistance", knockback, 0, 1);
            damageMultiplier = builder.comment("Base explosion damage multiplier, rounded to two decimals.")
                .defineInRange("damageMultiplier", damage, 0, 20);
            baseExplosionPower = builder.comment("Base blast power. The charged Tempestad doubles this value.")
                .defineInRange("baseExplosionPower", power, 1, 32);
            fuseTicks = builder.comment("Fuse length in game ticks. 20 ticks equal one second at normal speed.")
                .defineInRange("fuseTicks", fuse, 1, 1200);
            builder.pop();
        }

        CompoundTag toTag() {
            var tag = new CompoundTag();
            tag.putDouble("maxHealth", maxHealth.get());
            tag.putDouble("movementSpeed", movementSpeed.get());
            tag.putDouble("followRange", followRange.get());
            tag.putDouble("scale", scale.get());
            tag.putDouble("knockbackResistance", knockbackResistance.get());
            tag.putInt("damagePercent", (int) Math.round(damageMultiplier.get() * 100));
            tag.putInt("baseExplosionPower", baseExplosionPower.get());
            tag.putInt("fuseTicks", fuseTicks.get());
            return tag;
        }
    }
}
