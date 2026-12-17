package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import static ar.hardcorecreepers.core.CreeperBlast.Variant.*;

/** Stable variant bits, independent of the day, local weather and current biome. */
public record BestiaryRoster(int mask) {
    private static final Variant[] VARIANTS = Variant.values();

    static BestiaryRoster from(VariantProfiles profiles) {
        int bits = 0;
        for (var v : VARIANTS) if (profiles.enabled(v.getSerializedName())) bits |= 1 << v.ordinal();
        return new BestiaryRoster(bits);
    }

    public boolean includes(Variant v) { return (mask & (1 << v.ordinal())) != 0; }
    int size() { return Integer.bitCount(mask); }
    public int specials() { return size() - (includes(NORMAL) ? 1 : 0); }
    public int photoTarget() { return Math.min(3, specials()); }
    int nightTarget() { return Math.min(3, size()); }

    static boolean challenge(int id) {
        return id >= 28 && id <= 37 || id == 41;
    }

    static Variant variant(int goal) {
        return switch (goal) {
            case 28 -> Variant.NORMAL;
            case 29 -> Variant.ACECHADOR;
            case 30 -> Variant.EMBOSCADOR;
            case 31 -> Variant.DEMOLEDOR;
            case 32 -> Variant.CAZADOR;
            case 33 -> Variant.KAMIKAZE;
            case 34 -> Variant.FANTASMA;
            case 35 -> Variant.CORRUPTOR;
            case 36, 40 -> Variant.TEMPESTAD;
            case 37 -> Variant.FLASHBANG;
            case 41 -> Variant.SINGULARIDAD;
            default -> throw new IllegalArgumentException("Unknown trophy " + goal);
        };
    }

    public boolean visible(int id) {
        if (id == 1) return true;
        if (mask == 0) return false;
        if (challenge(id)) return includes(variant(id));
        return switch (id) {
            case 2, 38, 39 -> specials() > 0;
            case 15 -> includes(DEMOLEDOR);
            case 17, 23 -> includes(TEMPESTAD);
            case 19 -> includes(FLASHBANG);
            case 20 -> includes(FANTASMA);
            case 21 -> includes(CORRUPTOR);
            case 42, 43 -> includes(SINGULARIDAD);
            default -> true;
        };
    }
}
