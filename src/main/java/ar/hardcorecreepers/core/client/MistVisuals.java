package ar.hardcorecreepers.core.client;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Pale, low drifts. Only the saturated, bubbling Corruptor clouds are hazardous. */
@EventBusSubscriber(modid="hc5core", value=Dist.CLIENT)
public final class MistVisuals {
    private static int ttl;
    private static float strength;

    static boolean active() { return ttl>0; }

    public static float intensity() {
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        return strength>0 && camera.getFluidInCamera()==FogType.NONE
            && camera.getEntity() instanceof LivingEntity p && !p.hasEffect(MobEffects.BLINDNESS)
            && !p.hasEffect(MobEffects.DARKNESS) ? strength * EVENTS.mist.atmosphere() : 0;
    }

    static void receive(int seconds) {
        ttl = seconds > 0 ? 50 : 0;
        if (ttl > 0 && EVENTS.timers.get()) Minecraft.getInstance().player.displayClientMessage(
            Component.translatable("hc5core.events.mistClock",seconds/60,(seconds%60<10 ? "0" : "")+seconds%60),true);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { ttl=0; strength=0; }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        var level = mc.level;
        if (p==null || level==null || !p.isAlive() || level.dimension()!=Level.OVERWORLD) {
            ttl=0;
            strength=0;
            return;
        }
        if (mc.isPaused() || ttl==0 && strength==0) return;
        strength = Math.clamp(strength+(ttl>0 ? .025f : -.05f),0f,1f);
        if (ttl==0) return;
        ttl--;
        if (WindVisuals.cloudSprites==null) return;
        int count = switch(mc.options.particles().get()) {
            case ALL -> 5;
            case DECREASED -> 2;
            case MINIMAL -> 0;
        };
        var r=level.random;
        for(int i=0;i<count;i++) {
            if (!EVENTS.mist.emit(r)) continue;
            var col=p.blockPosition().offset(r.nextInt(45)-22,0,r.nextInt(45)-22);
            if (!level.hasChunkAt(col)) continue;
            var floor=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,col);
            if (Math.abs(floor.getY()-p.getY())>5 || !level.isEmptyBlock(floor)) continue;
            double x=floor.getX()+r.nextDouble(), z=floor.getZ()+r.nextDouble();
            boolean water=!level.getFluidState(floor.below()).isEmpty();
            mc.particleEngine.add(new Drift(level,x,floor.getY()+r.nextDouble()*.46,z,water));
            if (water && r.nextInt(5)==0)
                level.addParticle(ParticleTypes.GLOW,x,floor.getY()+.22,z,.003,.012,.002);
        }
    }

    private static final class Drift extends TextureSheetParticle {
        Drift(ClientLevel level,double x,double y,double z,boolean water) {
            super(level,x,y,z);
            lifetime=45+random.nextInt(40);
            quadSize=.85f+random.nextFloat()*.86f;
            setSprite(WindVisuals.cloudSprites.get(1,2));
            if (water) setColor(.54f,.91f,.84f);
            else setColor(.77f,.59f,.95f);
            setAlpha(0);
            hasPhysics=false;
        }
        @Override public void tick() {
            if (++age>=lifetime || strength<=0) { remove(); return; }
            xo=x; yo=y; zo=z;
            setPos(x+.024,y+.002,z+.008);
            setAlpha(.24f*strength*Mth.sin((float)Math.PI*age/lifetime));
        }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    private static boolean visible(ViewportEvent e) {
        return strength>0 && EVENTS.mist.atmosphere()>0 && e.getCamera().getFluidInCamera()==FogType.NONE
            && e.getCamera().getEntity() instanceof LivingEntity p
            && !p.hasEffect(MobEffects.BLINDNESS) && !p.hasEffect(MobEffects.DARKNESS);
    }

    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e) {
        if (!visible(e) || e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN) return;
        e.setNearPlaneDistance(Mth.lerp(strength * EVENTS.mist.atmosphere(),e.getNearPlaneDistance(),Math.min(4,e.getNearPlaneDistance())));
        e.setFarPlaneDistance(Mth.lerp(strength * EVENTS.mist.atmosphere(),e.getFarPlaneDistance(),Math.min(34,e.getFarPlaneDistance())));
        e.setCanceled(true);
    }

    @SubscribeEvent public static void tint(ViewportEvent.ComputeFogColor e) {
        if (!visible(e)) return;
        float light=Mth.clamp((e.getRed()+e.getGreen()+e.getBlue())/3,.28f,.77f);
        e.setRed(Mth.lerp(strength * EVENTS.mist.atmosphere(),e.getRed(),light*.37f));
        e.setGreen(Mth.lerp(strength * EVENTS.mist.atmosphere(),e.getGreen(),light*.23f));
        e.setBlue(Mth.lerp(strength * EVENTS.mist.atmosphere(),e.getBlue(),light*.54f));
    }
}
