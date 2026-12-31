package ar.hardcorecreepers.core.client;

import org.joml.Matrix4f;

/** Minecraft already applies walking and hurt motion in the shared projection. */
public final class EventSkyView {
    private EventSkyView() {}

    public static Matrix4f rotation(Matrix4f view) {
        return new Matrix4f(view).setTranslation(0,0,0);
    }
}
