package ar.hardcorecreepers.core;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.common.ModConfigSpec;

final class VariantProfiles {
    static final ResourceLocation STORAGE = ResourceLocation.fromNamespaceAndPath("hc4", "variant_profiles");

    final ModConfigSpec spec;
    Balance balance = Balance.CUSTOM;
    final ModConfigSpec.BooleanValue enhancedAI;
    final ModConfigSpec.IntValue initialDifficulty;
    final ModConfigSpec.IntValue difficultyCap;
    final ModConfigSpec.IntValue appearanceCap;
    final ModConfigSpec.DoubleValue progressionRate, minimumNormal, newVariantWeight;
    final ModConfigSpec.DoubleValue healthGain, damageGain, speedGain, fuseReduction;
    final ModConfigSpec.IntValue bonusDays, studyKills;
    final ModConfigSpec.BooleanValue notifications, debutDay;
    final GoalSettings goals;
    final EventSettings events;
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
        appearanceCap = builder.comment("Base difficulty used to cap special frequency. Unlock days are independent.")
            .defineInRange("appearanceCap", 500, 0, 500);
        progressionRate = builder.comment("Multiplier for future progression. 0 pauses it, 1 is normal.")
            .defineInRange("progressionRate", 1.0, 0, 100);
        healthGain = builder.comment("Custom profile only. Maximum extra health in percent. Flashbang keeps its base health.")
            .defineInRange("healthGain", 0.0, 0, 200);
        damageGain = builder.comment("Custom profile only. Maximum extra explosion damage in percent.")
            .defineInRange("damageGain", 0.0, 0, 200);
        speedGain = builder.comment("Custom profile only. Maximum additional ground speed in percent.")
            .defineInRange("speedGain", 0.0, 0, 100);
        fuseReduction = builder.comment("Custom profile only. Maximum percent removed from fuses longer than one second.")
            .defineInRange("fuseReduction", 0.0, 0, 50);
        minimumNormal = builder.comment("Minimum percent of Normal rolls where Normal is eligible.")
            .defineInRange("minimumNormal", 9.0, 0, 100);
        debutDay = builder.comment("Use first-day shares instead of the timed relative weight bonus.")
            .define("debutDay", true);
        newVariantWeight = builder.comment("Relative weight in legacy mode. 1 disables both modes.")
            .defineInRange("newVariantWeight", 2.0, 1, 100);
        bonusDays = builder.defineInRange("bonusDays", 2, 0, 1000);
        studyKills = builder.defineInRange("studyKills", 3, 2, 1000);
        notifications = builder.define("notifications", true);
        builder.pop();
        goals = new GoalSettings(builder);
        events = new EventSettings(builder);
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
        profiles.put("singularidad", new Settings(builder, "singularidad", 54, .29, 40, .4, .85, 2.8, 8, 100));
        spec = builder.build();
    }

    CombatSettings combat(CreeperBlast.Variant variant) {
        return profiles.get(variant.getSerializedName()).combat;
    }

    int shieldBlock(CreeperBlast.Variant variant) {
        var setting = combat(variant).shieldBlock;
        int value = setting.get();
        // Existing server TOMLs still contain the old defaults. As with gas range,
        // upgrade only those values in presets, leaving the custom profile intact.
        if (balance != Balance.CUSTOM && ((variant == CreeperBlast.Variant.ACECHADOR && value == 65)
                || (variant == CreeperBlast.Variant.DEMOLEDOR && value == 5))) {
            return setting.getDefault();
        }
        return value;
    }

    double scale(CreeperBlast.Variant variant) {
        return profiles.get(variant.getSerializedName()).scale.get();
    }

    int gunpowderBonus(CreeperBlast.Variant variant) {
        return profiles.get(variant.getSerializedName()).gunpowderBonus.get();
    }

    boolean enabled(String id) {
        var settings = profiles.get(id);
        return settings.spawning.enabled() && settings.enabled.get();
    }

    BestiaryRoster roster() { return BestiaryRoster.from(this); }

    int unlock(String id) {
        return profiles.get(id).unlockDay.get();
    }

    int defaultDamagePercent(String id) {
        return (int)Math.round(profiles.get(id).damageMultiplier.getDefault() * 100);
    }

    int defaultPower(String id) {
        return balance.power(id, profiles.get(id).baseExplosionPower.getDefault());
    }

    String weather(String id) {
        return profiles.get(id).spawning.weather(id.equals("tempestad"));
    }

    java.util.List<String> preferredBiomes(String id) {
        return profiles.get(id).spawning.preferredBiomes();
    }

    Growth growth(Balance preset) {
        return preset == Balance.CUSTOM
            ? new Growth(healthGain.get(), damageGain.get(), speedGain.get(), fuseReduction.get())
            : preset.growth;
    }

    private CompoundTag base(String id, Balance preset, CompoundTag effects) {
        var stats = profiles.get(id).toTag();
        preset.tune(id, stats, effects);
        return stats;
    }

    // Only send base attributes for defeated variants.
    CompoundTag preview(CreeperBlast.Variant variant) {
        String id = variant.getSerializedName();
        var result = new CompoundTag();
        for (Balance preset : Balance.values()) {
            var stats = base(id, preset, new CompoundTag());
            var limits = growth(preset);
            stats.putDouble("hpGain", limits.health());
            stats.putDouble("damageGain", limits.damage());
            stats.putDouble("blastBonus", BlastCurves.bonus(preset, variant, null));
            stats.putDouble("speedGain", limits.speed());
            stats.putDouble("fuseCut", limits.fuse());
            result.put(preset.id(), stats);
        }
        return result;
    }

    int publish(MinecraftServer server, int points, boolean scaleDamage) {
        var storage = server.getCommandStorage();
        CompoundTag previous = storage.get(STORAGE);
        CompoundTag values = new CompoundTag();
        CompoundTag abilities = new CompoundTag();
        profiles.forEach((id, settings) -> {
            settings.spawning.reload();
            var effects = settings.combat.toTag();
            var profile = base(id, balance, effects);
            double progress = Growth.fraction(points, unlock(id), balance.rate, balance.cap);
            var initial = new Growth.Stats(profile.getDouble("maxHealth"), profile.getInt("damagePercent"),
                profile.getDouble("movementSpeed"), profile.getInt("fuseTicks"));
            var scaled = growth(balance).apply(initial, id, progress, scaleDamage);
            profile.putDouble("maxHealth", scaled.health());
            profile.putDouble("movementSpeed", scaled.speed());
            profile.putInt("damagePercent", scaled.damagePercent());
            profile.putInt("fuseTicks", scaled.fuseTicks());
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

    boolean debutEnabled() {
        return debutDay.get() && bonusDays.get() > 0 && newVariantWeight.get() > 1;
    }

    // Both the book and natural selection use this exact, side-effect-free distribution.
    double[] chances(int day, SpawnWeights.Context context, boolean manual) {
        double[] weights = new double[profiles.size()];
        double[] targets = null;
        boolean debut = debutEnabled();
        int frequencyDay = manual ? day : Math.min(day, WorldDays.dayAt(appearanceCap.get()));
        // A custom day-one or day-two special uses the first non-zero share.
        // With default unlocks the pool remains empty until day three.
        double special = WorldDays.specialShare(Math.max(3, frequencyDay));
        // The published curve is the final default chance in clear plains on Advanced.
        // Normalize against that fixed reference, preserving all actual local/config modifiers.
        double referenceTotal = 0;
        int index = 0;
        for (var item : profiles.entrySet()) {
            String id = item.getKey();
            var settings = item.getValue();
            int i = index++;
            int age = day - settings.unlockDay.get();
            if (age < 0 || !settings.enabled.get() || !settings.spawning.enabled()) continue;
            double local = settings.spawning.at(context);
            if (i == 0) {
                weights[0] = (1 - special) * local;
                continue;
            }
            if (debut && age == 0 && local > 0) {
                if (targets == null) targets = new double[weights.length];
                targets[i] = WorldDays.debutShare(id);
            }
            double base = !debut && age < bonusDays.get() ? newVariantWeight.get() : 1;
            boolean heavy = id.equals("singularidad") || id.equals("demoledor") || id.equals("tempestad");
            double reference = Balance.ADVANCED.specials;
            referenceTotal += base * (id.equals("singularidad") ? .5 : 1) * reference * (heavy ? reference : 1);
            double adjustment = balance.specials * (heavy ? balance.specials : 1);
            if (id.equals("tempestad") && context.thundering()) adjustment *= 2;
            weights[i] = base * local * adjustment;
        }
        if (referenceTotal > 0) {
            for (int i = 1; i < weights.length; i++) weights[i] *= special * 1.25 / referenceTotal;
        }
        WorldDays.normalize(weights, minimumNormal.get() / 100);
        if (targets != null) WorldDays.debut(weights, targets, minimumNormal.get() / 100);
        return weights;
    }

    double[] localChances(CommandSourceStack source, int day, SpawnWeights.Context context, boolean manual) {
        var chances = chances(day, context, manual);
        if (!manual) {
            var active = GlobalCombat.event(source.getLevel());
            if (active == WorldEvent.HORIZON && !EventReinforcements.nearSurface(source.getLevel(),
                    net.minecraft.core.BlockPos.containing(source.getPosition()),events.forEvent(active).maxDepth.get())) {
                // A pre-existing unassigned creeper can be scanned after the wave starts.
                boolean normal = chances[0] > 0;
                java.util.Arrays.fill(chances,0);
                if (normal) chances[0] = 1;
                return chances;
            }
            GlobalCombat.distribution(active, chances);
            // Index order is the one used by hc4:roll.
            var local = WorldEvents.localAt(source.getLevel(), net.minecraft.core.BlockPos.containing(source.getPosition()));
            if (local == WorldEvent.SAND) {
                if (source.getEntity() instanceof net.minecraft.world.entity.monster.Creeper c) {
                    if (!Core.fits(c,scale(CreeperBlast.Variant.KAMIKAZE))) chances[5]=0;
                    if (!Core.fits(c,scale(CreeperBlast.Variant.DEMOLEDOR))) chances[3]=0;
                }
                WorldDays.sand(chances);
            }
            if (local == WorldEvent.MIST) WorldDays.pair(chances, 7, 4, minimumNormal.get() / 100);
            if (local == WorldEvent.DEPTHS) WorldDays.pair(chances, 9, 6, minimumNormal.get() / 100, .40);
            if (local == WorldEvent.VISITORS) WorldDays.visitors(chances, minimumNormal.get() / 100);
            if (local == WorldEvent.FOREST) WorldDays.pair(chances, 1, 2, minimumNormal.get() / 100);
        }
        return chances;
    }

    int choose(CommandSourceStack source) {
        var board = source.getServer().getScoreboard();
        double[] chances = localChances(source, Progression.day(board), SpawnWeights.Context.at(source), Core.read(board, "#override", -1) >= 0);
        Core.write(board, "#normal_enabled", chances[0] > 0 ? 1 : 0);
        double roll = source.getLevel().random.nextDouble();
        int last = -1;
        for (int i = 0; i < chances.length; i++) {
            if (chances[i] <= 0) continue;
            if (roll < chances[i]) return i;
            roll -= chances[i];
            last = i;
        }
        return last;
    }

    private static final class Settings {
        private final SpawnWeights spawning;
        private final ModConfigSpec.IntValue unlockDay;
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
            unlockDay = builder.comment("First progression day eligible for natural selection.")
                .defineInRange("unlockDay", WorldDays.unlock(id), 1, 10000);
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
