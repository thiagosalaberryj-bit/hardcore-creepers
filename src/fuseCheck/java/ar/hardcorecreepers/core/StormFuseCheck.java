package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.List;

public final class StormFuseCheck {
    public static void main(String[] args) {
        var fuse = new StormFuse();
        for (int duration : new int[]{80, 70, 60, 50, 40, 40}) {
            check(fuse.start(80, 0) == 0 && fuse.limit() == duration, "duration " + duration);
            var strikes = new ArrayList<Integer>();
            for (int tick = 0; tick < duration; tick++) {
                if (fuse.strike(tick)) strikes.add(tick);
            }
            if (duration == 80) check(strikes.equals(List.of(0,10,20,26,32,38,42,46,50,54,58,60,62,64,66,68,70,72,74,76,78)), "base");
            if (duration == 40) check(strikes.equals(List.of(0,4,8,12,16,20,22,24,26,28,30,32,34,36,38)), "fast");
            for (int i = 0; i < 110; i++) fuse.unlit(true);
        }
        for (int i = 0; i < 99; i++) fuse.unlit(false);
        fuse.start(80, 0);
        check(fuse.limit() == 40, "still alert before five seconds");
        for (int i = 0; i < 100; i++) fuse.unlit(false);
        fuse.start(80, 0);
        check(fuse.limit() == 80, "reset after five seconds");
        fuse.unlit(true);
        int progress = fuse.start(80, 76);
        check(fuse.limit() - progress == 10 && fuse.strike(progress), "late restart warning");
        fuse.unlit(true);
        progress = fuse.start(80, 34);
        check(fuse.limit() - progress == 36 && fuse.strike(progress), "no double penalty");
        var custom = new StormFuse();
        for (int i = 0; i < 6; i++) {
            custom.start(30, 0);
            check(custom.limit() == 30, "short custom fuses");
            custom.unlit(true);
        }
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
