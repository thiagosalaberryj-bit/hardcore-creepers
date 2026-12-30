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
        eventPace();
        debutDays();
        double[] sand = {.6,.1,0,.1,0,.2};
        double[] forest = {.5,.2,.1,0,.2};
        WorldDays.pair(forest,1,2,.09);
        check(Math.abs(forest[1]-.35)<1e-8 && Math.abs(forest[2]-.35)<1e-8 && forest[3]==0, "forest pair");
        WorldDays.sand(sand);
        check(java.util.Arrays.equals(sand,new double[]{0,0,0,1.0/3,0,2.0/3}), "exclusive sandstorm");
        double[] veto = {.1,.3,0,.6,0,0};
        WorldDays.sand(veto);
        check(veto[3]==1 && veto[5]==0, "storm respects veto");
        veto[3]=0;
        WorldDays.sand(veto);
        check(java.util.Arrays.stream(veto).sum()==0, "no substitutes");
        check(ThreatOutline.behindCover(7, 7, 36, -3), "close pursuit");
        check(!ThreatOutline.behindCover(7, 7, 25, -4), "under house");
        check(!ThreatOutline.behindCover(7, 8, 4, 1), "other player");
        check(!ThreatOutline.behindCover(0, 0, 4, 1), "idle");
        check(!ThreatOutline.behindCover(7, 7, 37, 0), "far");
        String[] ids = {"normal", "acechador", "emboscador", "demoledor", "flashbang", "kamikaze",
            "cazador", "corruptor", "fantasma", "tempestad", "singularidad"};
        int[] days = {1, 3, 4, 6, 8, 10, 12, 15, 18, 21, 24};
        int[] sharesOnDebut = {0, 50, 50, 25, 35, 35, 25, 25, 20, 15, 10};
        for (int i = 1; i < ids.length; i++) {
            double[] roll = {.81, .1, .09};
            WorldDays.debut(roll, new double[]{0, 0, WorldDays.debutShare(ids[i])}, .09);
            check(Math.abs(roll[2] - sharesOnDebut[i] / 100.0) < 1e-10, "share " + ids[i]);
            check(Math.abs(roll[0] + roll[1] + roll[2] - 1) < 1e-10, "normalized " + ids[i]);
        }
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

    private static void debutDays() {
        double[] weights = {.8, .09, .11, 0};
        WorldDays.debut(weights, new double[]{0, .5, 0, .35}, .09);
        check(weights[1] == .5 && weights[3] == 0, "debut and local exclusion");
        double[] pair = {.8, .1, .1};
        WorldDays.debut(pair, new double[]{0, .5, .5}, .09);
        check(pair[0] == .5 && pair[1] == .25 && pair[2] == .25, "shared debut");
        double[] capped = {.85, .1, .05};
        WorldDays.debut(capped, new double[]{0, .5, 0}, .8);
        check(capped[0] >= .8 && Math.abs(capped[1] - .2) < 1e-9, "protect normal");
        double[] high = {0, .6, .4};
        WorldDays.debut(high, new double[]{0, .15, 0}, .09);
        check(high[1] == .6 && high[0] == 0, "do not lower a naturally common variant");
    }

    private static void eventPace() {
        var partial = new EventPace(0,0,0).add(false, 6000, 50000);
        check(!partial.ready(false), "500 blocks is half a trip");
        var atHome = partial.add(true, 12000, 80000);
        check(atHome.ready(true) && !atHome.ready(false), "home and travel are independent");
        var trip = atHome.consume(true).add(false, 6000, 50000);
        check(trip.ready(false) && !trip.ready(true), "500 + 500 blocks");
        check(!trip.consume(false).ready(false), "single opportunity");
        check(!partial.add(false, 29999, 0).ready(false), "before 30 minutes");
        check(partial.add(false, 30000, 0).ready(false), "30 active minutes");
        check(EventPace.inside(128,0) && !EventPace.inside(128,1), "horizontal radius");
        check(!EventPace.canStart(5 * 24000L + 13000,5,true)
            && !EventPace.canStart(6 * 24000L,6,false)
            && EventPace.canStart(6 * 24000L,5,true), "hold opportunity until daytime");
        var random = new java.util.Random(20261217);
        long day = 0;
        for (int i=0; i<10000; i++) {
            long next = EventPace.nextDay(day, random.nextInt(6));
            check(next - day >= 5 && next - day <= 10, "calendar spacing");
            check(!EventPace.canStart((next - 1) * 24000, next, true)
                && EventPace.canStart(next * 24000, next, true), "one roll, calendar days");
            day = next;
        }
        System.out.println("Event calendar: 10000 eligible intervals, mean " + day / 10000.0 + " Minecraft days");
        check(day > 74000 && day < 76000, "average calendar spacing");
        double[] weights = {.75,.1,.05,.1,0};
        EventPace.favor(weights,3,.09);
        check(weights[3] == .4 && weights[4] == 0 && weights[1] == 2*weights[2], "event odds");
        double[] floor = {.7,.1,.1,.1};
        EventPace.favor(floor,3,.7);
        check(floor[0] >= .7 && Math.abs(java.util.Arrays.stream(floor).sum()-1)<1e-9, "normal floor");
        double[] disabled = {.8,.2,0};
        EventPace.favor(disabled,2,.09);
        check(disabled[0] == .8 && disabled[2] == 0, "disabled event variant");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
