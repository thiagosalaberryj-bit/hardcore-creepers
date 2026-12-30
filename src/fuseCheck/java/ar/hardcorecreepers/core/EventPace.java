package ar.hardcorecreepers.core;

/** Elapsed activity, not calendar time. Each meter holds at most one opportunity. */
public record EventPace(int homeTicks, int travelTicks, int walkingCm) {
    public static final int HOME = 10 * 60 * 20;
    public static final int TRAVEL = 30 * 60 * 20;
    public static final int WALK = 1000 * 100;
    public static final int RADIUS = 128;

    EventPace add(boolean home, int ticks, int cm) {
        if (home) return new EventPace(Math.min(HOME, homeTicks + ticks), travelTicks, walkingCm);
        return new EventPace(homeTicks, Math.min(TRAVEL, travelTicks + ticks),
            Math.min(WALK, walkingCm + Math.max(0, cm)));
    }

    boolean ready(boolean home) {
        return home ? homeTicks >= HOME : travelTicks >= TRAVEL || walkingCm >= WALK;
    }

    EventPace consume(boolean home) {
        return home ? new EventPace(0, travelTicks, walkingCm) : new EventPace(homeTicks, 0, 0);
    }

    static boolean inside(double dx, double dz) {
        return dx * dx + dz * dz <= RADIUS * RADIUS;
    }

    static long nextDay(long day, int draw) {
        return day + 5 + draw; // one uniform draw in [0, 5] per world, never per tick or player
    }

    static boolean canStart(long time, long due, boolean ready) {
        return ready && time / WorldDays.LENGTH >= due && time % WorldDays.LENGTH <= 7200;
    }

    // Preserve hard exclusions, the configured normal floor and the ratios of the remaining pool.
    static void favor(double[] weights, int featured, double minimum) {
        double current = weights[featured];
        if (current <= 0 || current >= .4) return;
        double floor = weights[0] > 0 ? minimum : 0;
        double target = Math.min(.4, 1 - floor);
        if (current >= target) return;
        double scale = (1 - target) / (1 - current);
        if (weights[0] * scale < floor) {
            double rest = 1 - current - weights[0];
            scale = rest > 0 ? Math.max(0, 1 - target - floor) / rest : 0;
            weights[0] = floor;
        } else weights[0] *= scale;
        for (int i = 1; i < weights.length; i++) {
            weights[i] = i == featured ? target : weights[i] * scale;
        }
    }
}
