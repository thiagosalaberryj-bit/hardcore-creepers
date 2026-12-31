package ar.hardcorecreepers.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** Reference data for the wiki simulator. Default settings, damage scaling on, no active event. */
final class WikiReference {
    static void write(VariantProfiles profiles) throws IOException {
        var output = Path.of("build", "verification", "wiki.tsv");
        Files.createDirectories(output.getParent());
        var previous = profiles.balance;
        try (var writer = Files.newBufferedWriter(output)) {
            for (var preset : Balance.values()) {
                profiles.balance = preset;
                var growth = profiles.growth(preset);
                for (var variant : CreeperBlast.Variant.values()) {
                    String id = variant.getSerializedName();
                    var tag = profiles.preview(variant).getCompound(preset.id());
                    var base = new Growth.Stats(tag.getDouble("maxHealth"), tag.getInt("damagePercent"),
                        tag.getDouble("movementSpeed"), tag.getInt("fuseTicks"));
                    for (int day = profiles.unlock(id); day <= 150; day++) {
                        int points = Growth.points(day, preset.rate, preset.cap);
                        double progress = Growth.fraction(points, profiles.unlock(id), preset.rate, preset.cap);
                        var stats = growth.apply(base, id, progress, true);
                        writer.write("stats\t" + preset.id() + "\t" + day + "\t" + id + "\t" + points
                            + "\t" + stats.health() + "\t" + stats.speed() + "\t" + stats.fuseTicks()
                            + "\t" + stats.damagePercent() * tag.getDouble("blastBonus") / 100
                            + "\t" + tag.getInt("baseExplosionPower") * (id.equals("tempestad") ? 2 : 1) + "\n");
                    }
                }
                for (String biome : new String[]{"plains", "swamp", "desert", "stony_peaks"}) {
                    for (boolean thunder : new boolean[]{false, true}) {
                        var context = new SpawnWeights.Context(Level.OVERWORLD.location(),
                            ResourceLocation.withDefaultNamespace(biome), thunder, thunder);
                        for (int day = 1; day <= 150; day++) {
                            double[] weights = profiles.chances(day, context, false);
                            for (var variant : CreeperBlast.Variant.values())
                                writer.write("spawn\t" + preset.id() + "\t" + day + "\t" + variant.getSerializedName()
                                    + "\t" + biome + "\t" + thunder + "\t" + 100 * weights[variant.ordinal()] + "\n");
                        }
                    }
                }
            }
        } finally {
            profiles.balance = previous;
        }
    }
}
