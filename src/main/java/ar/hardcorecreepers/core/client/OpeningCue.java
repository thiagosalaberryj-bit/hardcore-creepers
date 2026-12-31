package ar.hardcorecreepers.core.client;

/** A frame or a server update can cross the cue. Never replay it on a late join. */
public final class OpeningCue {
    private final float at;
    private boolean armed;

    public OpeningCue(float at) {
        this.at = at;
    }

    /** Compress the 16-second horizon animation to fit shorter warnings. */
    public static float horizonTime(float ticks, int warningSeconds) {
        return ticks * .05f * Math.max(1f, 16f / warningSeconds);
    }

    public void start(float elapsed) {
        armed = elapsed <= at;
    }

    public boolean due(float elapsed) {
        if (!armed || elapsed < at) return false;
        armed = false;
        return true;
    }
}
