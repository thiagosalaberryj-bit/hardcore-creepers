package ar.hardcorecreepers.core.client;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid="hc5core", value=Dist.CLIENT)
public final class ForestVisuals {
    private static int ttl;
    private static float strength;

    static void receive(int seconds) {
        ttl = seconds > 0 ? 50 : 0;
        if (ttl > 0 && EVENTS.timers.get()) Minecraft.getInstance().player.displayClientMessage(
            Component.translatable("hc5core.events.forestClock", seconds/60, (seconds%60<10 ? "0" : "")+seconds%60),true);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ttl = 0;
        strength = 0;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        var level = mc.level;
        if (p == null || level == null || !p.isAlive() || level.dimension()!=Level.OVERWORLD) {
            ttl=0;
            strength=0;
            return;
        }
        if (mc.isPaused() || ttl==0 && strength==0) return;
        strength = Math.clamp(strength+(ttl>0 ? .025f : -.045f),0f,1f);
        if (ttl==0) return;
        ttl--;
        var r = level.random;
        int attempts = switch(mc.options.particles().get()) {
            case ALL -> 3;
            case DECREASED -> 1;
            case MINIMAL -> 0;
        };
        for (int i=0; i<attempts; i++) {
            var spot = p.blockPosition().offset(r.nextInt(29)-14,0,r.nextInt(29)-14);
            if (!level.hasChunkAt(spot)) continue;
            for (int y=2; y<=11; y++) {
                var branch = spot.above(y);
                var state = level.getBlockState(branch);
                if (state.isAir()) continue;
                if (state.is(BlockTags.LEAVES)) {
                    var leaf = !EVENTS.forest.emit(r) ? null : mc.particleEngine.createParticle(ParticleTypes.CHERRY_LEAVES,
                        branch.getX()+r.nextDouble(),branch.getY()-.15,branch.getZ()+r.nextDouble(),0,0,0);
                    if (leaf != null) leaf.setColor(.8f,.9f,.24f);
                    if (r.nextInt(160)==0) level.playLocalSound(branch,SoundEvents.AZALEA_LEAVES_STEP,
                        SoundSource.AMBIENT,.65f*EVENTS.forest.ambient(),.65f+r.nextFloat()*.35f,false);
                }
                break;
            }
        }
        if (attempts>0 && r.nextBoolean() && EVENTS.forest.emit(r)) level.addParticle(ParticleTypes.GLOW, p.getX()+r.nextGaussian()*6,
            p.getY()+r.nextDouble()*3,p.getZ()+r.nextGaussian()*6,0,0,0);
    }

    private static boolean visible(ViewportEvent e) {
        return strength>0 && EVENTS.forest.atmosphere()>0 && e.getCamera().getFluidInCamera()==FogType.NONE
            && e.getCamera().getEntity() instanceof LivingEntity living
            && !living.hasEffect(MobEffects.BLINDNESS) && !living.hasEffect(MobEffects.DARKNESS);
    }

    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e) {
        if (!visible(e) || e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN) return;
        e.setNearPlaneDistance(Mth.lerp(strength * EVENTS.forest.atmosphere(),e.getNearPlaneDistance(),Math.min(6,e.getNearPlaneDistance())));
        e.setFarPlaneDistance(Mth.lerp(strength * EVENTS.forest.atmosphere(),e.getFarPlaneDistance(),Math.min(47,e.getFarPlaneDistance())));
        e.setCanceled(true);
    }

    @SubscribeEvent public static void tint(ViewportEvent.ComputeFogColor e) {
        if (!visible(e)) return;
        e.setRed(e.getRed()*(1-.58f*strength*EVENTS.forest.atmosphere()));
        e.setGreen(e.getGreen()*(1-.39f*strength*EVENTS.forest.atmosphere()));
        e.setBlue(e.getBlue()*(1-.48f*strength*EVENTS.forest.atmosphere()));
    }

    private ForestVisuals() {}
}
