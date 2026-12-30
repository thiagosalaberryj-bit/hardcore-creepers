package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Wind;
import ar.hardcorecreepers.core.HorizonTimeline;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Vector3f;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

/** Local tracers for server-authoritative pulses, wells and orbital armour. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class HorizonEffects {
    private static final Map<Vec3,Long> wells=new HashMap<>();
    // A travelling Singularity can ignite right inside an active blue well.
    // Only that well inherits the fuse colour, through contraction and release.
    private static final Map<Vec3,Long> violetUntil=new HashMap<>();
    static void matchWell(Vec3 core,boolean electric) {
        long end=Minecraft.getInstance().level.getGameTime()+50;
        for (Vec3 center:wells.keySet()) {
            if (core.distanceToSqr(center)>HorizonTimeline.RADIUS*HorizonTimeline.RADIUS) continue;
            if (electric) violetUntil.remove(center);
            else violetUntil.put(center,end);
        }
    }
    static boolean blueWell(Vec3 center) {
        return ar.hardcorecreepers.core.CollapseAtmosphere.active() && !violetUntil.containsKey(center);
    }
    private static boolean doubleWave,release;
    private static long nextWellSound;
    private static final Map<Integer,Long> shields = new HashMap<>();
    private static final DustParticleOptions LIGHT = new DustParticleOptions(new Vector3f(.84f,.63f,1f),1.1f);
    private static final DustParticleOptions DARK = new DustParticleOptions(new Vector3f(.38f,.14f,.68f),1.4f);
    private static final DustParticleOptions CYAN=new DustParticleOptions(new Vector3f(.21f,.91f,1),1.4f);
    private static final DustParticleOptions BLUE=new DustParticleOptions(new Vector3f(.12f,.66f,1),1.55f);
    private static int age=99;
    private static Vec3 origin;

    private static HorizonTimeline.Lift lift;
    private static int liftAge;
    private static net.minecraft.client.player.LocalPlayer lifted;

    static void suspend(int hold,Vec3 params) {
        lift=new HorizonTimeline.Lift(params.y,params.z,hold);
        lifted=Minecraft.getInstance().player;
        liftAge=0;
    }

    @SubscribeEvent public static void beforeMove(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof net.minecraft.client.player.LocalPlayer p) || lift==null) return;
        if (p!=lifted || !p.isAlive() || p.isPassenger() || p.isFallFlying() || p.isInWaterOrBubble()
            || p.isInLava() || p.isSpectator() || p.isCreative() || p.isSleeping() || p.isNoGravity()
            || Math.abs(p.getY()-lift.y(liftAge))>4 || liftAge>=lift.duration()) {
            lift=null;
            lifted=null;
            return;
        }
        p.fallDistance=0;
        p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y,lift.velocity(++liftAge,p.getY())));
    }

    public static void clear() {
        lift=null;
        lifted=null;
        wells.clear();
        violetUntil.clear();
        nextWellSound=0;
        shields.clear();
        age=160;
    }

    public static void pulse(ClientLevel level,boolean twin,boolean outward) {
        var p=Minecraft.getInstance().player;
        origin=p.position();
        doubleWave=twin;
        release=outward;
        age=ar.hardcorecreepers.core.CollapseAtmosphere.active() || level.canSeeSky(BlockPos.containing(p.getEyePosition())) ? 0 : 160;
    }

    static void dawn() {
        var mc=Minecraft.getInstance();
        var p=mc.player;
        var level=mc.level;
        for (int i=0;i<160;i++) {
            if (!EVENTS.horizon.emit(level.random)) continue;
            double a=i*2.4,r=3+level.random.nextFloat()*12;
            level.addParticle(LIGHT,p.getX()+Math.cos(a)*r,p.getY()+level.random.nextFloat()*7,
                p.getZ()+Math.sin(a)*r,0,.045,0);
        }
    }

    static void receive(int kind,int value,Vec3 pos) {
        var level=Minecraft.getInstance().level;
        if (kind==Wind.ORBIT) {
            shields.put(value,level.getGameTime()+7);
            return;
        }
        boolean blue=ar.hardcorecreepers.core.CollapseAtmosphere.active();
        var light=blue?CYAN:LIGHT;
        var dark=blue?BLUE:DARK;
        if (kind==Wind.WELL_BLINK) {
            for (int i=0;i<68;i++) {
                if (!EVENTS.horizon.emit(level.random)) continue;
                double angle=level.random.nextDouble()*Math.TAU;
                double r=.22+level.random.nextDouble()*.75;
                double speed=value==0 ? -.14 : .16;
                level.addParticle(i%3==0?dark:light,pos.x+r*Math.cos(angle),pos.y+level.random.nextDouble()*1.8,
                    pos.z+r*Math.sin(angle),speed*Math.cos(angle),.06,speed*Math.sin(angle));
            }
            return;
        }
        if (kind==Wind.WELL_PATH) {
            var mob=level.getEntity(value);
            if (mob==null || Minecraft.getInstance().player.distanceToSqr(pos)>36*36) return;
            var start=mob.getEyePosition();
            int steps=Math.clamp((int)(start.distanceTo(pos)*3),12,72);
            for (int i=0;i<steps;i++) {
                if (!EVENTS.horizon.emit(level.random)) continue;
                double u=(i+level.random.nextDouble())/steps;
                double arc=4*u*(1-u);
                var point=start.lerp(pos,u).add(0,arc*2.4+.13*Math.sin(u*21),0);
                level.addParticle(Math.floorMod(i-level.getGameTime()/2,9)<3 ? light : dark,point.x,point.y,point.z,0,.01,0);
            }
            return;
        }
        if (value==0 && level.getGameTime()>=nextWellSound && Minecraft.getInstance().player.distanceToSqr(pos)<20*20) {
            HorizonSky.wellSound();
            nextWellSound=level.getGameTime()+115;
        }
        wells.put(pos,level.getGameTime()-value);
    }

    static void tick(ClientLevel level) {
        shields.values().removeIf(end -> end<=level.getGameTime());
        violetUntil.values().removeIf(end -> end<=level.getGameTime());
        wells.values().removeIf(start -> level.getGameTime()-start>=HorizonTimeline.END);
        wells.forEach((center,start)->WellDust.emit(level,center,(int)(level.getGameTime()-start)));
        for (int id:shields.keySet()) {
            var mob=level.getEntity(id);
            if (mob==null || !mob.isAlive() || Minecraft.getInstance().player.distanceToSqr(mob)>48*48) continue;
            // Two crossing comet tails mark an active shield. The arrow strikes the mob.
            for (int i=0;i<8;i++) {
                if (!EVENTS.horizon.emit(level.random)) continue;
                double a=(mob.tickCount-i%4*.45)*.17+(i>=4?Math.PI:0);
                double y=mob.getY(.55)+.56*Math.sin(a*2)*(i>=4?-1:1);
                level.addParticle(i%4==0?LIGHT:DARK,mob.getX()+Math.cos(a)*1.12,y,
                    mob.getZ()+Math.sin(a)*1.12,0,0,0);
            }
        }
        if (age>=(doubleWave ? 150 : 75) || origin==null) return;
        double r=(++age%75)*.435;
        if (r==0) return;
        boolean blue=ar.hardcorecreepers.core.CollapseAtmosphere.active();
        for (int i=0;i<56;i++) {
            if (!(blue?EVENTS.collapse:EVENTS.horizon).emit(level.random)) continue;
            double a=(i+level.random.nextFloat())*Math.TAU/56;
            if (Math.sin(7*a+age*.14)<-.6) continue;
            double reach=r+.38*Math.sin(5*a)+level.random.nextGaussian()*.32;
            double x=origin.x+reach*Math.cos(a),z=origin.z+reach*Math.sin(a);
            var ground=BlockPos.containing(x,origin.y+2,z);
            for (int n=0;n<6 && !level.getBlockState(ground).blocksMotion();n++) ground=ground.below();
            var color=blue ? (i%3==0 ? CYAN : BLUE) : (release || i%3==0 ? LIGHT : DARK);
            level.addParticle(color,x,ground.getY()+1.16,z,0,.06,0);
        }
    }
}
