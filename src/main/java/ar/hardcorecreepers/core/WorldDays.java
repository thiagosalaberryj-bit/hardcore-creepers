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

    static double debutShare(String id) {
        return switch (id) {
            case "acechador", "emboscador" -> .50;
            case "flashbang", "kamikaze" -> .35;
            case "demoledor", "cazador", "corruptor" -> .25;
            case "fantasma" -> .20;
            case "tempestad" -> .15;
            case "singularidad" -> .10;
            default -> 0;
        };
    }

    static void sand(double[] weights) {
        boolean kamikaze = weights[5] > 0, demolisher = weights[3] > 0;
        java.util.Arrays.fill(weights, 0);
        if (kamikaze) weights[5] = demolisher ? 2.0/3 : 1;
        if (demolisher) weights[3] = kamikaze ? 1.0/3 : 1;
    }

    // The normal floor takes precedence over the 70% target. Never revive a blocked variant.
    static void visitors(double[] weights, double minimum) {
        if (weights[6] <= 0) return;
        double others = 0;
        for (int i=1; i<weights.length; i++) if (i!=6) others+=weights[i];
        if (others+weights[0]<=0) return;
        double normal = weights[0]==0 ? 0 : Math.max(minimum,.3*weights[0]/(others+weights[0]));
        weights[0]=normal;
        weights[6]=Math.min(.7,1-normal);
        if (others>0) for (int i=1; i<weights.length; i++)
            if (i!=6) weights[i]*=Math.max(0,1-normal-weights[6])/others;
    }

    // Split the unreserved portion proportionally, preserving zero weights.
    static void pair(double[] weights, int first, int second, double minimum) {
        pair(weights, first, second, minimum, .35);
    }

    static void pair(double[] weights, int first, int second, double minimum, double target) {
        double rest = 0;
        for (int i = 0; i < weights.length; i++) if (i != first && i != second) rest += weights[i];
        int count = (weights[first] > 0 ? 1 : 0) + (weights[second] > 0 ? 1 : 0);
        if (count == 0) return;
        double share = rest > 0 ? target : 1.0 / count;
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] == 0) continue;
            if (i == first || i == second) weights[i] = share;
            else weights[i] *= (1 - share * count) / rest;
        }
        normalize(weights, minimum);
    }

    // Input is the normalized local distribution. Only borrow from non-debut rolls,
    // and preserve the original ratios above the guaranteed Normal share.
    static void debut(double[] weights, double[] targets, double minimum) {
        double featured = 0, requested = 0, available = Math.max(0, weights[0] - minimum);
        for (int i = 1; i < weights.length; i++) {
            if (targets[i] == 0) available += weights[i];
            else if (weights[i] > 0) {
                featured += weights[i];
                requested += Math.max(0, targets[i] - weights[i]);
            }
        }
        double extra = Math.min(.5 - featured, Math.min(requested, available));
        if (extra <= 0) return;
        double take = extra / available;
        weights[0] -= Math.max(0, weights[0] - minimum) * take;
        for (int i = 1; i < weights.length; i++) {
            if (targets[i] == 0) weights[i] *= 1 - take;
            else if (weights[i] > 0) weights[i] += Math.max(0, targets[i] - weights[i]) * (extra / requested);
        }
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
