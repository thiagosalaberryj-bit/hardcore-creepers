package ar.hardcorecreepers.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Relative to the current datapack distribution, including the storm bonus. */
final class SpawnWeights {
    private final ModConfigSpec.DoubleValue base, clear, rain, thunder, affinity;
    private final Set<String> preferred;
    private final ModConfigSpec.ConfigValue<List<? extends String>> biomes, dimensions;
    private Map<ResourceLocation, Double> biomeWeights = Map.of(), dimensionWeights = Map.of();

    SpawnWeights(ModConfigSpec.Builder builder, String id) {
        preferred = switch (id) {
            case "normal" -> Set.of("plains", "sunflower_plains", "meadow");
            case "acechador" -> Set.of("taiga", "snowy_taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga");
            case "emboscador" -> Set.of("forest", "birch_forest", "flower_forest", "old_growth_birch_forest", "dark_forest");
            case "demoledor" -> Set.of("badlands", "eroded_badlands", "wooded_badlands", "dripstone_caves");
            case "cazador" -> Set.of("jungle", "sparse_jungle", "bamboo_jungle");
            case "kamikaze" -> Set.of("desert", "savanna", "savanna_plateau", "windswept_savanna");
            case "fantasma" -> Set.of("deep_dark", "lush_caves", "grove");
            case "corruptor" -> Set.of("swamp", "mangrove_swamp");
            case "tempestad" -> Set.of("jagged_peaks", "frozen_peaks", "stony_peaks", "windswept_hills");
            case "singularidad" -> Set.of("dripstone_caves", "stony_peaks", "windswept_gravelly_hills");
            case "flashbang" -> Set.of("snowy_plains", "ice_spikes", "snowy_slopes");
            default -> Set.of();
        };
        builder.push("spawning");
        base = builder.defineInRange("spawnWeight", id.equals("singularidad") ? .5 : 1.0, 0, 100);
        double bonus = switch (id) {
            case "normal" -> 1.25;
            case "singularidad" -> 3.0;
            case "tempestad", "demoledor", "kamikaze", "flashbang" -> 1.5;
            default -> 1.75;
        };
        affinity = builder.translation("hc5core.configuration." + id + "Affinity")
            .comment("Relative weight in preferred Overworld biomes: " + String.join(", ", preferred.stream().sorted().toList()))
            .defineInRange("preferredBiomeWeight", bonus, 0, 100);
        clear = builder.defineInRange("clearWeight", 1.0, 0, 100);
        rain = builder.defineInRange("rainWeight", 1.0, 0, 100);
        thunder = builder.defineInRange("thunderWeight", 1.0, 0, 100);
        biomes = builder.comment("Biome multipliers, e.g. minecraft:forest=2")
            .defineListAllowEmpty("biomeWeights", List.of(), () -> "minecraft:forest=1", SpawnWeights::valid);
        dimensions = builder.comment("Only the Overworld is enabled by default. Use minecraft:the_nether=1 to opt in.")
            .defineListAllowEmpty("dimensionWeights", List.of(), () -> "minecraft:overworld=1", SpawnWeights::valid);
        builder.pop();
    }

    private static boolean valid(Object value) {
        if (!(value instanceof String rule)) return false;
        int sep = rule.indexOf('=');
        if (sep <= 0 || ResourceLocation.tryParse(rule.substring(0, sep)) == null) return false;
        try {
            double weight = Double.parseDouble(rule.substring(sep + 1));
            return weight >= 0 && weight <= 100;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static Map<ResourceLocation, Double> parse(List<? extends String> rules) {
        Map<ResourceLocation, Double> result = new HashMap<>();
        for (String rule : rules) {
            int sep = rule.indexOf('=');
            result.put(ResourceLocation.parse(rule.substring(0, sep)), Double.parseDouble(rule.substring(sep + 1)));
        }
        return result;
    }

    void reload() {
        biomeWeights = parse(biomes.get());
        dimensionWeights = parse(dimensions.get());
    }

    // An explicit biome rule replaces the built-in affinity, even for a native biome.
    List<String> preferredBiomes() {
        var weights = new HashMap<ResourceLocation, Double>();
        for (String id : preferred) weights.put(ResourceLocation.withDefaultNamespace(id), affinity.get());
        weights.putAll(biomeWeights);
        return weights.entrySet().stream().filter(e -> e.getValue() > 1)
            .map(e -> e.getKey().toString()).sorted().limit(128).toList();
    }

    // Resolve the creeper's biome only once for all entries in a roll.
    record Context(ResourceLocation dimension, ResourceLocation biome, boolean raining, boolean thundering) {
        static Context at(CommandSourceStack source) {
            var level = source.getLevel();
            var biome = level.getBiome(BlockPos.containing(source.getPosition())).unwrapKey();
            return new Context(level.dimension().location(), biome.map(key -> key.location()).orElse(null),
                level.isRaining(), level.isThundering());
        }
    }

    boolean enabled() {
        return base.get() > 0 && (clear.get() > 0 || rain.get() > 0 || thunder.get() > 0);
    }

    String weather(boolean storm) {
        double a = clear.get(), b = rain.get(), c = thunder.get() * (storm ? 2 : 1);
        if (a == b && b == c) return "any";
        double best = Math.max(a, Math.max(b, c));
        if (a == best && b == best) return "calm";
        if (b == best && c == best) return "wet";
        if (a == best && c == best) return "dryStorm";
        return a == best ? "clear" : b == best ? "rain" : "thunder";
    }

    double at(Context context) {
        boolean overworld = Level.OVERWORLD.location().equals(context.dimension);
        double dimension = dimensionWeights.getOrDefault(context.dimension, overworld ? 1.0 : 0.0);
        if (dimension == 0) return 0;
        double weather = context.thundering ? thunder.get() : context.raining ? rain.get() : clear.get();
        var biome = context.biome;
        boolean nativeBiome = overworld && biome != null && biome.getNamespace().equals("minecraft")
            && preferred.contains(biome.getPath());
        double local = biomeWeights.getOrDefault(biome, nativeBiome ? affinity.get() : 1.0);
        return base.get() * weather * dimension * local;
    }
}
