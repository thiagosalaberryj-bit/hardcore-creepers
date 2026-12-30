package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.List;

public final class StormFuseCheck {
    public static void main(String[] args) {
        check(StormRules.fieldRadius(22,76)==22,"first pulse uses the complete blast radius");
        check(StormRules.fieldRadius(22,0)==1,"last pulse at center");
        check(StormRules.fieldRadius(14,38)==7.5,"custom power and contraction");
        check(StormRules.FIELD_TICKS/StormRules.PULSE==20,"five pulses per second for four seconds");
        for(int phase=1;phase<=5;phase++) {
            check(StormRules.warning(phase)==35-(phase-1)*5,"warning in phase "+phase);
            for(boolean practice:new boolean[]{false,true}) {
                int lock=practice?30:12;
                check(StormRules.lock(practice)==lock,"blue sparks and sound start together");
                check(StormRules.impactAge(phase,practice)==lock+40-phase*5,"charge to impact");
            }
            check(StormRules.lead(0,phase,1)==0,"stationary target");
            check(StormRules.lead(.28,phase,2)==3,"three blocks ahead");
        }
        check(StormRules.lead(.28,4,1)>6 && StormRules.lead(2,4,1)==9,"predict sprint with a cap");
        int[] intervals={18,12,8,7,5};
        for(int phase=1;phase<=5;phase++) {
            check(StormRules.reinforcementInterval(8,phase)==intervals[phase-1],"original Hardcore timing");
            for(int players:new int[]{1,2,3,5,10,30}) {
                int total=0,min=100,max=0;
                for(int i=0;i<players;i++) {
                    int slots=StormRules.reinforcementSlots(phase,players,i);
                    total+=slots;
                    min=Math.min(min,slots);
                    max=Math.max(max,slots);
                }
                check(min>0 && max-min<=1,"fair allocation");
                check(total==(9*Math.min(3,phase)*players+2)/5,"1.8x capacity");
                if(players==30 && phase>=3) check(total==162,"30 players in late storm");
            }
        }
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
