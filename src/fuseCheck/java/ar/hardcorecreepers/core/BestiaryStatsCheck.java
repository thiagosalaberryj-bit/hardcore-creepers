package ar.hardcorecreepers.core;

public final class BestiaryStatsCheck {
    public static void main(String[] args) {
        check(BestiaryStats.openAir(3, 3) == 16.75f, "normal at 3 blocks");
        check(BestiaryStats.openAir(3, 6) == 1, "radius boundary");
        check(BestiaryStats.openAir(3, 8) == 0, "outside radius");
        check(BestiaryStats.openAir(1, 3) == 0, "short range");
        check(BestiaryStats.openAir(0, 0) == 0, "missing stats");
        for (int power = 1; power <= 64; power++) {
            float last = Float.MAX_VALUE;
            for (int distance : BestiaryStats.DISTANCES) {
                float hit = BestiaryStats.openAir(power, distance);
                check(hit >= 0 && hit <= last, "invalid falloff");
                last = hit;
            }
        }
        check(BestiaryStats.remaining(40, 0, 39) == 1, "half a heart");
        check(BestiaryStats.remaining(40, 0, 64) == 0, "lethal");
        check(BestiaryStats.remaining(40, 4, 44) == 0, "exactly lethal");
        check(BestiaryStats.remaining(40, 4, 43.99f) > 0, "round only for display");
        check(BestiaryStats.remaining(40, 4, 2) == 40, "absorption");
        check(BestiaryStats.segments(0, 0) == 0, "empty scale");
        check(BestiaryStats.segments(1, 120) == 1, "small nonzero");
        check(BestiaryStats.segments(.5, 1) == 5, "half scale");
        check(BestiaryStats.segments(100, 100) == 10, "full scale");
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }
}
