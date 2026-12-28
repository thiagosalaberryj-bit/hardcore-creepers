package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.mixin.StormViewInvoker;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;

/** Cancel only the step transform inside the projection, leaving the world view untouched. */
public final class EventSkyView {
    private EventSkyView() {}

    static Matrix4f inverseStep(Camera camera) {
        var mc=Minecraft.getInstance();
        if (!mc.options.bobView().get()) return new Matrix4f();
        var step=new PoseStack();
        ((StormViewInvoker)mc.gameRenderer).hc5$stepTransform(step,camera.getPartialTickTime());
        return step.last().pose().invert();
    }

    public static Matrix4f stable(Matrix4f view,Camera camera) {
        // Remove world translation before compensation. The inverse step itself
        // includes a translation, shared by the sky, clouds, rifts and bolts.
        return inverseStep(camera).mul(new Matrix4f(view).setTranslation(0,0,0));
    }
}
