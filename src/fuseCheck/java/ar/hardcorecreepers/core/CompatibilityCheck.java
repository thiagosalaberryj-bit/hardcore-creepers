package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Exercise NeoForge's real config correction without reading or writing player files. */
public final class CompatibilityCheck {
    private static void checkGasRange(int open, int tunnel) {
        var range = new CloudSpread.Range(open, tunnel);
        var field = new CloudSpread(BlockPos.ZERO, range, (x, y, z) -> y < 0);
        var hall = new CloudSpread(BlockPos.ZERO, range, (x, y, z) -> y < 0 || Math.abs(x) == 2);
        check(field.depth(new Vec3(0, 0, open), 1) > 0 && field.depth(new Vec3(0, 0, open + 1), 1) == 0, "open gas");
        check(hall.depth(new Vec3(0, 0, tunnel), 1) > 0 && hall.depth(new Vec3(0, 0, tunnel + 1), 1) == 0, "tunnel gas");
        check(hall.depth(new Vec3(0, 0, tunnel), .75f) == 0, "front has not arrived");
        check(hall.depth(new Vec3(3, 0, 0), 1) == 0, "sealed wall");
        var exit = new CloudSpread(BlockPos.ZERO, range, (x, y, z) -> y < 0
            || (Math.abs(x) == 2 && z < tunnel / 2));
        int reach = tunnel / 2 + open / 2;
        check(exit.depth(new Vec3(0, 0, reach), 1) > 0 && exit.depth(new Vec3(0, 0, reach + 1), 1) == 0,
            "tunnel opens into a room");
    }

    public static void main(String[] args) throws IOException {
        checkGasRange(32, 64);
        checkGasRange(32, 96);
        checkGasRange(12, 24);
        checkGasRange(16, 16);
        // Gradle's JsonSlurper accepts some malformed objects that the game rejects.
        for (String locale : new String[]{"es_ar", "en_us"}) {
            String path = "/assets/hc5core/lang/" + locale + ".json";
            try (var stream = CompatibilityCheck.class.getResourceAsStream(path)) {
                check(stream != null, path);
                var reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
                check(JsonParser.parseReader(reader).getAsJsonObject().has("hc5core.book.replaceIn"), path);
            }
        }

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
        check(server.<Integer>get("corruptor.abilities.abilityRange") == 32
            && server.<Integer>get("corruptor.abilities.tunnelRange") == 64
            && server.<Integer>get("corruptor.abilities.cloudTicks") == 600
            && !server.contains("corruptor.abilities.slowness")
            && server.<Integer>get("corruptor.abilities.hunger.effectLevel") == 4, "corruptor defaults");
        server.set("corruptor.abilities.abilityRange", 12);
        server.set("corruptor.abilities.tunnelRange", 24);
        profiles.spec.correct(server);
        check(server.<Integer>get("corruptor.abilities.abilityRange") == 12
            && server.<Integer>get("corruptor.abilities.tunnelRange") == 24, "independent gas distances");
        for (var preset : Balance.values()) {
            var gas = new net.minecraft.nbt.CompoundTag();
            gas.putInt("duration", server.<Integer>get("corruptor.abilities.cloudTicks"));
            preset.tune("corruptor", new net.minecraft.nbt.CompoundTag(), gas);
            int expectedTicks = switch (preset) {
                case VANILLA -> 330;
                case ADVANCED -> 468;
                case HARDCORE, CUSTOM -> 600;
            };
            check(gas.getInt("duration") == expectedTicks, "gas duration " + preset);
            gas.remove("duration");
            gas.putInt("range", 6);
            gas.putInt("hungerAmplifier", 2);
            preset.tune("corruptor", new net.minecraft.nbt.CompoundTag(), gas);
            boolean custom = preset == Balance.CUSTOM;
            check(gas.getInt("range") == (custom ? 6 : 32)
                && gas.getInt("hungerAmplifier") == (custom ? 2 : 3), "legacy gas profile " + preset);
            gas.putInt("range", 9);
            gas.putInt("hungerAmplifier", 3);
            preset.tune("corruptor", new net.minecraft.nbt.CompoundTag(), gas);
            check(gas.getInt("range") == (custom ? 9 : 32), "previous gas profile " + preset);
            gas.putInt("range", 12);
            preset.tune("corruptor", new net.minecraft.nbt.CompoundTag(), gas);
            check(gas.getInt("range") == 12, "configured gas range " + preset);
        }
        check(!server.contains("achievements.adaptiveMastery"), "no manual switch");
        for (String id : order) {
            String key = id + ".abilities.terrainDamage";
            check(id.equals("flashbang") ? !server.contains(key)
                : server.<Boolean>get(key) == !id.equals("corruptor"), id);
        }
        server.set("achievements.adaptiveMastery", true);
        server.set("demoledor.abilities.terrainDamage", false);
        server.set("corruptor.abilities.terrainDamage", true);
        server.set("corruptor.abilities.slowness.effectLevel", 4);
        profiles.spec.correct(server);
        check(server.<Boolean>get("corruptor.abilities.terrainDamage")
            && !server.contains("corruptor.abilities.slowness"), "retain terrain override and retire gas slowness");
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
