package ar.hardcorecreepers.core.client;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import ar.hardcorecreepers.core.Wind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

@EventBusSubscriber(modid="hc5core", value=Dist.CLIENT)
public final class DepthsVisuals {
    private static ClientLevel world;
    private static int ttl, age, darkness, gaze;
    private static Vec3 eyes;

    static void receive(int kind, int value) {
        var mc = Minecraft.getInstance();
        if (world != mc.level) clear();
        world = mc.level;
        if (kind == Wind.DEPTHS) {
            if (value <= 0) { clear(); return; }
            ttl = 46;
            if (EVENTS.timers.get()) mc.player.displayClientMessage(Component.translatable("hc5core.events.depthsClock",value/60,
                (value%60<10 ? "0" : "")+value%60), true);
        } else if (kind == Wind.BLACKOUT) {
            if (darkness <= 0) darkness = value;
        }
    }

    private static void clear() {
        DepthsAudio.clear();
        world = null;
        ttl = age = darkness = gaze = 0;
        eyes = null;
    }

    private static boolean clearLine(Entity observer, Vec3 from, Vec3 to) {
        return observer.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,observer)).getType() == HitResult.Type.MISS;
    }

    public static float light() {
        if (ttl == 0) return 1;
        float flicker = EVENTS.softerFlashes.get() ? .89f : .89f + .05f*Mth.sin(age*.14f) + .05f*Mth.sin(age*.49f);
        float dip = EVENTS.softerFlashes.get() ? .35f : .79f;
        float dimmed = flicker * (1 - dip * Math.clamp(Math.min(80-darkness,darkness)/10f,0f,1f));
        return Mth.lerp(EVENTS.depths.atmosphere(), 1f, dimmed);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { clear(); }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (mc.isPaused()) return;
        if (world == null) return;
        if (world!=mc.level || p==null || !p.isAlive() || --ttl<=0 || world.canSeeSky(p.blockPosition())) {
            clear();
            return;
        }
        ++age;
        if (darkness>0) --darkness;
        var r = world.random;
        var eye = p.getEyePosition();
        var forward = p.getLookAngle();
        var side = new Vec3(forward.z,0,-forward.x).normalize();
        if (age%2 == 0 && EVENTS.depths.emit(r)) {
            var dust=eye.add(r.nextDouble()*14-7,r.nextDouble()*5-2,r.nextDouble()*14-7);
            world.addParticle(age%12==0 ? ParticleTypes.GLOW : ParticleTypes.WHITE_ASH,
                dust.x,dust.y,dust.z,0,-.005,0);
        }
        DepthsAudio.tick(mc,age,darkness>0);
        if (!EVENTS.caveEyes.get()) { eyes = null; return; }
        if (age%153==55) {
            var point=eye.add(forward.scale(7)).add(side.scale(r.nextBoolean()?4:-4));
            if (clearLine(p,eye,point)) { eyes=point; gaze=age+42; }
        }
        if (eyes != null) {
            if (age>gaze || forward.dot(eyes.subtract(eye).normalize())>.974 || !clearLine(p,eye,eyes)) eyes=null;
            else if (age%5==0) for (int i : new int[]{-1,1}) {
                var at=eyes.add(side.scale(i*.15));
                world.addParticle(ParticleTypes.GLOW,at.x,at.y,at.z,0,0,0);
            }
        }
    }

    private static boolean visible(ViewportEvent e) {
        var p=Minecraft.getInstance().player;
        return ttl>0 && EVENTS.depths.atmosphere()>0 && p!=null && e.getCamera().getFluidInCamera()==FogType.NONE
            && !p.hasEffect(MobEffects.BLINDNESS) && !p.hasEffect(MobEffects.DARKNESS);
    }

    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e) {
        if (!visible(e) || e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN) return;
        e.setNearPlaneDistance(Mth.lerp(EVENTS.depths.atmosphere(),e.getNearPlaneDistance(),Math.min(3,e.getNearPlaneDistance())));
        e.setFarPlaneDistance(Mth.lerp(EVENTS.depths.atmosphere(),e.getFarPlaneDistance(),Math.min(22+light()*14,e.getFarPlaneDistance())));
        e.setCanceled(true);
    }

    @SubscribeEvent public static void tint(ViewportEvent.ComputeFogColor e) {
        if (!visible(e)) return;
        float glow=.46f+.54f*light();
        e.setRed(Mth.lerp(EVENTS.depths.atmosphere(),e.getRed(),.035f*glow));
        e.setGreen(Mth.lerp(EVENTS.depths.atmosphere(),e.getGreen(),.134f*glow));
        e.setBlue(Mth.lerp(EVENTS.depths.atmosphere(),e.getBlue(),.175f*glow));
    }
}
