package ar.hardcorecreepers.core;

/** Cues in seconds on the calendar, shared by the field and the client. */
public final class HorizonTimeline {
    private HorizonTimeline() {}

    // The hold starts after ascent. Both terrain and entities follow the same envelope.
    static final int RISE=14, FALL=14, LONG_HOLD=160, FRONT_HOLD=30;

    public static int hold(int phase,int length,int age) {
        if (phase==2 && length>=40 && age==time(2,length,135)) return LONG_HOLD;
        return switch (phase) { case 2 -> 40; case 3 -> 50; case 4 -> 60; default -> 20; };
    }

    public record Lift(double base,double height,int hold) {
        public int duration() { return RISE+hold+FALL; }

        public double y(int tick) {
            if (tick<=0 || tick>=duration()) return base;
            if (tick<RISE) return base+height*(1-Math.pow(1-tick/(double)RISE,2));
            int air=tick-RISE;
            if (air<hold) {
                // A slow vertical drift keeps long suspensions in motion even at the apex.
                return base+height+.18*Math.sin(air*.28)*Math.min(1,(hold-air)/5.);
            }
            return base+height*(1-Math.pow((air-hold)/(double)FALL,2));
        }

        public double velocity(int tick,double current) {
            return Math.clamp(y(tick)-current,-.48,.48);
        }
    }

    public static int duration(int phase) {
        return switch (phase) { case 1 -> 120; case 2 -> 180; case 3 -> 240; default -> 60; };
    }

    public static int time(int phase, int length, int second) {
        return Math.round((float)second * length / duration(phase));
    }

    static final int TRAVEL_TICKS=8;
    public static final int WARNING=100, RELEASE=430, END=460;
    public static final double RADIUS=6, CORE=1.25;
    public static final double COLLAPSE_RADIUS=8;

    public static double wellRadius(boolean collapse,int age) {
        double t=Math.clamp(age/120.,0,1);
        return (collapse?COLLAPSE_RADIUS:RADIUS)+6*t*t*(3-2*t);
    }

    // Stagger the front and flanks by two seconds. Leave time for every well to close.
    static int wellSlot(int phase,int length,int age) {
        if (phase<2 || phase>4 || age<0 || age*20+END>length*20) return 0;
        int first=phase==2 ? 20 : phase==3 ? 10 : 2;
        if (age<first) return 0;
        int interval=phase==2 ? 13 : phase==3 ? 10 : 8;
        int beat=(age-first)%interval;
        if (beat==0) return 1;
        if (beat==2) return 2;
        return beat==4 ? 3 : 0;
    }

    static boolean crush(int contactTicks) {
        return contactTicks>=20 && (contactTicks-20)%15==0;
    }

    // 1–3 are progressively stronger shocks. The fourth releases the field.
    public static int pulse(int phase, int length, int age) {
        if (phase < 1 || age < 0) return 0;
        if (age == length) return phase < 4 ? phase : 0;
        if (age == 0) return phase - 1;
        if (length < 40 || age > length) return 0;
        return switch (phase) {
            case 1 -> age==length/3 || age==2*length/3 ? 1 : 0;
            case 2 -> age == time(phase,length,45) || age == time(phase,length,135) ? 1 : 0;
            case 3 -> age == time(phase,length,80) || age == time(phase,length,160) ? 2 : 0;
            case 4 -> age == length-5 ? 4 : age == length-10 || age == length-15
                || age == time(phase,length,20) || age == time(phase,length,35) ? 3 : 0;
            default -> 0;
        };
    }
}
