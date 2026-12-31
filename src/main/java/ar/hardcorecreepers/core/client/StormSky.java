package ar.hardcorecreepers.core.client;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import ar.hardcorecreepers.core.EternalStorm;
import ar.hardcorecreepers.core.StormRules;
import ar.hardcorecreepers.core.Wind;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.network.chat.Component;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;

/** Wind-driven cloud banks and distant discharges over the landscape.
 * All weather here is local to rendering. No rain timers, fire, redstone or real lightning. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class StormSky {
    private static final ResourceLocation CLOUDS=ResourceLocation.parse("hc5core:textures/environment/supercell.png");
    private static final ResourceLocation COLUMNS=ResourceLocation.parse("hc5core:textures/environment/collapse_clouds.png");
    private static net.minecraft.client.renderer.ShaderInstance overcast;

    @SubscribeEvent public static void register(RegisterShadersEvent e) throws java.io.IOException {
        e.registerShader(new net.minecraft.client.renderer.ShaderInstance(e.getResourceProvider(),
            ResourceLocation.parse("hc5core:storm_cover"),DefaultVertexFormat.POSITION),s -> overcast=s);
    }
    private static final ResourceLocation RAIN_BANK=ResourceLocation.parse("hc5core:textures/environment/rain_bank.png");
    private static final int SIDES=120;
    private static final double[] X=new double[SIDES+1],Y=new double[SIDES+1];
    static {
        for(int i=0;i<=SIDES;i++){
            X[i]=Math.cos(i*Math.TAU/SIDES);
            Y[i]=Math.sin(i*Math.TAU/SIDES);
        }
    }
    private static ClientLevel level;
    private static int phase, remaining, ttl, age, aurora;
    private static float opacity, intensity;
    private static double windTime;
    private static final int[] HORIZON={0x92adbb,0x537c96,0x36758a,0x384a75,0x202843};
    private static final int[] CLOUD_BASE={0xc0d0d6,0x7394a6,0x4aa1af,0x56618d,0x344361};
    private static final int[] ZENITH={0x53677c,0x253953,0x102d40,0x171a3c,0x05091b};
    private static final int[] TINT={0xffffff,0xd4ebff,0x8be4fc,0xadb3fc,0x808bbb};
    private static int boltAge=100,seed;
    private static Vec3 flashOrigin=Vec3.ZERO;
    private enum Kind { CHAIN, GROUND }
    private record Jump(Vec3 a,Vec3 b,long born,Kind kind) {}
    private static final ArrayList<Jump> jumps=new ArrayList<>();
    private record Field(float radius,long end,int duration,boolean collapse) {}
    private record Spark(Vec3 from,Vec3 to) {}
    private static final ArrayList<Spark> sparks=new ArrayList<>();
    private static final DustParticleOptions CHARGED_DUST=
        new DustParticleOptions(new org.joml.Vector3f(.08f,.51f,1f),1.22f);
    private record Zone(long start,int duration) {}
    private static final java.util.Map<Vec3,Zone> zones=new java.util.HashMap<>();
    private static final DustParticleOptions STATIC_DUST=
        new DustParticleOptions(new org.joml.Vector3f(.18f,.74f,1f),.75f);
    private static final java.util.Map<Vec3,Field> patches=new java.util.HashMap<>();
    private static final java.util.Map<Integer,Long> illuminated=new java.util.HashMap<>();
    // A mark owns its position until impact. Simultaneous strikes must not silence one another.
    private static final java.util.Map<Vec3,Warning> warnings=new java.util.HashMap<>();

    private static final class Warning extends AbstractTickableSoundInstance {
        private final int duration;
        private final long expires;
        private int elapsed;

        Warning(Vec3 center,int duration) {
            super(EternalStorm.STATIC,SoundSource.WEATHER,RandomSource.create());
            this.duration=duration;
            expires=level.getGameTime()+duration+20;
            x=center.x;
            y=center.y;
            z=center.z;
            looping=true;
            volume=ar.hardcorecreepers.core.CollapseAtmosphere.active()?.26f:.45f;
        }

        @Override public void tick() {
            float progress=Math.min(1f,++elapsed/(float)duration);
            volume=(.45f+.4f*progress)*(ar.hardcorecreepers.core.CollapseAtmosphere.active()?.58f:1f);
        }

        void silence() {
            stop();
            Minecraft.getInstance().getSoundManager().stop(this);
        }
    }

    static void warning(int duration,Vec3 center) {
        var mc=Minecraft.getInstance();
        if (mc.level!=level) reset(mc.level);
        var old=warnings.remove(center);
        if (old!=null) old.silence();
        if (duration<=0 || level==null || level.dimension()!=Level.OVERWORLD
                || mc.player==null || mc.player.distanceToSqr(center)>24*24) return;
        var sound=new Warning(center,duration);
        warnings.put(center,sound);
        mc.getSoundManager().play(sound);
    }

    private static void clearWarnings() {
        warnings.values().forEach(Warning::silence);
        warnings.clear();
    }

    private static void reset(ClientLevel next) {
        clearWarnings();
        level=next;
        opacity=intensity=0;
        windTime=0;
        age=phase=ttl=aurora=remaining=0;
        boltAge=100;
        jumps.clear();
        sparks.clear();
        zones.clear();
        patches.clear();
        illuminated.clear();
    }

    static void receive(int stage,int left,int stageLeft,int elapsed) {
        var mc=Minecraft.getInstance();
        if(mc.level==null || mc.level.dimension()!=Level.OVERWORLD) return;
        if(mc.level!=level) reset(mc.level);
        EventMusic.phase(ar.hardcorecreepers.core.WorldEvent.STORM,stage,elapsed);
        if(stage<0) {
            PhaseClock.show(ar.hardcorecreepers.core.WorldEvent.STORM,0,5,Component.translatable("hc5core.events.horizonPhase1"),stageLeft,-1);
            if(left==1) conductors(mc);
            return;
        }
        if(stage==0) {
            PhaseClock.clear(ar.hardcorecreepers.core.WorldEvent.STORM);
            clearWarnings();
            if(phase==5 && remaining<=2) aurora=108;
            phase=ttl=0;
            patches.clear();
            illuminated.clear();
            return;
        }
        if(stage!=phase && mc.player!=null) { boltAge=0; seed=stage*323; flashOrigin=mc.player.position(); }
        ttl=46;
        phase=stage;
        remaining=left;
        PhaseClock.show(ar.hardcorecreepers.core.WorldEvent.STORM,stage,5,
            Component.translatable("hc5core.events.phase"+stage),stageLeft,-1);
    }

    private static void conductors(Minecraft mc) {
        if(mc.player==null) return;
        for(var pos:net.minecraft.core.BlockPos.betweenClosed(mc.player.blockPosition().offset(-12,-5,-12),
                mc.player.blockPosition().offset(12,9,12))) {
            var state=level.getBlockState(pos);
            if(!state.is(net.minecraft.world.level.block.Blocks.LIGHTNING_ROD)
                && !(state.hasBlockEntity() && level.getBlockEntity(pos) instanceof ar.hardcorecreepers.core.TrophyEntity t
                  && t.variant()==ar.hardcorecreepers.core.CreeperBlast.Variant.TEMPESTAD)) continue;
            for(int i=0;i<12;i++) level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                pos.getX()+.5,pos.getY()+.92,pos.getZ()+.5,level.random.nextGaussian()*.11,.08,level.random.nextGaussian()*.11);
        }
    }



    // Local horizontal arcs from a charged core. No second hit or warning zone.
    static void burst(Vec3 center,double rotation,int arms,double radius) {
        var world=Minecraft.getInstance().level;
        if(level!=world) reset(world);
        if(world==null) return;
        for(int i=0;i<arms;i++) {
            double a=rotation+i*Math.TAU/arms;
            var end=center.add(Math.cos(a)*radius*.82, i%2==0 ? 4.6 : -1.8, Math.sin(a)*radius*.82);
            jumps.add(new Jump(center,end,world.getGameTime(),Kind.CHAIN));
        }
    }

    static void arc(int id,Vec3 a) {
        var world=Minecraft.getInstance().level;
        if(level!=world) reset(world);
        if(world==null) return;
        if(id<0) {
            warning(0,a);
            jumps.add(new Jump(a,a.add(0,Math.max(104,184-a.y),0),world.getGameTime(),Kind.GROUND));
            return;
        }
        var mob=world.getEntity(id);
        if(mob!=null) {
            var end=mob.getBoundingBox().getCenter();
            jumps.add(new Jump(a,end,world.getGameTime(),Kind.CHAIN));
            for(int i=0;i<12;i++) {
                var at=a.lerp(end,i/12.);
                world.addParticle(ParticleTypes.ELECTRIC_SPARK,at.x,at.y,at.z,0,.012,0);
            }
        }
    }

    static void charge(boolean eyes,int id,Vec3 pos){
        var world=Minecraft.getInstance().level;
        if(world!=level) reset(world);
        if(world==null) return;
        if(eyes) illuminated.put(id,world.getGameTime()+7);
        else patches.put(pos,new Field(Float.intBitsToFloat(id),world.getGameTime()+StormRules.FIELD_TICKS,StormRules.FIELD_TICKS,false));
    }

    static void collapse(boolean zone,int value,Vec3 pos) {
        var world=Minecraft.getInstance().level;
        if(level!=world) reset(world);
        if(world==null || world.dimension()!=Level.OVERWORLD) return;
        if(zone) {
            if(value==0) zones.remove(pos);
            else zones.put(pos,new Zone(world.getGameTime(),value));
            warning(value,pos);
        } else if(value==0) patches.remove(pos);
        else {
            boolean bolt=value==Wind.BOLT_PATCH;
            int duration=bolt?StormRules.FIELD_TICKS:StormRules.COLLAPSE_FIELD_TICKS;
            float radius=bolt?(float)StormRules.ZONE_RADIUS:Float.intBitsToFloat(value);
            patches.put(pos,new Field(radius,world.getGameTime()+duration,duration,true));
        }
    }

    public static float strength() { return opacity > 0 && level==Minecraft.getInstance().level ? opacity * EVENTS.storm.atmosphere() : 0; }
    public static float rain() { return phase==0 ? 0 : opacity*EVENTS.rain()*(.14f+.86f*intensity); }
    public static float daylight() { return .62f-.36f*intensity; }

    // Short, broken trails across actual block surfaces, including the crater.
    // The server sends the field once. Cap the work even when several blasts overlap.
    private static void fieldSparks(Vec3 viewer) {
        var rng=level.random;
        int budget=patches.values().stream().anyMatch(Field::collapse)?224:96;
        for(var entry:patches.entrySet()) {
            Vec3 center=entry.getKey();
            Field field=entry.getValue();
            double radius=StormRules.fieldRadius(field.radius,field.end-level.getGameTime(),field.duration);
            if(viewer.distanceToSqr(center)>(radius+32)*(radius+32)) continue;
            int clusters=field.collapse ? Math.clamp((int)Math.ceil(radius*1.6),6,26)
                                        : Math.clamp((int)Math.ceil(radius*.85),3,20);
            for(int i=0;i<clusters;i++) {
                double angle=rng.nextDouble()*Math.TAU;
                double d=radius*(!field.collapse && i%3==0?.91+.09*rng.nextDouble():Math.sqrt(rng.nextDouble()));
                double x=center.x+Math.cos(angle)*d,z=center.z+Math.sin(angle)*d;
                double heading=rng.nextDouble()*Math.TAU;
                int length=(field.collapse?4:2)+rng.nextInt(3);
                Vec3 previous=null;
                for(int j=0;j<length;j++) {
                    if(--budget<0) return;
                    var top=new Vec3(x,center.y+1.55,z);
                    int visibility=field.collapse?60:32;
                    if(!level.hasChunkAt(BlockPos.containing(top)) || top.distanceToSqr(viewer)>visibility*visibility) break;
                    var floor=level.clip(new ClipContext(top,new Vec3(x,center.y-field.radius-.1,z),
                        ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty()));
                    if(floor.getType()==HitResult.Type.MISS) break;
                    double y=floor.getLocation().y+.06;
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK,x,y,z,
                        .055*Math.cos(heading),.02+rng.nextDouble()*.045,.055*Math.sin(heading));
                    if(field.collapse) {
                        var at=new Vec3(x,y+.035+rng.nextDouble()*.12,z);
                        if(previous!=null && Math.abs(previous.y-at.y)<.4) sparks.add(new Spark(previous,at));
                        previous=at;
                        if(j%3==0) level.addParticle(CHARGED_DUST,true,x,y,z,0,0,0);
                    } else if(j==0) level.addParticle(STATIC_DUST,x,y,z,0,0,0);
                    heading+=rng.nextDouble()*1.8-.9;
                    x+=.24*Math.cos(heading);
                    z+=.24*Math.sin(heading);
                    if(Math.hypot(x-center.x,z-center.z)>radius) break;
                }
            }
        }
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { reset(null); }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        var mc=Minecraft.getInstance();
        if(mc.level!=level) reset(mc.level);
        if(level==null || mc.player==null || mc.isPaused()) return;
        jumps.removeIf(j -> level.getGameTime()-j.born>=9);
        patches.values().removeIf(field -> level.getGameTime()>=field.end);
        zones.entrySet().removeIf(entry->level.getGameTime()>entry.getValue().start+entry.getValue().duration+2);
        if(level.getGameTime()%2==0) {
            sparks.clear();
            if(!patches.isEmpty()) fieldSparks(mc.player.position());
            zones.forEach((pos,zone)->chargeCloud(mc.player.position(),pos,zone));
        }
        illuminated.values().removeIf(t -> level.getGameTime()>=t);
        if(ttl>0 && --ttl==0) {
            phase=0;
            clearWarnings();
        }
        // A teleport out of tracking range can prevent delivery of the impact packet.
        warnings.values().removeIf(sound -> {
            if (level.getGameTime()<=sound.expires) return false;
            sound.silence();
            return true;
        });
        if(aurora>0) aurora--;
        intensity+=Mth.clamp(.2f*phase-intensity,-.006f,.003f);
        opacity=Mth.clamp(opacity+(phase>0?.009f:-.018f),0,1);
        if(opacity==0 && aurora==0) { age=0; windTime=0; return; }
        if (!EVENTS.stillSky.get()) windTime+=windSpeed()/20;
        age++;
        boltAge++;
        if(phase==0) return;
        var p=mc.player;
        if(boltAge>106-17*phase && level.random.nextInt(19)==0) {
            seed=level.random.nextInt();
            flashOrigin=p.position();
            boltAge=0;
        }
        if(boltAge==7) {
            level.playLocalSound(p.getX(),p.getY()+8,p.getZ(),EternalStorm.DISTANT,
                SoundSource.WEATHER,.33f+.055f*phase,1f,false);
        }
        // Vanilla finds splashes around the camera. Under a broad roof no splash is in range.
        if(rain()>0 && age%42==1 && !level.canSeeSky(p.blockPosition()) &&
            level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,p.getBlockX(),p.getBlockZ())-p.getY()<15)
            level.playLocalSound(p.getX(),p.getY()+1,p.getZ(),SoundEvents.WEATHER_RAIN_ABOVE,
                SoundSource.WEATHER,.23f*rain()*EVENTS.storm.ambient()*EventMusic.stormEffects(false),.72f,false);
    }

    @SubscribeEvent public static void fog(ViewportEvent.ComputeFogColor e) {
        float f=strength();
        if(f==0 || e.getCamera().getFluidInCamera()!=FogType.NONE) return;
        int tint=palette(HORIZON);
        e.setRed(Mth.lerp(f,e.getRed(),(tint>>16&255)/255f));
        e.setGreen(Mth.lerp(f,e.getGreen(),(tint>>8&255)/255f));
        e.setBlue(Mth.lerp(f,e.getBlue(),(tint&255)/255f));
    }

    private final Matrix4f view;
    private static double windSpeed() { return .36+1.5*intensity*intensity; }

    private static int palette(int[] colors) {
        float s=Mth.clamp(intensity*5-1,0,4);
        int i=Math.min(3,(int)s);
        return net.minecraft.util.FastColor.ARGB32.lerp(s-i,colors[i],colors[i+1])&0xffffff;
    }

    private final double time, drift;
    private final int cloudTint=palette(TINT);
    private BufferBuilder mesh;

    private StormSky(RenderLevelStageEvent event) {
        // The particle stage already has camera rotation on RenderSystem's model view stack.
        view=event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY
            ? EventSkyView.rotation(event.getModelViewMatrix()) : new Matrix4f();
        time=EVENTS.stillSky.get() ? 0 : (age+event.getPartialTick().getGameTimeDeltaPartialTick(false))/20.;
        drift=EVENTS.stillSky.get() ? windTime : windTime+windSpeed()*event.getPartialTick().getGameTimeDeltaPartialTick(false)/20;
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        boolean sky=e.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY;
        boolean world=e.getStage()==RenderLevelStageEvent.Stage.AFTER_PARTICLES;
        if(!sky && !world || level==null || level!=Minecraft.getInstance().level) return;
        if(world && jumps.isEmpty() && illuminated.isEmpty() && sparks.isEmpty()) return;
        if(sky && (opacity<=0 && aurora<=0 || EVENTS.storm.atmosphere()==0 || GasMist.hidesSky(e.getCamera()))) return;
        var p=Minecraft.getInstance().player;
        if(p==null || sky && (e.getCamera().getFluidInCamera()!=FogType.NONE ||
            p.hasEffect(MobEffects.BLINDNESS) || p.hasEffect(MobEffects.DARKNESS))) return;
        var previous=RenderSystem.getShader();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            var scene=new StormSky(e);
            if(sky) scene.front(e.getCamera().getPosition());
            else scene.ground(e.getCamera().getPosition());
        } finally {
            RenderSystem.setShader(()->previous);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
    }

    private void flush() {
        var data=mesh.build();
        if(data!=null) BufferUploader.drawWithShader(data);
    }

    private void colors(){
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        mesh=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
    }

    private static int color(int c,double alpha) {
        return c | ((int)(255*Math.clamp(alpha,0,1))<<24);
    }

    private void front(Vec3 eye) {
        colors();
        // Continuous sky color below the moving clouds, including when looking down from a peak.
        int horizon=palette(HORIZON), base=palette(CLOUD_BASE), top=palette(ZENITH);
        for(int i=0;i<SIDES;i++) {
            background(i,-Math.PI/2,0,0x21374e,horizon);
            background(i,0,.24,horizon,base);
            background(i,.24,Math.PI/2,base,top);
        }
        flush();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        double height=Mth.clamp(206-eye.y-80*intensity,46,170);
        if (EVENTS.stormClouds.get() && EVENTS.stormCloudDepth.get() && overcast!=null) {
            ceiling(eye,height,horizon,base,top);
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        } else if (EVENTS.stormClouds.get()) {
            RenderSystem.setShaderTexture(0,CLOUDS);
            mesh=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
            clouds(eye,height+54,710,424,2.2,.33+.60*intensity);
            clouds(eye,height,515,312,3.6,.13+.78*intensity);
            clouds(eye,height*.64,358,201,5.0,.64*intensity*intensity);
            flush();
        }
        if (EVENTS.rain()>0) rainBanks(eye,height);
        colors();
        if(aurora>0) {
            double glow=EVENTS.storm.atmosphere()*Math.sin(Math.PI*aurora/108.);
            for(int i=0;i<SIDES;i++) {
                double y=curtain(i),z=curtain(i+1);
                int middle=color(0x51efcb,.82*glow);
                point(i,y-6,0x51efcb); point(i+1,z-6,0x51efcb);
                point(i+1,z,middle); point(i,y,middle);
                point(i,y,middle); point(i+1,z,middle);
                point(i+1,z+14,0x9760eb); point(i,y+14,0x9760eb);
            }
        }
        if(phase>0 && boltAge<20) lightning(eye,height);
        flush();
    }

    private static void tint(String uniform,int rgb) {
        overcast.safeGetUniform(uniform).set((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f);
    }

    private void ceiling(Vec3 eye,double height,int horizon,int base,int top) {
        int old0=RenderSystem.getShaderTexture(0), old1=RenderSystem.getShaderTexture(1);
        boolean reduced=EVENTS.softerFlashes.get() || Minecraft.getInstance().options.hideLightningFlash().get();
        float flash=phase==0 || reduced ? 0 : Math.max(0,1-boltAge/9f);
        overcast.safeGetUniform("SkyView").set(view);
        overcast.safeGetUniform("Front").set((float)drift,intensity,strength(),flash);
        tint("FogTint",horizon);
        tint("BaseTint",base);
        tint("TopTint",top);
        tint("CloudTint",cloudTint);
        // Periodic 256-cell field, eight blocks per cell. Wrap before converting to float.
        overcast.safeGetUniform("Eye").set((float)(eye.x/8%256),(float)(height/8),(float)(eye.z/8%256));
        try {
            RenderSystem.setShaderTexture(0,COLUMNS);
            RenderSystem.setShaderTexture(1,CLOUDS);
            RenderSystem.setShader(()->overcast);
            mesh=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION);
            for (int d:new int[]{-16,16}) {
                mesh.addVertex(d,0,-16); mesh.addVertex(d,16,-16); mesh.addVertex(d,16,16); mesh.addVertex(d,0,16);
                mesh.addVertex(-16,0,d); mesh.addVertex(16,0,d); mesh.addVertex(16,16,d); mesh.addVertex(-16,16,d);
            }
            mesh.addVertex(-16,16,-16); mesh.addVertex(16,16,-16); mesh.addVertex(16,16,16); mesh.addVertex(-16,16,16);
            flush();
        } finally {
            RenderSystem.setShaderTexture(0,old0);
            RenderSystem.setShaderTexture(1,old1);
        }
    }

    private void background(int i,double a,double b,int bottom,int top) {
        skyPoint(i,a,bottom); skyPoint(i+1,a,bottom); skyPoint(i+1,b,top); skyPoint(i,b,top);
    }

    private void skyPoint(int i,double angle,int tint) {
        double r=30*Math.cos(angle);
        mesh.addVertex(view,(float)(r*X[i]),(float)(30*Math.sin(angle)),(float)(r*Y[i])).setColor(color(tint,strength()));
    }

    // Sample the same world positions when the player moves. Separate speeds give the lower
    // fragments parallax. Quadratic spacing preserves detail overhead and softens the distance.
    private void clouds(Vec3 eye,double height,double span,double depth,double wind,double alpha) {
        double u=(eye.x-drift*wind)/span, v=(eye.z-drift*wind*.24)/depth;
        u-=Math.floor(u);
        v-=Math.floor(v);
        for(int j=-18;j<18;j++) {
            double z0=j*Math.abs(j)*.038, z1=(j+1)*Math.abs(j+1)*.038;
            for(int i=-18;i<18;i++) {
                double x0=i*Math.abs(i)*.038, x1=(i+1)*Math.abs(i+1)*.038;
                cloudPoint(x0,z0,u,v,height/span,height/depth,alpha);
                cloudPoint(x0,z1,u,v,height/span,height/depth,alpha);
                cloudPoint(x1,z1,u,v,height/span,height/depth,alpha);
                cloudPoint(x1,z0,u,v,height/span,height/depth,alpha);
            }
        }
    }

    private void cloudPoint(double x,double z,double u,double v,double sx,double sz,double alpha) {
        double range=x*x+z*z;
        double fade=Mth.clamp((128-range)/124,0,1);
        mesh.addVertex(view,(float)(x*6),6,(float)(z*6))
            .setUv((float)(u+x*sx),(float)(v+z*sz)).setColor(color(cloudTint,strength()*alpha*fade*fade));
    }

    // Distant downpours travel with the front, independently of the camera and its yaw.
    private void rainBanks(Vec3 eye,double height) {
        RenderSystem.setShaderTexture(0,RAIN_BANK);
        mesh=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        double ox=eye.x-drift*3.6, oz=eye.z-drift*.86;
        int cx=Mth.floor(ox/278),cz=Mth.floor(oz/278);
        var cells=new Random();
        for(int x=cx-4;x<=cx+4;x++) for(int z=cz-4;z<=cz+4;z++) {
            cells.setSeed(x*341873128712L+z*132897987541L);
            double dx=(x+cells.nextDouble())*278-ox, dz=(z+cells.nextDouble())*278-oz;
            double dist=Math.sqrt(dx*dx+dz*dz);
            if(dist<170 || dist>930) continue;
            double fade=Mth.clamp((dist-170)/185,0,1)*Mth.clamp((930-dist)/365,0,1);
            double width=165+cells.nextDouble()*184, top=height+cells.nextDouble()*95;
            double bottom=top-2*width*.45;
            double sx=width*dz/dist,sz=-width*dx/dist;
            int shade=color(cloudTint,strength()*EVENTS.rain()*fade*(.3+.70*intensity)*(.45+.48*cells.nextDouble()));
            bankPoint(dx-sx,top,dz-sz,0,0,shade);
            bankPoint(dx+sx,top,dz+sz,1,0,shade);
            bankPoint(dx+sx,bottom,dz+sz,1,1,shade);
            bankPoint(dx-sx,bottom,dz-sz,0,1,shade);
        }
        flush();
    }

    private void bankPoint(double x,double y,double z,float u,float v,int tint) {
        mesh.addVertex(view,(float)(x*.045),(float)(y*.045),(float)(z*.045)).setUv(u,v).setColor(tint);
    }

    private void lightning(Vec3 eye,double height) {
        var random=new Random(seed);
        var offset=flashOrigin.subtract(eye).scale(.1);
        boolean reduced=EVENTS.softerFlashes.get() || Minecraft.getInstance().options.hideLightningFlash().get();
        double horizon=Math.min(0,(level.getSeaLevel()-flashOrigin.y)*.1);
        double bearing=random.nextDouble()*Math.TAU;
        // Each cell has its own delay, reach and forks. Keep the pattern fixed during a flash.
        for(int i=0;i<2*phase;i++) {
            double a=bearing+2.4*i+random.nextDouble()*.56;
            double distance=14+random.nextDouble()*28;
            double x=Math.sin(a)*distance,z=Math.cos(a)*distance;
            double y=height*(.085+.082*random.nextDouble());
            Vec3 root=offset.add(x,y,z);
            boolean sheet=i%4==3;
            Vec3 end=offset.add(x+random.nextGaussian()*(sheet?12:2.5),
                sheet?y*.83:horizon,z+random.nextGaussian()*(sheet?12:2.5));
            int t=boltAge-(i==0?0:random.nextInt(8));
            long path=random.nextLong();
            if(t<0 || t>=12) continue;
            double light=strength()*(t<=2?1:t==3?.18:t==4?.9:(12-t)/11.);
            if(reduced) light=strength()*.44*Math.sin(Math.PI*t/12.);
            else glow(root,light);
            if(phase>=4 && i%3==0) {
                var neighbor=root.add(Math.cos(a)*18,2.5,-Math.sin(a)*18);
                bolt(root,neighbor,new Random(path^823),light*.86,.045,0);
            }
            bolt(root,end,new Random(path),light,sheet?.035:.068,0);
            if(!sheet && (i+phase)%3==0) {
                var second=root.add(Math.cos(a)*4.7,1.3,-Math.sin(a)*4.7);
                bolt(second,end.add(Math.cos(a)*5.5,0,-Math.sin(a)*5.5),new Random(~path),light*.82,.043,0);
            }
        }
    }

    private void glow(Vec3 source,double light) {
        var side=source.cross(new Vec3(0,1,0)).normalize();
        var up=side.cross(source).normalize();
        for(int i=0;i<SIDES;i+=5) {
            Vec3 p=source.add(side.scale(10*X[i])).add(up.scale(5*Y[i]));
            Vec3 q=source.add(side.scale(10*X[i+5])).add(up.scale(5*Y[i+5]));
            int bright=color(0xc6faff,.75*light);
            vertex(source,bright); vertex(p,0x64dfff); vertex(q,0x64dfff); vertex(source,bright);
        }
    }

    private double curtain(int i) {
        double a=i*Math.TAU/SIDES;
        return 13+2*Math.sin(5*a+time)+1.5*Math.sin(8*a-time);
    }

    private void point(int i,double h,int c){
        mesh.addVertex(view,(float)(X[i]*24),(float)h,(float)(Y[i]*24)).setColor(c);
    }
    private void vertex(Vec3 p,int c){
        mesh.addVertex(view,(float)p.x,(float)p.y,(float)p.z).setColor(c);
    }
    private void line(Vec3 a,Vec3 b,double width,int c) {
        Vec3 n=a.cross(b).normalize().scale(width);
        vertex(a.add(n),c); vertex(a.subtract(n),c); vertex(b.subtract(n),c); vertex(b.add(n),c);
    }

    private void bolt(Vec3 from,Vec3 to,Random rng,double light,double width,int branch) {
        channel(new Vec3[]{from,to},rng,light,width,branch!=0);
    }

    // Build the whole path before extruding it. Height changes and bends must share
    // exactly the same cross section, including the two translucent edges.
    private void channel(Vec3[] anchors,Random rng,double light,double width,boolean taper) {
        int steps=taper?(anchors.length>2?5:8):22;
        int last=(anchors.length-1)*steps;
        Vec3[] points=new Vec3[last+1];
        points[0]=anchors[0];
        for(int k=0;k<anchors.length-1;k++){
            Vec3 from=anchors[k],to=anchors[k+1],drift=Vec3.ZERO;
            double deviation=from.distanceTo(to)*(taper?.069:.026);
            for(int i=1;i<=steps;i++){
                if(i<steps) drift=drift.scale((double)(steps-i)/(steps-i+1)).add(
                    rng.nextGaussian()*deviation,rng.nextGaussian()*deviation*.25,rng.nextGaussian()*deviation);
                Vec3 p=i==steps?to:from.lerp(to,(double)i/steps).add(drift);
                points[k*steps+i]=p;
            }
        }
        if(!taper) {
            double angle=rng.nextDouble()*Math.TAU;
            double span=points[0].distanceTo(points[last]);
            int count=1+rng.nextInt(2);
            for(int f=0;f<count;f++) {
                int i=2+f*(steps/2)+rng.nextInt(steps/3);
                double length=span*(f==0?.4:.22)*(.8+.45*rng.nextDouble());
                if(length<width*6) continue;
                angle+=1.8+rng.nextDouble()*2.3;
                fork(points[i],angle,length,rng,light,width*(f==0?.52:.33));
            }
        }
        int white=color(0xf3ffff,light),blue=color(0x48baff,.54*light);
        int[] colors={0x204eff,blue,white,white,blue,0x204eff};
        Vec3[] prev=new Vec3[6],next=new Vec3[6];
        Vec3 normal=points[0].cross(points[1]).normalize();
        for(int i=0;i<=last;i++) {
            Vec3 p=points[i];
            Vec3 outgoing=i==last?normal:p.cross(points[i+1]).normalize();
            // Limit the miter on sharp turns so a tight zigzag cannot create a spike.
            Vec3 join=normal.add(outgoing).normalize();
            if(join==Vec3.ZERO) join=normal;
            double t=(double)i/last;
            double radius=width*(taper?1-.98*t:1);
            Vec3 offset=join.scale(radius/Math.max(.75,join.dot(outgoing)));
            normal=outgoing;
            Vec3 core=offset.scale(.72),edge=offset.scale(1.72),halo=offset.scale(4.6);
            next[0]=p.subtract(halo); next[1]=p.subtract(edge); next[2]=p.subtract(core);
            next[3]=p.add(core); next[4]=p.add(edge); next[5]=p.add(halo);
            if(i>0) for(int j=0;j<5;j++) {
                vertex(prev[j],colors[j]); vertex(next[j],colors[j]);
                vertex(next[j+1],colors[j+1]); vertex(prev[j+1],colors[j+1]);
            }
            Vec3[] swap=prev; prev=next; next=swap;
        }
    }

    private void fork(Vec3 root,double angle,double length,Random rng,double light,double width) {
        // An initial sideways split turns downwards, with an occasional finer offshoot.
        Vec3 side=new Vec3(Math.cos(angle),0,Math.sin(angle));
        Vec3 bend=root.add(side.scale(length*.41)).add(0,-length*(.16+.16*rng.nextDouble()),0);
        Vec3 direction=side.yRot((rng.nextFloat()-.5f)*1.5f);
        Vec3 end=bend.add(direction.scale(length*(.18+.34*rng.nextDouble()))).add(0,-length*.65,0);
        channel(new Vec3[]{root,bend,end},rng,light*.88,width,true);
        if(rng.nextDouble()<.48) {
            Vec3 offshoot=side.yRot(rng.nextBoolean()?1.12f:-1.12f).scale(length*.34);
            bolt(bend,bend.add(offshoot).add(0,-length*.32,0),rng,light*.57,width*.44,1);
        }
    }

    private void groundBolt(Vec3 from,Vec3 to,Random rng,double brightness,double width,int branch) {
        Vec3 prev=from;
        int n=branch==0?24:9;
        double deviation=from.distanceTo(to)*.032;
        Vec3 drift=Vec3.ZERO;
        for(int i=1;i<=n;i++){
            if(i<n) drift=drift.scale((double)(n-i)/(n-i+1)).add(
                rng.nextGaussian()*deviation,rng.nextGaussian()*deviation*.31,rng.nextGaussian()*deviation);
            Vec3 p=i==n?to:from.lerp(to,(double)i/n).add(drift);
            line(prev,p,width*6,color(0x2069ff,.19*brightness));
            line(prev,p,width*2.3,color(0x56caff,.48*brightness));
            line(prev,p,width,color(0xedffff,brightness));
            if(branch==0 && i%5==3) {
                var tip=p.lerp(to,.33).add(deviation*(i%2==0?1:-1)*(3+rng.nextDouble()*4),
                    -deviation*2,deviation*rng.nextGaussian()*4);
                groundBolt(p,tip,rng,brightness*.87,width*.46,1);
            }
            prev=p;
        }
    }

    // The same scattered sparks and rising core as Eternal Storm, with colder
    // and denser particles as this particular strike gets closer.
    private static void chargeCloud(Vec3 eye,Vec3 pos,Zone zone) {
        if(eye.distanceToSqr(pos)>60*60) return;
        var rng=level.random;
        float f=Math.clamp((level.getGameTime()-zone.start)/(float)zone.duration,0,1);
        var tint=new org.joml.Vector3f(.86f-.82f*f,.98f-.70f*f*f,1f);
        var dust=new DustParticleOptions(tint,1.04f+.54f*f);
        int count=14+(int)(18*f);
        for(int i=0;i<count;i++) {
            boolean core=i%3==0;
            double x,z;
            do {
                x=rng.nextDouble()*2-1;
                z=rng.nextDouble()*2-1;
            } while(x*x+z*z>1);
            double spread=core?.44:StormRules.ZONE_RADIUS;
            x=pos.x+x*spread;
            z=pos.z+z*spread;
            var cell=BlockPos.containing(x,pos.y,z);
            if(!level.hasChunkAt(cell)) continue;
            int y=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,cell.getX(),cell.getZ());
            if(Math.abs(y-pos.y)>3) continue;
            double h=y+.13+rng.nextDouble()*(core?.65+1.18*f:.42);
            if(i%4==0) level.addParticle(ParticleTypes.ELECTRIC_SPARK,x,h,z,0,.07+.09*f,0);
            else level.addParticle(dust,true,x,h,z,0,.04,0);
        }
    }

    private void ground(Vec3 eye) {
        colors();
        for(var s:sparks) {
            var a=s.from.subtract(eye);
            var b=s.to.subtract(eye);
            line(a,b,.082,0x651465ff);
            line(a,b,.029,0xe16fecff);
        }
        for(int id:illuminated.keySet()){
            var mob=level.getEntity(id);
            if(mob==null || !mob.isAlive() || mob.isInvisible()) continue;
            var face=Vec3.directionFromRotation(0,mob.getYHeadRot());
            var right=new Vec3(face.z,0,-face.x);
            var middle=mob.position().subtract(eye).add(face.scale(.27)).add(0,1.52,0);
            for(int i:new int[]{-1,1}){
                var at=middle.add(right.scale(i*.128));
                line(at.subtract(right.scale(.075)),at.add(right.scale(.075)),.09,0x6b21dffe);
                line(at.subtract(right.scale(.051)),at.add(right.scale(.051)),.052,0xffbffaff);
            }
        }
        for(var jump:jumps) {
            long age=level.getGameTime()-jump.born;
            var rng=new Random(jump.a.hashCode()+jump.born+age/4);
            double brightness = (1-age/10.) * (EVENTS.softerFlashes.get() ? .55 : 1);
            if(jump.kind==Kind.CHAIN) {
                bolt(jump.a.subtract(eye),jump.b.subtract(eye),rng,brightness,.053,0);
            } else {
                Vec3 tip=jump.a.subtract(eye);
                double width=.084;
                for(double h:new double[]{9,32,jump.b.y-jump.a.y}) {
                    Vec3 top=jump.a.subtract(eye).add(rng.nextGaussian()*h*.082,h,rng.nextGaussian()*h*.082);
                    groundBolt(top,tip,rng,brightness,width,0);
                    tip=top;
                    width*=1.45;
                }
            }
        }
        flush();
    }
}
