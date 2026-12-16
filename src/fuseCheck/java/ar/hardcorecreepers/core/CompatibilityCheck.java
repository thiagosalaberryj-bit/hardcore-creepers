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
        check(!server.<Boolean>get("achievements.adaptiveMastery"), "legacy mastery");
        for (String id : order) {
            String key = id + ".abilities.terrainDamage";
            check(id.equals("flashbang") ? !server.contains(key) : server.<Boolean>get(key), id);
        }
        server.set("achievements.adaptiveMastery", true);
        server.set("demoledor.abilities.terrainDamage", false);
        profiles.spec.correct(server);
        check(server.<Boolean>get("achievements.adaptiveMastery") && !server.<Boolean>get("tempestad.enabled")
            && server.<Double>get("fantasma.spawning.spawnWeight") == 0, "preserve disabled variants");
        check(!server.<Boolean>get("demoledor.abilities.terrainDamage") && server.<Boolean>get("normal.abilities.terrainDamage"),
            "independent terrain settings");
        check(server.<Double>get("progression.progressionRate") == .5 && server.<Integer>get("demoledor.abilities.shieldBlock") == 23,
            "preserve world settings");
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }
}
