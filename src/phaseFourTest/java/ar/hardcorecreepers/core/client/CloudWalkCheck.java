package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.CollapseAtmosphere;
import ar.hardcorecreepers.core.Wind;
import ar.hardcorecreepers.core.WorldEvent;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Compare projected sky landmarks against an unbobbed camera at the actual sprint FOV. */
@EventBusSubscriber(modid="hc5core", value=Dist.CLIENT)
public final class CloudWalkCheck {
    private static int walk,run,disabled;
    private static double original,corrected;
    private static final WorldEvent[] SKIES={WorldEvent.SAND, WorldEvent.MIST, WorldEvent.VISITORS,
        WorldEvent.HORIZON, WorldEvent.COLLAPSE, WorldEvent.STORM};
    private static WorldEvent active=WorldEvent.STORM;

    public static void cycle(Minecraft mc,MinecraftServer server,int tick,int x) {
        int step=tick%140, index=tick/140;
        if(index>=SKIES.length) {
            System.out.println("EVENT SKIES PASS");
            mc.stop();
            return;
        }
        if(step==0) {
            active=SKIES[index];
            original=corrected=0;
            walk=run=disabled=0;
            server.execute(()->server.overworld().players().getFirst().connection.teleport(
                x+.5,server.overworld().getMinBuildHeight()+4,.5,0,-27));
        }
        if(step%20==0) {
            switch(active) {
                case SAND -> WindVisuals.receive(Wind.WEATHER,90,Vec3.ZERO);
                case MIST -> MistVisuals.receive(90);
                case VISITORS -> Haunting.receive(90);
                case STORM -> StormSky.receive(3,300,60,300);
                case HORIZON -> HorizonSky.receive(2,new Vec3(90,180,390));
                case COLLAPSE -> CollapseAtmosphere.receive(1,new Vec3(240,30,360));
                default -> throw new AssertionError(active);
            }
        }
        mc.player.setYRot(0);
        mc.player.setXRot(-27);
        mc.options.keyUp.setDown(step>=48 && step<116);
        mc.options.keySprint.setDown(step>=80 && step<116);
        if(step==102) net.minecraft.client.Screenshot.grab(mc.gameDirectory,
            "pasos-"+active.id()+".png",mc.getMainRenderTarget(),msg->{});
        if(step==118) mc.options.bobView().set(false);
        if(step==139) {
            mc.options.bobView().set(true);
            verify();
            switch(active) {
                case SAND -> WindVisuals.receive(Wind.WEATHER,0,Vec3.ZERO);
                case MIST -> MistVisuals.receive(0);
                case VISITORS -> Haunting.receive(0);
                case HORIZON -> HorizonSky.reset();
                case COLLAPSE -> CollapseAtmosphere.receive(0,Vec3.ZERO);
                default -> {}
            }
        }
    }

    private static boolean visible() {
        return switch(active) {
            case SAND -> WindVisuals.intensity()>0;
            case MIST -> MistVisuals.intensity()>0;
            case VISITORS -> Haunting.intensity()>0;
            case STORM -> StormSky.strength()>0;
            case HORIZON -> HorizonSky.opacity()>0 && HorizonSky.opening()>13;
            case COLLAPSE -> CollapseAtmosphere.coversClouds();
            default -> false;
        };
    }

    @SubscribeEvent public static void sample(RenderLevelStageEvent e) {
        if(!Boolean.getBoolean("hc5core.cloudWalk") || e.getStage()!=RenderLevelStageEvent.Stage.AFTER_SKY
            || !visible()) return;
        var mc=Minecraft.getInstance();
        var view=new Matrix4f(e.getModelViewMatrix());
        var stable=EventSkyView.stable(e.getModelViewMatrix(),e.getCamera());
        if(!view.equals(e.getModelViewMatrix())) throw new AssertionError("Modified world view");
        if(!mc.options.bobView().get()) {
            if(!view.equals(stable)) throw new AssertionError("Changed disabled view bob");
            disabled++;
            return;
        }
        if(mc.player.getDeltaMovement().horizontalDistance()<.04) return;
        if(mc.player.isSprinting()) run++; else walk++;
        var projection=new Matrix4f(RenderSystem.getProjectionMatrix());
        float sx=new Vector3f(projection.m00(),projection.m10(),projection.m20()).length();
        float sy=new Vector3f(projection.m01(),projection.m11(),projection.m21()).length();
        var after=new Matrix4f(projection).mul(stable).mul(view.invert());
        for(float x:new float[]{-10,0,10}) {
            var expected=new Vector3f(x*sx/16,6*sy/16,0);
            original=Math.max(original,error(mc,projection,expected,x));
            corrected=Math.max(corrected,error(mc,after,expected,x));
        }
    }

    private static double error(Minecraft mc,Matrix4f m,Vector3f expected,float x) {
        var p=m.transformProject(new Vector3f(x,6,-16));
        return Math.hypot((p.x-expected.x)*mc.getWindow().getWidth()/2,
            (p.y-expected.y)*mc.getWindow().getHeight()/2);
    }

    public static void verify() {
        System.out.println("CLOUD WALK "+active+" walking="+walk+" sprinting="+run+" disabled="+disabled+
            " peak pixels before="+original+" after="+corrected);
        if(walk<5 || run<5 || disabled<2 || original<1 || corrected>.01)
            throw new AssertionError("Incomplete walk or unstable projection");
    }
}
