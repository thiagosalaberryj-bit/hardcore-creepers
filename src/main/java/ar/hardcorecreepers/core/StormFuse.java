package ar.hardcorecreepers.core;

/** Per-Tempest state. The configured Fuse stays unchanged in the entity's NBT. */
public final class StormFuse {
    private int activations;
    private int idle;
    private int limit;
    private int nextStrike;
    private boolean lit;

    public boolean lit() { return lit; }
    public int limit() { return limit; }

    /** Return the progress to use for vanilla swelling, in ticks. */
    public int start(int base, int progress) {
        lit = true;
        idle = 0;
        int previous = limit;
        limit = Math.max(Math.min(40, base), base - 10 * activations);
        activations = Math.min(4, activations + 1);
        // Don't deduct the penalty twice from a fuse that was already partway through.
        // Keep the last half-second readable even after a last-instant interruption.
        int retained = Math.max(0, progress - Math.max(0, previous - limit));
        nextStrike = Math.min(retained, Math.max(0, limit - 10));
        return nextStrike;
    }

    public void unlit(boolean pursuing) {
        lit = false;
        if (pursuing) idle = 0;
        else if (idle < 100 && ++idle == 100) {
            activations = 0;
            limit = 0;
        }
    }

    public boolean strike(int progress) {
        if (progress < nextStrike) return false;
        int left = limit - progress;
        // Real time remaining drives the rhythm, including on the very first tick of a restart.
        int gap = left > 60 ? 10 : left > 42 ? 6 : left > 22 ? 4 : 2;
        nextStrike = progress + gap;
        return true;
    }
}
