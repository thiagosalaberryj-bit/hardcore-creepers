package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import com.electronwill.nightconfig.core.CommentedConfig;
import java.util.Arrays;

/** Exercise NeoForge's real config correction without reading or writing player files. */
public final class CompatibilityCheck {
    public static void main(String[] args) {
        // These ordinals travel over the wire and index the saved night challenge mask.
        var order = Arrays.stream(Variant.values()).map(Variant::getSerializedName).toList();
        check(String.join(",", order).equals("normal,acechador,emboscador,demoledor,cazador,kamikaze,"
            + "fantasma,corruptor,tempestad,flashbang,singularidad"), "2.0.0 variant order");

        var client = CommentedConfig.inMemory();
        client.set("flashbang.explosionVolume", .25);
        BlastPreferences.SPEC.correct(client);
        check(!client.<Boolean>get("flashbang.darkFlash") && client.<Double>get("flashbang.ringingVolume") == 1, "original Flashbang");
        client.set("flashbang.darkFlash", true);
        client.set("flashbang.ringingVolume", 0.0);
        BlastPreferences.SPEC.correct(client);
        check(client.<Boolean>get("flashbang.darkFlash") && client.<Double>get("flashbang.ringingVolume") == 0, "local accessibility");
        check(client.<Double>get("flashbang.explosionVolume") == .25, "preserve blast volume");

        var profiles = new VariantProfiles();
        var server = CommentedConfig.inMemory();
        server.set("progression.progressionRate", .5);
        server.set("demoledor.abilities.shieldBlock", 23);
        server.set("tempestad.enabled", false);
        server.set("fantasma.spawning.spawnWeight", 0.0);
        profiles.spec.correct(server);
        check(!server.contains("achievements.adaptiveMastery"), "no manual switch");
        for (String id : order) {
            String key = id + ".abilities.terrainDamage";
            check(id.equals("flashbang") ? !server.contains(key) : server.<Boolean>get(key), id);
        }
        server.set("achievements.adaptiveMastery", true);
        server.set("demoledor.abilities.terrainDamage", false);
        profiles.spec.correct(server);
        check(!server.contains("achievements.adaptiveMastery") && !server.<Boolean>get("tempestad.enabled")
            && server.<Double>get("fantasma.spawning.spawnWeight") == 0, "preserve disabled variants");
        check(!server.<Boolean>get("demoledor.abilities.terrainDamage") && server.<Boolean>get("normal.abilities.terrainDamage"),
            "independent terrain settings");
        check(server.<Double>get("progression.progressionRate") == .5 && server.<Integer>get("demoledor.abilities.shieldBlock") == 23,
            "preserve world settings");

        int all = (1 << order.size()) - 1;
        for (int bits = 0; bits <= all; bits++) {
            var roster = new BestiaryRoster(bits);
            int count = Integer.bitCount(bits), specials = Integer.bitCount(bits & ~1);
            check(roster.size() == count && roster.specials() == specials, "catalog size");
            check(roster.photoTarget() == Math.min(specials, 3) && roster.nightTarget() == Math.min(count, 3), "group targets");
            for (int id = 1; id <= GoalSettings.COUNT; id++) {
                int dependency = switch (id) {
                    case 28 -> 0;
                    case 29 -> 1;
                    case 30 -> 2;
                    case 15, 31 -> 3;
                    case 32 -> 4;
                    case 33 -> 5;
                    case 20, 34 -> 6;
                    case 21, 35 -> 7;
                    case 17, 23, 36 -> 8;
                    case 19, 37 -> 9;
                    case 41, 42, 43 -> 10;
                    default -> -1;
                };
                boolean expected = dependency >= 0 ? (bits & (1 << dependency)) != 0
                    : id == 2 || id == 38 || id == 39 ? specials > 0 : count > 0 || id == 1;
                check(roster.visible(id) == expected, "goal " + id + " in mask " + bits);
            }
        }
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }
}
