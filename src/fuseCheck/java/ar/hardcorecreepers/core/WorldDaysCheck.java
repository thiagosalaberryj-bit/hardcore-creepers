package ar.hardcorecreepers.core;

public final class WorldDaysCheck {
    public static void main(String[] args) {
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
        int[][] shares = {{1,0}, {2,0}, {3,10}, {4,15}, {6,20}, {10,30}, {15,40}, {21,50},
            {30,60}, {50,75}, {100,85}, {500,85}};
        for (var point : shares) check(WorldDays.specialShare(point[0]) == point[1] / 100.0, "share " + point[0]);
        for (int d = 2; d <= 500; d++) {
            check(WorldDays.difficulty(d) >= WorldDays.difficulty(d - 1), "difficulty fell");
            check(WorldDays.specialShare(d) >= WorldDays.specialShare(d - 1), "share fell");
        }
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
