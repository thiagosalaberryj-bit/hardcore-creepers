package ar.hardcorecreepers.core;

public final class WorldDaysCheck {
    public static void main(String[] args) {
        long claimed = 5L * WorldDays.LENGTH + 6000, next = claimed + WorldDays.WEEK;
        check(WorldDays.replacementDays(claimed, next, 1) == 7, "late claim starts a full week");
        check(WorldDays.replacementDays(claimed + 167999, next, 1) == 1, "last tick of cooldown");
        check(WorldDays.replacementDays(claimed + 168000, next, 1) == 0, "replacement available");
        check(WorldDays.replacementDays(next, next + WorldDays.WEEK, 1) == 7, "replacement restarts cooldown");
        check(WorldDays.replacementDays(8L * WorldDays.LENGTH, 0, 3) == 1, "legacy award on day three");
        check(WorldDays.replacementDays(9L * WorldDays.LENGTH, 0, 3) == 0, "legacy replacement on day ten");
        String[] ids = {"normal", "acechador", "emboscador", "demoledor", "flashbang", "kamikaze",
            "cazador", "corruptor", "fantasma", "tempestad", "singularidad"};
        int[] days = {1, 3, 4, 6, 8, 10, 12, 15, 18, 21, 24};
        for (int i = 0; i < days.length; i++) check(WorldDays.unlock(ids[i]) == days[i], ids[i]);
        int[][] levels = {{1,0}, {5,10}, {10,25}, {15,40}, {20,55}, {30,75}, {50,100},
            {75,150}, {100,200}, {150,250}};
        for (var point : levels) {
            check(WorldDays.difficulty(point[0]) == point[1], "level " + point[0]);
            check(WorldDays.dayAt(point[1]) == point[0], "manual " + point[1]);
        }
        int[][] shares = {{1,0}, {2,0}, {3,7}, {6,20}, {21,50}, {30,72}, {50,91}, {500,91}};
        for (var point : shares) check(WorldDays.specialShare(point[0]) == point[1] / 100.0, "share " + point[0]);
        for (int d = 2; d <= 500; d++) {
            check(WorldDays.difficulty(d) >= WorldDays.difficulty(d - 1), "difficulty fell");
            check(WorldDays.specialShare(d) >= WorldDays.specialShare(d - 1), "share fell");
        }
        double[] rates = {.65, .85, 1};
        int[] caps = {100, 175, 250}, last = {77, 104, 150};
        for (int i = 0; i < rates.length; i++) {
            int cap = caps[i];
            double rate = rates[i];
            check(Growth.points(last[i] - 1, rate, cap) < cap && Growth.points(last[i], rate, cap) == cap, "cap day");
            for (int unlock : days) {
                double previous = 0;
                for (int d = 1; d <= 151; d++) {
                    double fraction = Growth.fraction(Growth.points(d, rate, cap), unlock, rate, cap);
                    check(fraction >= previous && fraction <= 1, "monotone");
                    if (d <= unlock) check(fraction == 0, "unlock");
                    if (d >= last[i]) check(fraction == 1, "cap");
                    previous = fraction;
                }
            }
        }
        var hard = new Growth(40, 25, 10, 5);
        var base = new Growth.Stats(100, 150, .3375, 80);
        var max = hard.apply(base, "tempestad", 1, true);
        check(max.health() == 140 && max.damagePercent() == 188 && max.fuseTicks() == 76, "storm");
        check(Math.abs(max.blocksPerSecond() / base.blocksPerSecond() - 1.1) < 1e-9, "speed");
        check(hard.apply(base, "tempestad", .5, false).damagePercent() == 150, "toggle");
        var flash = hard.apply(new Growth.Stats(1, 25, .75, 5), "flashbang", 1, true);
        check(flash.health() == 1 && flash.fuseTicks() == 5, "flashbang");
        check(hard.apply(new Growth.Stats(20, 100, .4, 20), "emboscador", 1, true).fuseTicks() == 20, "short fuse");
        check(new Growth(0,0,0,0).apply(base, "normal", 1, true).equals(base), "custom default");
        double[] boosted = {.01, 1, 2};
        WorldDays.normalize(boosted, .15);
        check(boosted[0] == .15 && boosted[1] * 2 == boosted[2], "minimum and bonus");
        check(Math.abs(boosted[0] + boosted[1] + boosted[2] - 1) < 1e-9, "sum");
        double[] disabled = {0, 1};
        WorldDays.normalize(disabled, .15);
        check(disabled[0] == 0 && disabled[1] == 1, "disabled normal");
        double[] none = {0, 0};
        WorldDays.normalize(none, .15);
        check(none[0] == 0 && none[1] == 0, "empty pool");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
