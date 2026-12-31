package ar.hardcorecreepers.core.client;

/** The server reports whole seconds. Interpolate between ticks without jumping at each update. */
public final class HorizonClock {
    private float age;
    private float rate = 1;

    public void sync(int elapsedSeconds, boolean newPhase) {
        float expected = elapsedSeconds * 20f;
        float error = expected - age;
        if (newPhase || Math.abs(error) >= 20) {
            age = expected;
            rate = 1;
        } else {
            // Spread small packet timing errors over the next second.
            rate = 1 + Math.clamp(error / 20f, -.15f, .15f);
        }
    }

    public void tick() {
        age += rate;
    }

    public float at(float partial) {
        return age + partial * rate;
    }
}
