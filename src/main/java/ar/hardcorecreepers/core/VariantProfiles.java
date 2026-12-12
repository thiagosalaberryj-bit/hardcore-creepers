package ar.hardcorecreepers.core;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.neoforge.common.ModConfigSpec;

final class VariantProfiles {
    private static final ResourceLocation STORAGE = ResourceLocation.fromNamespaceAndPath("hc4", "variant_profiles");

    final ModConfigSpec spec;
    Balance balance = Balance.CUSTOM;
    final ModConfigSpec.BooleanValue enhancedAI;
    final ModConfigSpec.IntValue initialDifficulty;
    final ModConfigSpec.IntValue difficultyCap;
    final ModConfigSpec.IntValue appearanceCap;
    final ModConfigSpec.DoubleValue progressionRate;
    private final Map<String, Settings> profiles = new LinkedHashMap<>();

    VariantProfiles() {
        var builder = new ModConfigSpec.Builder();
        builder.push("ai");
        enhancedAI = builder.comment("Enable variant tactics. Off restores 1.3.0 pursuit for every variant.")
            .define("enhancedAI", true);
        builder.pop();
        builder.push("progression");
        initialDifficulty = builder.comment("Starting progress for new worlds only.")
            .defineInRange("initialDifficulty", 0, 0, 500);
        difficultyCap = builder.comment("Automatic difficulty limit for statistics.")
            .defineInRange("difficultyCap", 250, 0, 250);
        appearanceCap = builder.comment("Automatic progress limit for variant selection.")
            .defineInRange("appearanceCap", 500, 0, 500);
        progressionRate = builder.comment("Multiplier for future progression. 0 pauses it, 1 is normal.")
            .defineInRange("progressionRate", 1.0, 0, 100);
        builder.pop();
        // HP, speed, follow range, scale, knockback resistance, damage, base power, fuse ticks.
        profiles.put("normal", new Settings(builder, "normal", 20, 0.25, 16, 1, 0, 1.5, 3, 30));
        profiles.put("acechador", new Settings(builder, "acechador", 30, 0.5, 96, 0.65, 0.6, 1.8, 4, 40));
        profiles.put("emboscador", new Settings(builder, "emboscador", 40, 0.375, 40, 0.85, 0, 2.3, 4, 20));
        profiles.put("demoledor", new Settings(builder, "demoledor", 120, 0.3, 128, 1.8, 0.95, 4.5, 12, 60));
        profiles.put("cazador", new Settings(builder, "cazador", 80, 0.4375, 80, 1.2, 0, 2.4, 5, 15));
        profiles.put("kamikaze", new Settings(builder, "kamikaze", 60, 0.5, 64, 1.1, 0.5, 1.7, 6, 10));
        profiles.put("fantasma", new Settings(builder, "fantasma", 24, 0.4, 48, 0.55, 0, 5, 3, 5));
        profiles.put("corruptor", new Settings(builder, "corruptor", 70, 0.325, 32, 1.3, 0.25, 2.3, 5, 40));
        profiles.put("tempestad", new Settings(builder, "tempestad", 100, 0.3375, 48, 1.5, 0.5, 1.5, 5, 80));
        profiles.put("flashbang", new Settings(builder, "flashbang", 1, 0.75, 128, 1, 0, 0.25, 1, 5));
        spec = builder.build();
    }

    CombatSettings combat(CreeperBlast.Variant variant) {
        return profiles.get(variant.getSerializedName()).combat;
    }

    double scale(CreeperBlast.Variant variant) {
        return profiles.get(variant.getSerializedName()).scale.get();
    }

    int gunpowderBonus(CreeperBlast.Variant variant) {
        return profiles.get(variant.getSerializedName()).gunpowderBonus.get();
    }

    int publish(MinecraftServer server) {
        var storage = server.getCommandStorage();
        CompoundTag previous = storage.get(STORAGE);
        CompoundTag values = new CompoundTag();
        CompoundTag abilities = new CompoundTag();
        profiles.forEach((id, settings) -> {
            settings.spawning.reload();
            var effects = settings.combat.toTag();
            var profile = settings.toTag();
            balance.tune(id, profile, effects);
            abilities.put(id, effects);
            profile.putString("variant", id);
            values.put(id, profile);
        });
        int revision = previous.getInt("revision");
        if (revision < 1 || !values.equals(previous.getCompound("values"))) revision = Math.max(0, revision) + 1;
        else if (abilities.equals(previous.getCompound("abilities"))) return revision;

        var root = new CompoundTag();
        root.put("values", values);
        root.put("abilities", abilities);
        root.putInt("revision", revision);
        storage.set(STORAGE, root);
        return root.getInt("revision");
    }

    // Bounds #b0..#b7 already include progression and storm modifiers. The original
    // second roll gives Flashbang one fifth of all special outcomes.
    int choose(CommandSourceStack source) {
        Scoreboard board = source.getServer().getScoreboard();
        var context = SpawnWeights.Context.at(source);
        var normalSettings = profiles.get("normal");
        double normalWeight = normalSettings.enabled.get() ? normalSettings.spawning.at(context) : 0;
        Core.write(board, "#normal_enabled", normalWeight > 0 ? 1 : 0);
        int normal = Core.read(board, "#b0", 10000);
        int previous = 0;
        double total = 0;
        double[] cumulative = new double[profiles.size()];
        int i = 0;
        for (Settings settings : profiles.values()) {
            int bound = i < 8 ? Core.read(board, "#b" + i, 10000) : 10000;
            int weight = switch (i) {
                case 0 -> normal * 5;
                case 9 -> 10000 - normal;
                default -> (bound - previous) * 4;
            };
            if (settings.enabled.get() && weight > 0) {
                double adjustment = i == 0 ? 1 : balance.specials;
                if (i == 3 || i == 8) adjustment *= balance.specials;
                total += weight * adjustment * (i == 0 ? normalWeight : settings.spawning.at(context));
            }
            cumulative[i++] = total;
            previous = bound;
        }
        // Natural rolls fall back to Normal if no available special has weight.
        if (total == 0) return normalWeight > 0 ? 0 : -1;
        double roll = source.getLevel().random.nextDouble() * total;
        for (int id = 0; id < cumulative.length; id++) {
            if (roll < cumulative[id]) return id;
        }
        return -1;
    }

    private static final class Settings {
        private final SpawnWeights spawning;
        private final CombatSettings combat;
        private final ModConfigSpec.BooleanValue enabled;
        private final ModConfigSpec.DoubleValue maxHealth;
        private final ModConfigSpec.DoubleValue movementSpeed;
        private final ModConfigSpec.DoubleValue followRange;
        private final ModConfigSpec.DoubleValue scale;
        private final ModConfigSpec.DoubleValue knockbackResistance;
        private final ModConfigSpec.DoubleValue damageMultiplier;
        private final ModConfigSpec.IntValue baseExplosionPower;
        private final ModConfigSpec.IntValue fuseTicks;
        private final ModConfigSpec.IntValue gunpowderBonus;

        Settings(ModConfigSpec.Builder builder, String id, double health, double speed, double range,
                 double size, double knockback, double damage, int power, int fuse) {
            builder.push(id);
            enabled = builder.comment("Include this variant in natural rolls. Explicit lab summons still work.")
                .define("enabled", true);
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
            int extra = switch (id) {
                case "acechador", "emboscador" -> 1;
                case "fantasma", "corruptor" -> 2;
                case "cazador", "demoledor", "kamikaze" -> 3;
                case "tempestad" -> 4;
                default -> 0;
            };
            gunpowderBonus = builder.comment("Extra gunpowder on player kills, on top of the normal loot roll.")
                .defineInRange("gunpowderBonus", extra, 0, 64);
            spawning = new SpawnWeights(builder, id);
            combat = new CombatSettings(builder, id);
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
