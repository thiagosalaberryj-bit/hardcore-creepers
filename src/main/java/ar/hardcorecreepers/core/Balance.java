package ar.hardcorecreepers.core;

import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/** World-local modifiers. Never copy effective values back into the user's TOML. */
public enum Balance {
    VANILLA(.60, .35, .55, .65, 100, .68, 10, 5, 0, 0),
    ADVANCED(.82, .68, .78, .85, 175, .85, 25, 15, 5, 0),
    HARDCORE(1, 1, 1, 1, 250, 1, 40, 25, 10, 5),
    CUSTOM(1, 1, 1, 1, 250, 1, 0, 0, 0, 0);

    private static final ResourceLocation STORAGE = ResourceLocation.fromNamespaceAndPath("hc5core", "balance");
    final double health, penetration, duration, rate, specials;
    public final int cap;
    final Growth growth;
    public double pace() { return rate; }

    Balance(double health, double penetration, double duration, double rate, int cap, double specials,
            double hpGain, double damageGain, double speedGain, double fuseCut) {
        growth = new Growth(hpGain, damageGain, speedGain, fuseCut);
        this.health = health;
        this.penetration = penetration;
        this.duration = duration;
        this.rate = rate;
        this.cap = cap;
        this.specials = specials;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    static Balance load(MinecraftServer server) {
        String saved = server.getCommandStorage().get(STORAGE).getString("profile");
        for (Balance value : values()) if (value.id().equals(saved)) return value;
        return CUSTOM;
    }

    static boolean needsSetup(MinecraftServer server) {
        var storage = server.getCommandStorage();
        if (storage.get(STORAGE).contains("profile")) return false;
        if (storage.get(STORAGE).getBoolean("pending")) return true;
        if (server.overworld().getGameTime() > 0 || Core.read(server.getScoreboard(), "#progress_ticks", -1) >= 0) {
            CUSTOM.save(server);
            return false;
        }
        var pending = new CompoundTag();
        pending.putBoolean("pending", true);
        storage.set(STORAGE, pending);
        return true;
    }

    void save(MinecraftServer server) {
        var tag = new CompoundTag();
        tag.putString("profile", id());
        server.getCommandStorage().set(STORAGE, tag);
    }

    // High-power and charged blasts have a much larger raw impact before armor.
    double damage(String id) {
        if (this == HARDCORE || this == CUSTOM) return 1;
        boolean vanilla = this == VANILLA;
        return switch (id) {
            case "normal" -> vanilla ? .67 : .86;
            case "acechador" -> vanilla ? .48 : .75;
            case "emboscador" -> vanilla ? .38 : .68;
            case "demoledor" -> vanilla ? .196 : .19;
            case "cazador" -> vanilla ? .34 : .65;
            case "kamikaze" -> vanilla ? .40 : .70;
            case "fantasma" -> vanilla ? .28 : .60;
            case "corruptor" -> vanilla ? .32 : .65;
            case "singularidad" -> vanilla ? .24 : .50;
            case "tempestad" -> vanilla ? .26 : .60;
            case "flashbang" -> vanilla ? .70 : .85;
            default -> 1;
        };
    }

    double hp(String id) {
        return switch (id) {
            case "normal", "flashbang" -> 1;
            case "fantasma", "acechador" -> (1 + health) / 2;
            default -> health;
        };
    }

    int time(int base) {
        return base == 0 ? 0 : Math.max(1, (int)Math.round(base * duration));
    }

    int power(String id, int base) {
        if (this == HARDCORE || this == CUSTOM) return base;
        double factor = switch (id) {
            case "demoledor" -> this == VANILLA ? .58 : .83;
            case "singularidad", "tempestad", "kamikaze", "corruptor", "cazador" -> this == VANILLA ? .75 : .90;
            default -> 1;
        };
        return Math.max(1, (int)Math.round(base * factor));
    }

    void tune(String id, CompoundTag stats, CompoundTag abilities) {
        if (this == CUSTOM) return;
        // Migrate previous defaults only in preset worlds.
        if (id.equals("corruptor")) {
            int range = abilities.getInt("range"), hunger = abilities.getInt("hungerAmplifier");
            if ((range == 6 && hunger == 2) || ((range == 9 || range == 16) && hunger == 3)) {
                abilities.putInt("range", CombatSettings.GAS_RADIUS);
                abilities.putInt("hungerAmplifier", 3);
            }
        }
        stats.putDouble("maxHealth", Math.max(1, Math.round(stats.getDouble("maxHealth") * hp(id) * 100) / 100.0));
        stats.putInt("damagePercent", (int)Math.round(stats.getInt("damagePercent") * damage(id)));
        if (this != HARDCORE) {
            stats.putInt("baseExplosionPower", power(id, stats.getInt("baseExplosionPower")));
            for (String key : abilities.getAllKeys()) {
                if (key.endsWith("Seconds") || key.equals("duration")) abilities.putInt(key, time(abilities.getInt(key)));
            }
        }
        // Keep the fast flanker closer to its territory than the long-range Hunter.
        if (id.equals("acechador")) stats.putDouble("followRange", Math.min(48, stats.getDouble("followRange")));
        // Leave slowing traps to the ambusher. The ghost obscures sight and the runner leaps.
        if (id.equals("fantasma") || id.equals("kamikaze")) abilities.remove("slowness");
        if (id.equals("emboscador")) abilities.remove("blindness");
    }
}
