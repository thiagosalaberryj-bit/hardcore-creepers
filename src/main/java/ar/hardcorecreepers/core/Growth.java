package ar.hardcorecreepers.core;

/** Percentage limits shared by server profiles and the book's local preview. */
public record Growth(double health, double damage, double speed, double fuse) {
    public record Stats(double health, int damagePercent, double speed, int fuseTicks) {
        // Ground acceleration and forward input both use the movement attribute.
        public double blocksPerSecond() { return Growth.blocksPerSecond(speed); }
    }

    public static double blocksPerSecond(double speed) {
        return 20 * .98 * speed * speed / (1 - .6 * .91);
    }

    public static int points(int day, double rate, int cap) {
        return Math.min(cap, WorldDays.difficulty(1 + (int)Math.floor((day - 1) * rate)));
    }

    public static double fraction(int points, int unlock, double rate, int cap) {
        int start = points(unlock, rate, cap);
        if (start >= cap) return 0;
        return Math.clamp((double)(points - start) / (cap - start), 0, 1);
    }

    public Stats apply(Stats base, String id, double progress, boolean scaleDamage) {
        double step = progress / 100;
        double hp = id.equals("flashbang") ? base.health : Math.min(1024, base.health * (1 + health * step));
        int hit = scaleDamage ? (int)Math.round(base.damagePercent * (1 + damage * step)) : base.damagePercent;
        double move = base.speed * Math.sqrt(1 + speed * step);
        int ticks = base.fuseTicks;
        if (ticks > 20) ticks = Math.max(20, ticks - (int)Math.round(ticks * fuse * step));
        return new Stats(hp, hit, move, ticks);
    }
}
