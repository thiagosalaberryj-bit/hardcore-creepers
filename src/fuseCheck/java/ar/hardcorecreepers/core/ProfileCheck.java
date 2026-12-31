package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.config.InMemoryConfig;

/** Exercise the same distribution and NBT preview used by the book and server. */
final class ProfileCheck {
    private static final Variant[] VARIANTS = Variant.values();

    static void run() throws java.io.IOException {
        var profiles = new VariantProfiles();
        var config = CommentedConfig.inMemory();
        InMemoryConfig.load(profiles.spec, config);
        variants(profiles);
        chances(profiles);
        WikiReference.write(profiles);
        biomeOverrides();
        gas();
        migration();
        tracking();

        config.set("cazador.spawning.spawnWeight", 0.0);
        config.set("kamikaze.enabled", false);
        config.set("achievements.autoClaim", true);
        config.set("achievements.targets.goal9", 75);
        config.set("normal.damageMultiplier", 2.45);
        var copy = new VariantProfiles();
        InMemoryConfig.load(copy.spec, new TomlParser().parse(new TomlWriter().writeToString(config)));
        var roster = BestiaryRoster.from(copy);
        check(roster.size() == 9 && !roster.visible(32) && !roster.visible(33), "hidden trophies after reload");
        check(copy.goals.automatic.get() && copy.goals.target(9) == 75, "reward settings after reload");
        check(copy.preview(Variant.NORMAL).getCompound("custom").getInt("damagePercent") == 245, "custom damage");
        double[] weights = copy.chances(100, context("overworld", "desert", 2), false);
        check(weights[4] == 0 && weights[5] == 0, "disabled variants in native biome");
        System.out.println("Profiles: 11 variants, four presets, local spawning, gas and TOML reload OK");
    }

    private static void variants(VariantProfiles profiles) {
        int[] fuse = {30, 40, 20, 60, 15, 10, 5, 40, 80, 5, 100};
        int[] power = {3, 4, 4, 12, 5, 6, 3, 5, 5, 1, 8};
        int[] damage = {150, 180, 230, 450, 240, 170, 500, 230, 150, 25, 280};
        int[] vanilla = {101, 86, 87, 88, 82, 68, 140, 74, 39, 18, 67};
        int[] advanced = {129, 135, 156, 86, 156, 119, 300, 150, 90, 21, 140};
        for (var variant : VARIANTS) {
            int i = variant.ordinal();
            String id = variant.getSerializedName();
            check(Variant.of(Set.of("hc4_managed", "hc4_" + id)) == variant, id + " tag");
            check(BestiaryRoster.variant(i == 10 ? 41 : 28 + i) == variant, id + " trophy");
            var preview = profiles.preview(variant);
            for (var preset : Balance.values()) {
                var stats = preview.getCompound(preset.id());
                int expected = switch (preset) {
                    case VANILLA -> vanilla[i];
                    case ADVANCED -> advanced[i];
                    case HARDCORE, CUSTOM -> damage[i];
                };
                check(stats.getInt("damagePercent") == expected, id + " " + preset + " multiplier");
                check(stats.getInt("fuseTicks") == fuse[i], id + " " + preset + " fuse");
            }
            check(preview.getCompound("custom").getInt("baseExplosionPower") == power[i], id + " power");
            var base = new Growth.Stats(20, damage[i], .25, fuse[i]);
            var growth = profiles.growth(Balance.HARDCORE);
            check(growth.apply(base, id, 1, false).damagePercent() == damage[i], id + " fixed damage");
            var max = growth.apply(base, id, 1, true);
            check(max.damagePercent() == Math.round(damage[i] * 1.25), id + " scaled damage");
            check(max.health() == (variant == Variant.FLASHBANG ? 20 : 28), id + " health cap");
        }
        check(GoalRewards.hasItems(38) && !GoalRewards.hasItems(1) && !GoalRewards.hasItems(51), "reward IDs");
    }

    private static SpawnWeights.Context context(String dimension, String biome, int weather) {
        return new SpawnWeights.Context(ResourceLocation.withDefaultNamespace(dimension),
            ResourceLocation.withDefaultNamespace(biome), weather > 0, weather == 2);
    }

    private static void chances(VariantProfiles profiles) {
        for (var preset : Balance.values()) {
            profiles.balance = preset;
            for (String biome : new String[]{"plains", "swamp", "desert", "stony_peaks"}) {
                for (int weather = 0; weather < 3; weather++) {
                    var local = context("overworld", biome, weather);
                    for (int day = 1; day <= 150; day++) {
                        double[] weights = profiles.chances(day, local, false);
                        check(Math.abs(Arrays.stream(weights).sum() - 1) < 1e-10, "normalization day " + day);
                        check(weights[0] >= .09, "minimum Normal");
                        for (var variant : VARIANTS) {
                            boolean unlocked = day >= WorldDays.unlock(variant.getSerializedName());
                            double weight = weights[variant.ordinal()];
                            check(weight >= 0 && (weight > 0) == unlocked, variant + " day " + day);
                        }
                    }
                }
            }
        }
        profiles.balance = Balance.ADVANCED;
        var plains = context("overworld", "plains", 0);
        check(Math.abs(profiles.chances(30, plains, false)[0] - .28) < 1e-10, "day 30 plains");
        check(profiles.chances(30, context("overworld", "plains", 2), false)[8]
            > profiles.chances(30, plains, false)[8], "storm favors Tempest");
        check(Arrays.stream(profiles.chances(150, context("the_nether", "nether_wastes", 0), true))
            .allMatch(w -> w == 0), "no implicit Nether conversion");
    }

    private static void biomeOverrides() {
        var builder = new net.neoforged.neoforge.common.ModConfigSpec.Builder();
        var spawning = new SpawnWeights(builder, "emboscador");
        var config = CommentedConfig.inMemory();
        config.set("spawning.biomeWeights", java.util.List.of("minecraft:forest=0", "example:grove=2.5"));
        InMemoryConfig.load(builder.build(), new TomlParser().parse(new TomlWriter().writeToString(config)));
        spawning.reload();
        var nativeForest = context("overworld", "forest", 0);
        var foreignForest = new SpawnWeights.Context(nativeForest.dimension(),
            ResourceLocation.parse("example:forest"), false, false);
        var grove = new SpawnWeights.Context(nativeForest.dimension(),
            ResourceLocation.parse("example:grove"), false, false);
        var book = spawning.preferredBiomes();
        check(spawning.at(nativeForest) == 0 && !book.contains("minecraft:forest"), "explicit zero overrides affinity");
        check(spawning.at(foreignForest) == 1 && !book.contains("example:forest"), "namespace isolation");
        check(spawning.at(grove) == 2.5 && book.contains("example:grove"), "external affinity in book and roll");
    }

    private static void migration() {
        var fresh = new Progression.LegacyProgress(-1, false, -1, 0, 0);
        check(fresh.calendarTicks(0, true, 25) == 216000, "new world starts on day ten");
        var prototype = new Progression.LegacyProgress(-1, false, 0, 0, 45);
        check(prototype.calendarTicks(0, true, 0) == 2400000, "prototype difficulty");
        check(prototype.calendarTicks(0, false, 0) == 1333334, "manual legacy baseline");
        var capped = new Progression.LegacyProgress(-1, false, 1, 700, 250);
        check(capped.calendarTicks(0, true, 0) == 13334034, "time above stat cap");
        var shifted = new Progression.LegacyProgress(100, false, -1, 0, 0);
        check(shifted.calendarTicks(0, true, 0) == 1333434, "pre-zero clock");
        var saved = new Progression.LegacyProgress(1333434, true, -1, 0, 0);
        check(saved.calendarTicks(0, true, 0) == 1333434, "never add offset twice");
        check(saved.calendarTicks(2000000, true, 0) == 2000000, "preserve older world time");
        check(saved.calendarTicks(Long.MAX_VALUE, true, 0) == Integer.MAX_VALUE, "scoreboard saturation");
    }

    private static void tracking() {
        var trail = new HunterTrail();
        var player = new java.util.UUID(0, 1);
        trail.seen(player, Vec3.ZERO, 100);
        check(!trail.follow(new java.util.UUID(0, 2), Vec3.ZERO, 101, 60, true), "wrong player");
        check(!trail.follow(player, new Vec3(8.01, 0, 0), 101, 60, true), "teleport");
        check(trail.follow(player, new Vec3(8, 0, 0), 102, 60, false), "sneaking at boundary");
        check(trail.follow(player, new Vec3(9, 0, 0), 159, 60, true), "last tick of memory");
        check(trail.clue().equals(Vec3.ZERO), "unconfirmed trail cannot reveal target");
        check(!trail.follow(player, new Vec3(9, 0, 0), 160, 60, true), "expired memory");
        trail.clear();
        check(trail.clue() == null && !trail.follow(player, Vec3.ZERO, 161, 100, true), "abandoned");
    }

    private static void gas() {
        var range = new CloudSpread.Range(4, 8);
        var corner = new CloudSpread(BlockPos.ZERO, range,
            (x, y, z) -> y < 0 || x == 1 && z <= 0 || z == 1 && x <= 0);
        check(corner.depth(new Vec3(1, 0, 1), 1) == 0, "no diagonal seam");
        var bend = new CloudSpread(BlockPos.ZERO, range,
            (x, y, z) -> y < 0 || !(x == 0 && z >= 0 && z <= 4 || z == 4 && x >= 0));
        check(bend.depth(new Vec3(4, 0, 4), 1) > 0 && bend.depth(new Vec3(5, 0, 4), 1) == 0,
            "distance budget survives bend");
        check(bend.depth(new Vec3(4, 0, 4), .99f) == 0, "front before corner exit");
        check(bend.depth(new Vec3(0, 6, 0), 1) == 0, "different floor");
        for (int drop : new int[]{3, 4}) {
            var ledge = new CloudSpread(BlockPos.ZERO, range,
                (x, y, z) -> z != 0 || y < (x > 0 ? -drop : 0));
            check((ledge.depth(new Vec3(1, -drop, 0), 1) > 0) == (drop == 3), "drop " + drop);
        }
        CloudSpread.Terrain ceiling = (x, y, z) -> y < 0 || y == 3;
        for (int start : new int[]{0, 4}) {
            var field = new CloudSpread(new BlockPos(0, start, 0), range, ceiling);
            check(field.depth(new Vec3(1, start, 0), 1) > 0
                && field.depth(new Vec3(1, 4 - start, 0), 1) == 0, "solid ceiling from " + start);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
