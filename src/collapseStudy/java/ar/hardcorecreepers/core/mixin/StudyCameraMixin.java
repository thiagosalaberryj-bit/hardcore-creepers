package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.CollapseStudy;
import ar.hardcorecreepers.core.VortexLab;
import ar.hardcorecreepers.core.DuskLab;
import ar.hardcorecreepers.core.SeismicLab;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class StudyCameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(double x,double y,double z);
    @Shadow protected abstract void setRotation(float yaw,float pitch);

    @Inject(method="setup",at=@At("RETURN"))
    private void hc5$overhead(CallbackInfo ci) {
        float travel=CollapseStudy.travel();
        if(travel>=0) {
            detached=true;
            setPosition(-23.5+48*travel,-32,.5);
            setRotation(32,-32);
            return;
        }
        if(SeismicLab.recording()) {
            detached=true;
            var eye=SeismicLab.camera();
            setPosition(eye.x,eye.y,eye.z);
            setRotation(SeismicLab.yaw(),SeismicLab.pitch());
            return;
        }
        if(DuskLab.recording()) {
            detached=true;
            var eye=DuskLab.camera();
            setPosition(eye.x,eye.y,eye.z);
            setRotation(0,DuskLab.pitch());
            return;
        }
        if(!VortexLab.recording()) return;
        detached=true;
        setPosition(.5,VortexLab.height(),.5);
        setRotation(0,90);
    }
}
