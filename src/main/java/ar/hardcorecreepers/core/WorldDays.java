package ar.hardcorecreepers.core;

/** Day one begins at tick zero. Interpolate between design milestones, never real time. */
final class WorldDays {
    static final int LENGTH = 24000;
    static final long WEEK = 7L * LENGTH;
    private static final int[][] DIFFICULTY = {
        {1,0}, {5,10}, {10,25}, {15,40}, {20,55}, {30,75}, {50,100}, {75,150}, {100,200}, {150,250}
    };
    private static final int[][] SPECIALS = {
        {1,0}, {2,0}, {3,7}, {6,20}, {21,50}, {30,72}, {50,91}
    };

    static int replacementDays(long now, long next, long earnedDay) {
        // Older saves recorded the day of the achievement but not its payout time.
        if (next == 0) next = (earnedDay - 1) * LENGTH + WEEK;
        return (int) Math.ceilDiv(Math.max(0, next - now), LENGTH);
    }

    static int unlock(String variant) {
        return switch (variant) {
            case "normal" -> 1;
            case "acechador" -> 3;
            case "emboscador" -> 4;
            case "demoledor" -> 6;
            case "flashbang" -> 8;
            case "kamikaze" -> 10;
            case "cazador" -> 12;
            case "corruptor" -> 15;
            case "fantasma" -> 18;
            case "tempestad" -> 21;
            case "singularidad" -> 24;
            default -> throw new IllegalArgumentException(variant);
        };
    }

    static int difficulty(int day) { return (int) interpolate(day, DIFFICULTY); }

    // Manual lab levels and previous initialDifficulty settings still use difficulty points.
    static int dayAt(int level) {
        int low = 1, high = 150;
        while (low < high) {
            int middle = (low + high) / 2;
            if (difficulty(middle) < level) low = middle + 1;
            else high = middle;
        }
        return low;
    }

    static double specialShare(int day) {
        return interpolate(day, SPECIALS) / 100;
    }

    private static double interpolate(int day, int[][] points) {
        for (int i = 1; i < points.length; i++) {
            int[] from = points[i - 1], to = points[i];
            if (day <= to[0]) return from[1] + (double)(day - from[0]) * (to[1] - from[1]) / (to[0] - from[0]);
        }
        return points[points.length - 1][1];
    }

    // The minimum applies only where Normal is eligible. A zero total means no conversion.
    static void normalize(double[] weights, double minimum) {
        double specials = 0;
        for (int i = 1; i < weights.length; i++) specials += weights[i];
        double total = weights[0] + specials;
        if (total == 0) return;
        weights[0] = weights[0] == 0 ? 0 : Math.max(minimum, weights[0] / total);
        if (specials > 0) {
            for (int i = 1; i < weights.length; i++) weights[i] = weights[i] / specials * (1 - weights[0]);
        }
    }
}
