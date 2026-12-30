package ar.hardcorecreepers.core;

/** Timing and distances shared by the storm and its client effects. */
public final class StormRules {
    private StormRules() {}
    public static final int FIELD_TICKS = 80;
    public static final int COLLAPSE_FIELD_TICKS = 140;
    public static final double ZONE_RADIUS = 2.5;
    static final int PULSE = 4;

    public static double fieldRadius(double initial, long remaining) {
        return fieldRadius(initial,remaining,FIELD_TICKS);
    }

    public static double fieldRadius(double initial, long remaining,int duration) {
        // The first damaging pulse reaches the perimeter. The last covers the center.
        int span=duration-PULSE;
        return 1 + (initial - 1) * Math.clamp(remaining, 0, span) / span;
    }

    static float strikeFloor(int phase) { return phase<=2 ? 4f : 6f; }

    static int lock(boolean practice) { return practice ? 30 : 12; }

    static int impactAge(int phase,boolean practice) { return lock(practice)+warning(phase); }

    static int warning(int phase) {
        return 40 - 5 * phase;
    }

    // Every other volley aims three blocks ahead. Later phases also predict
    // travel through both the initial sparks and the blue warning.
    static double lead(double speed, int phase, int volley) {
        if (speed < .045) return 0;
        if (phase < 3 || volley % 2 == 0) return 3;
        return Math.clamp(speed * (12 + warning(phase)), 3, 9);
    }

    static int reinforcementInterval(int base,int phase) {
        return Math.max(5,base+switch(phase) {
            case 1 -> 10;
            case 2 -> 4;
            case 3 -> 0;
            case 4 -> -1;
            default -> -3;
        });
    }

    // Round the 1.8x allowance once for the group, then share it evenly.
    static int reinforcementSlots(int phase,int players,int index) {
        if(players==0) return 0;
        int total=(int)Math.round(1.8*Math.min(phase,3)*players);
        return total/players+(index<total%players?1:0);
    }
}
