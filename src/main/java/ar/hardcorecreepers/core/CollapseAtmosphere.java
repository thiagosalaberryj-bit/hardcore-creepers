package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.GasMist;
import ar.hardcorecreepers.core.client.EventMusic;
import ar.hardcorecreepers.core.client.EventTitle;
import ar.hardcorecreepers.core.client.PhaseClock;
import ar.hardcorecreepers.core.client.HorizonEffects;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Vector3f;
import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

/** The server supplies whole seconds. Interpolate locally, including after a late join. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class CollapseAtmosphere {
    static final CollapseSky sky=new CollapseSky();
    static ShaderInstance shader;
    private static ClientLevel world;
    private static long sync;
    private static float age,duration,strength;
    private static int warning;
    private static float lastPulse=-100,lastCue=-100;
    // The warning can finish early under lag. Only the actual wave starts the impact.
    private static final int PULSE_LEAD=2;
    private static net.minecraft.client.resources.sounds.SoundInstance pulseSound;
    private static net.minecraft.client.resources.sounds.SoundInstance opening;
    public static boolean coversClouds() { return active() && strength>.45f; }

    @SubscribeEvent public static void register(RegisterShadersEvent e) throws IOException {
        e.registerShader(new ShaderInstance(e.getResourceProvider(),ResourceLocation.parse("hc5core:collapse_sky"),
            DefaultVertexFormat.POSITION),s -> shader=s);
    }

    public static void receive(int state,Vec3 clock) {
        var level=Minecraft.getInstance().level;
        if(state==0 || level==null || level.dimension()!=Level.OVERWORLD) {
            EventMusic.collapse(-1,0);
            PhaseClock.clear(WorldEvent.COLLAPSE);
            lastPulse=lastCue=-100;
            if(world!=null) ar.hardcorecreepers.core.client.HorizonEffects.clear();
            if(opening!=null) Minecraft.getInstance().getSoundManager().stop(opening);
            if(pulseSound!=null) Minecraft.getInstance().getSoundManager().stop(pulseSound);
            pulseSound=null;
            opening=null;
            world=null;
            strength=0;
            return;
        }
        // Time the existing thunder and rift effects to the actual opening.
        float seconds=(float)(clock.x+clock.y);
        var mc=Minecraft.getInstance();
        PhaseClock.collapse((int)clock.x,(int)clock.y,(int)clock.z);
        if(clock.x<0 && (world!=level || seconds==0)) {
            EventTitle.show(Component.translatable("hc5core.events.collapseOmen").withStyle(net.minecraft.ChatFormatting.AQUA),
                Component.translatable("hc5core.events.evacuate"), 8, 65, 15);
            if(mc.player!=null) mc.player.playNotifySound(EternalStorm.ROLL,net.minecraft.sounds.SoundSource.WEATHER,.95f,.68f);
        }
        EventMusic.collapse((int)seconds,(int)clock.z);
        if(clock.x>=0 && PulseIsland.due((int)clock.z) && seconds!=lastPulse && mc.player!=null) {
            lastPulse=seconds;
            HorizonEffects.pulse(level,false,false);
            pulseAudio(mc,"pulse");
            EventMusic.collapseImpact();
        }
        if(clock.x>=-PULSE_LEAD && PulseIsland.due((int)clock.z-PULSE_LEAD) && seconds!=lastCue && mc.player!=null) {
            lastCue=seconds;
            pulseAudio(mc,"pulse_lead");
        }
        if(seconds==3 || seconds==10) {
            var p=Minecraft.getInstance().player;
            if(p!=null) level.playLocalSound(p.getX(),p.getY()+6,p.getZ(),EternalStorm.ROLL,net.minecraft.sounds.SoundSource.WEATHER,.86f,.87f,false);
        }
        world=level;
        sync=level.getGameTime();
        age=seconds;
        warning=(int)clock.y;
        duration=Math.max(1,age+(float)clock.z);
    }

    private static void pulseAudio(Minecraft mc,String cue) {
        var sounds=mc.getSoundManager();
        if(pulseSound!=null) sounds.stop(pulseSound);
        pulseSound=net.minecraft.client.resources.sounds.SimpleSoundInstance.forAmbientAddition(
            net.minecraft.sounds.SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:event.collapse."+cue)));
        sounds.play(pulseSound);
    }

    public static boolean active() {
        return world!=null && world==Minecraft.getInstance().level && world.getGameTime()-sync<60;
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { receive(0,Vec3.ZERO); }

    @SubscribeEvent public static void prepare(RenderFrameEvent.Pre e) {
        if(!active()) {
            if(world!=null) receive(0,Vec3.ZERO);
            return;
        }
        float t=Math.clamp(age+(world.getGameTime()-sync+e.getPartialTick().getGameTimeDeltaPartialTick(false))/20f,0,duration);
        // Use the same fractional world clock as the fracture shader. The sound
        // manager's delayed queue can advance in bursts while loading the sky.
        if(opening==null && t>=CollapseSky.RIFT_DELAY_TICKS/20f && t<4f) {
            opening=net.minecraft.client.resources.sounds.SimpleSoundInstance.forAmbientAddition(
                net.minecraft.sounds.SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:event.collapse.rift")));
            Minecraft.getInstance().getSoundManager().play(opening);
        }
        strength=EVENTS.collapse.atmosphere()*CollapseSky.ramp(t,0,1.5f)*CollapseSky.ramp(duration-t,0,1.5f);
        boolean soft=EVENTS.softerFlashes.get() || Minecraft.getInstance().options.hideLightningFlash().get();
        sky.night(t,duration,warning,soft,EVENTS.stillSky.get(),strength);
        sky.pulse(t-lastPulse,soft);
    }

    public static Vector3f skylight(Vector3f original) {
        return !active() ? original : new Vector3f(original).lerp(sky.skylight(),strength);
    }

    @SubscribeEvent public static void fog(ViewportEvent.ComputeFogColor e) {
        if(!active() || e.getCamera().getFluidInCamera()!=FogType.NONE) return;
        var color=new Vector3f(e.getRed(),e.getGreen(),e.getBlue()).lerp(sky.horizon(),strength);
        e.setRed(color.x); e.setGreen(color.y); e.setBlue(color.z);
    }

    @SubscribeEvent public static void draw(RenderLevelStageEvent e) {
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_SKY || shader==null || !active() || strength<=0
            || e.getCamera().getFluidInCamera()!=FogType.NONE || GasMist.hidesSky(e.getCamera())
            || Minecraft.getInstance().player==null
            || Minecraft.getInstance().player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)
            || Minecraft.getInstance().player.hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS)) return;
        sky.draw(shader,e.getModelViewMatrix());
    }
}
