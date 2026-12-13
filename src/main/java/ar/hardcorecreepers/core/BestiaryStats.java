package ar.hardcorecreepers.core;

import java.util.List;

/** Pure calculations shared between the bestiary pages and their presentation. */
public final class BestiaryStats {
    public static final List<Integer> DISTANCES = List.of(3, 5, 8);
    public static final List<String> METRICS = List.of("health", "speed", "power", "fuse");

    private BestiaryStats() {}

    // 1.21.1 ExplosionDamageCalculator with full exposure and equal elevation.
    static float openAir(int power, int distance) {
        double radius = 2.0 * power;
        if (radius <= 0 || distance > radius) return 0;
        double impact = 1 - distance / radius;
        return (float) ((impact * impact + impact) * .5 * 7 * radius + 1);
    }

    public static int segments(double value, double max) {
        if (value <= 0 || max <= 0) return 0;
        return Math.clamp(Math.round(10 * value / max), 1, 10);
    }

    public static float remaining(float life, float absorption, float hit) {
        return Math.max(0, life - Math.max(0, hit - absorption));
    }
}
