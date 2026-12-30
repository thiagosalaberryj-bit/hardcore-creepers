package ar.hardcorecreepers.core.client;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import ar.hardcorecreepers.core.Visitors;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;

/** Local misdirection only. The bright spiral at an actual crossing comes from the server. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class Haunting {
    private static int ttl, age, next, beat, scene, gaze;
    private static float strength;
    private static Vec3 focus, shade, sideways;

    public static float intensity() { return strength>0 ? strength * EVENTS.visitors.atmosphere() : 0; }

    static void receive(int seconds) {
        if (seconds<=0) { ttl=0; shade=focus=null; return; }
        if (ttl==0) { age=scene=0; next=32; }
        ttl=50;
        if (EVENTS.timers.get()) Minecraft.getInstance().player.displayClientMessage(Component.translatable("hc5core.events.visitorsClock",
            seconds/60,(seconds%60<10 ? "0" : "")+seconds%60),true);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { reset(); }
    private static void reset() { ttl=0; strength=0; shade=focus=null; }

    private static void sound(ClientLevel level,Vec3 pos,SoundEvent sound,float volume,float pitch) {
        level.playLocalSound(pos.x,pos.y,pos.z,sound,SoundSource.HOSTILE,volume * EVENTS.visitors.ambient(),pitch,false);
    }

    // Find an exterior sightline from an actual window. Never draw a silhouette inside the room.
    private static Vec3 exterior(ClientLevel level,Vec3 eye,Vec3 front) {
        var p=Minecraft.getInstance().player;
        for (int i=0;i<13;i++) {
            Vec3 dir=front.yRot((i%2==0 ? -1:1)*((i+1)/2)*.28f);
            var ray=level.clip(new ClipContext(eye,eye.add(dir.scale(12)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            if (ray.getType()!=HitResult.Type.MISS && !Visitors.passable(level.getBlockState(ray.getBlockPos()))) continue;
            double distance=ray.getType()==HitResult.Type.MISS ? 7 : ray.getLocation().distanceTo(eye)+3;
            var pos=BlockPos.containing(eye.add(dir.scale(distance)));
            if (!level.hasChunkAt(pos) || !level.canSeeSky(pos) || !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.below())) continue;
            return Vec3.atCenterOf(pos);
        }
        return null;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        if (ttl<=0 && strength<=0) return;
        var mc=Minecraft.getInstance();
        var p=mc.player;
        var l=mc.level;
        if (p==null || l==null || !p.isAlive() || l.dimension()!=net.minecraft.world.level.Level.OVERWORLD) { reset(); return; }
        if (mc.isPaused()) return;
        strength=Math.clamp(strength+(ttl>0 ? .024f : -.04f),0,1);
        if (ttl<=0 || --ttl==0) { shade=focus=null; return; }
        var r=l.random;
        var eye=p.getEyePosition();
        var front=p.getLookAngle().multiply(1,0,1).normalize();
        age++;
        // A few fires persist for several seconds, shifting around the perimeter in waves.
        if (age%4==0 && EVENTS.visitors.emit(r)) {
            for (int i=0;i<7;i++) {
                double angle=i*2.4+Math.floor((age+i*23)/155d)*1.27;
                var col=BlockPos.containing(eye.add(Math.sin(angle)*(8+i),0,Math.cos(angle)*(8+i)));
                if (!l.hasChunkAt(col) || !l.canSeeSky(col) || !l.isEmptyBlock(col)) continue;
                double at=col.getY()-.25+.27*Math.cos(age*.042+i);
                l.addParticle(ParticleTypes.SOUL_FIRE_FLAME,col.getX()+.5,at,col.getZ()+.5,0,.011,0);
                if (age%12==0) l.addParticle(ParticleTypes.SCULK_SOUL,col.getX()+.5,at,col.getZ()+.5,0,.015,0);
            }
        }
        if (age%3==0 && EVENTS.visitors.emit(r)) {
            double a=r.nextDouble()*Math.TAU, d=6+r.nextDouble()*11;
            var col=BlockPos.containing(eye.add(Math.cos(a)*d,0,Math.sin(a)*d));
            if (l.hasChunkAt(col) && l.canSeeSky(col) && l.isEmptyBlock(col)) {
                double y=col.getY()+.14+.52*Math.sin(age*.05+d);
                l.addParticle(ParticleTypes.SOUL_FIRE_FLAME,col.getX()+.5,y,col.getZ()+.5,0,.005,0);
                l.addParticle(ParticleTypes.GLOW,col.getX()+.5,y+.35,col.getZ()+.5,0,.006,0);
            }
        }
        if (age>=next) {
            scene++;
            beat=0;
            gaze=0;
            shade=null;
            sideways=new Vec3(front.z,0,-front.x);
            focus=exterior(l,eye,front);
            if (focus==null) focus=eye.subtract(front.scale(5)).add(sideways.scale(2));
            else if (scene%3!=0) shade=focus.add(0,.10,0);
            next=age+132+r.nextInt(85);
        }
        if (focus==null) return;
        beat++;
        if (beat==1 || beat==12 || beat==26)
            sound(l,focus.add(sideways.scale((beat-12)*.14)),SoundEvents.GRAVEL_STEP,.75f,.56f+r.nextFloat()*.17f);
        if (beat==36) sound(l,focus,SoundEvents.SOUL_ESCAPE.value(),.55f,.54f);
        if (beat==62 && scene%3==0) sound(l,focus,SoundEvents.WOODEN_DOOR_OPEN,.47f,.58f);
        if (beat==82 && scene%2==0) sound(l,eye.subtract(front.scale(2)),SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value(),.29f,.8f);
        if (!EVENTS.silhouettes.get()) shade = null;
        if (shade==null || beat<25) return;
        if (beat>43 && p.getLookAngle().dot(shade.subtract(eye).normalize())>.974) gaze++;
        if (gaze>=12 || beat>81) {
            if (EVENTS.visitors.emit(r)) l.addParticle(ParticleTypes.SOUL,shade.x,shade.y,shade.z,0,.035,0);
            shade=null;
            return;
        }
        shade=shade.add(sideways.scale(.006));
        if (beat%3==0 && EVENTS.visitors.emit(r)) l.addParticle(ParticleTypes.SOUL_FIRE_FLAME,shade.x,shade.y-1.2,shade.z,0,.012,0);
    }

    @SubscribeEvent public static void fog(ViewportEvent.RenderFog e) {
        if (intensity()<=0 || e.getCamera().getFluidInCamera()!=FogType.NONE || e.getMode()!=FogRenderer.FogMode.FOG_TERRAIN) return;
        float far=e.getFarPlaneDistance(), near=e.getNearPlaneDistance();
        e.setNearPlaneDistance(Mth.lerp(intensity(),near,Math.min(near,5)));
        e.setFarPlaneDistance(Mth.lerp(intensity(),far,Math.min(far,38)));
        e.setCanceled(true);
    }
    @SubscribeEvent public static void tint(ViewportEvent.ComputeFogColor e) {
        if (intensity()<=0 || e.getCamera().getFluidInCamera()!=FogType.NONE) return;
        e.setRed(Mth.lerp(intensity(),e.getRed(),.035f));
        e.setGreen(Mth.lerp(intensity(),e.getGreen(),.14f));
        e.setBlue(Mth.lerp(intensity(),e.getBlue(),.235f));
    }

    // Thin, torn silhouette in world space. The normal depth test hides it behind walls.
    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if (event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES || shade==null || beat<25) return;
        var camera=event.getCamera();
        var rel=shade.subtract(camera.getPosition());
        if (rel.lengthSqr()<4 || camera.getFluidInCamera()!=FogType.NONE) return;
        // At AFTER_PARTICLES the camera rotation is already on RenderSystem's view stack.
        var m=new Matrix4f().translate((float)rel.x,(float)rel.y,(float)rel.z)
            .rotateY((float)Math.atan2(rel.x,rel.z));
        int alpha=(int)(strength*Math.min(1,(beat-24)/10f)*235);
        var old=RenderSystem.getShader();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        try {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            int black=alpha<<24 | 0x020914;
            for (int layer=4;layer>0;layer--) {
                float d=.30f+layer*.075f;
                rect(b,m,-d,-.85f,d,d,0x112b98bd);
            }
            rect(b,m,-.32f,-.26f,.32f,.38f,black);
            rect(b,m,-.41f,-.84f,.41f,-.26f,black);
            for (int i=-4;i<4;i++) rect(b,m,i*.10f,-1.36f+.12f*Mth.sin(i*7+beat*.1f),(i+1)*.10f,-.84f,black);
            if (beat>33) for (int side : new int[]{-1,1}) {
                float x=.15f*side;
                rect(b,m,x-.105f,.005f,x+.105f,.155f,0x672ae5ff);
                rect(b,m,x-.065f,.045f,x+.065f,.115f,0xffb0ffff);
            }
            BufferUploader.drawWithShader(b.buildOrThrow());
        } finally {
            RenderSystem.setShader(()->old);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }
    private static void rect(BufferBuilder b,Matrix4f m,float x,float y,float u,float v,int color) {
        b.addVertex(m,x,y,0).setColor(color);
        b.addVertex(m,x,v,0).setColor(color);
        b.addVertex(m,u,v,0).setColor(color);
        b.addVertex(m,u,y,0).setColor(color);
    }
}
