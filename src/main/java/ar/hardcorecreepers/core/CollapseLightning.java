package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Fixed, advertised landing sites owned by one overworld episode. */
public final class CollapseLightning {
    record Site(Vec3 center,long due) {}
    private final List<Site> sites=new ArrayList<>();
    private final List<EternalStorm.Aftershock> fields=new ArrayList<>();
    private static final int MAX_FIELDS=72;
    private long serial;
    List<Site> pending() { return List.copyOf(sites); }
    int fieldCount() { return fields.size(); }

    public static void afterBlast(ServerLevel level,Vec3 origin,float power) {
        if(GlobalCombat.event(level)!=WorldEvent.COLLAPSE) return;
        var events=WorldEvents.get(level.getServer());
        events.lightning.schedule(level,origin,power,events.natural.serial());
    }

    private static void signal(ServerLevel level,Vec3 at,int kind,int value) {
        for(var p:level.players()) if(p.distanceToSqr(at)<96*96) Wind.signal(p,kind,value,at);
    }

    void ground(ServerLevel level, Vec3 center) {
        long episode=WorldEvents.get(level.getServer()).natural.serial();
        if(episode!=serial) clear(level);
        serial=episode;
        if(fields.size()+sites.size()<MAX_FIELDS)
            electrify(level,center,(float)StormRules.ZONE_RADIUS,StormRules.FIELD_TICKS);
    }

    private void schedule(ServerLevel level,Vec3 origin,float power,long episode) {
        if(episode!=serial) clear(level);
        serial=episode;
        // Count pending bolts as reserved fields so every advertised impact
        // still electrifies its site when many Tempests detonate together.
        if(fields.size()+sites.size()>=MAX_FIELDS) return;
        electrify(level,origin,Math.min(16,2*power),StormRules.COLLAPSE_FIELD_TICKS);
        // Leave two clear blocks past the full blast reach, even on a diagonal.
        double clearance=2*power+StormRules.ZONE_RADIUS+2;
        double angle=level.random.nextDouble()*Math.TAU;
        for(int i=0;i<3 && sites.size()<48 && fields.size()+sites.size()<MAX_FIELDS;i++) {
            for(int n=0;n<9;n++) {
                double a=angle+i*Math.TAU/3+(n==0?0:(level.random.nextDouble()-.5)*1.6);
                double radius=clearance+1+level.random.nextDouble()*4;
                var col=BlockPos.containing(origin.add(radius*Math.cos(a),0,radius*Math.sin(a)));
                if(!level.hasChunkAt(col) || !level.getWorldBorder().isWithinBounds(col)) continue;
                var pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,col);
                if(Math.abs(pos.getY()-origin.y)>4 || !available(level,pos)) continue;
                var center=Vec3.atBottomCenterOf(pos);
                if(center.subtract(origin).horizontalDistanceSqr()<clearance*clearance
                    || sites.stream().anyMatch(s->s.center.subtract(center).horizontalDistanceSqr()<25)) continue;
                int delay=40+i*20;
                sites.add(new Site(center,level.getGameTime()+delay));
                signal(level,center,Wind.COLLAPSE_ZONE,delay);
                break;
            }
        }
    }

    // One field per location. A second strike refreshes the patch instead of
    // accumulating damage.
    private void electrify(ServerLevel l,Vec3 point,float radius,int duration) {
        fields.removeIf(old->old.center().equals(point));
        fields.add(new EternalStorm.Aftershock(point,radius,l.getGameTime()+duration,duration,true));
        signal(l,point,Wind.COLLAPSE_FIELD,duration==StormRules.FIELD_TICKS
            ? Wind.BOLT_PATCH : Float.floatToIntBits(radius));
    }

    private static boolean available(ServerLevel l,BlockPos pos) {
        return l.hasChunkAt(pos) && l.getWorldBorder().isWithinBounds(pos) && l.canSeeSky(pos)
            && l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos).equals(pos)
            && l.getBlockState(pos).getCollisionShape(l,pos).isEmpty() && l.getFluidState(pos).isEmpty()
            && l.getBlockState(pos.below()).isFaceSturdy(l,pos.below(),Direction.UP);
    }

    void tick(ServerLevel l,EventCalendar clock) {
        if(sites.isEmpty() && fields.isEmpty()) return;
        if(clock.combat()!=WorldEvent.COLLAPSE || serial!=clock.serial()) { clear(l); return; }
        sites.removeIf(site->advance(l,site));
        var shocked=new HashSet<ServerPlayer>();
        fields.removeIf(field->{
            if(!EternalStorm.fade(l,field,shocked)) return false;
            signal(l,field.center(),Wind.COLLAPSE_FIELD,0);
            return true;
        });
    }

    private boolean advance(ServerLevel l,Site site) {
        var point=site.center;
        var pos=BlockPos.containing(point);
        if(!available(l,pos)) {
            signal(l,point,Wind.COLLAPSE_ZONE,0);
            return true;
        }
        if(l.getGameTime()<site.due) return false;
        signal(l,point,Wind.COLLAPSE_ZONE,0);
        signal(l,point,Wind.ARC,-10);
        l.playSound(null,pos,EternalStorm.GROUND,SoundSource.WEATHER,.68f,1f);
        l.sendParticles(ParticleTypes.ELECTRIC_SPARK,point.x,point.y+.6,point.z,65,.72,.44,.72,.16);
        electrify(l,point,(float)StormRules.ZONE_RADIUS,StormRules.FIELD_TICKS);
        Singularity.absorb(l,point);
        for(var p:l.players()) {
            if(!p.isAlive() || p.gameMode.getGameModeForPlayer()!=GameType.SURVIVAL
                || Math.abs(p.getY()-point.y)>3 || !l.canSeeSky(p.blockPosition())
                || p.position().subtract(point).horizontalDistanceSqr()>StormRules.ZONE_RADIUS*StormRules.ZONE_RADIUS
                || !HorizonField.clear(l,p,point.add(0,.9,0))) continue;
            WorldEvents.get(l.getServer()).storm.skyHit(p,4,true);
        }
        return true;
    }

    private void clear(ServerLevel l) {
        for(var s:sites) signal(l,s.center,Wind.COLLAPSE_ZONE,0);
        for(var f:fields) signal(l,f.center(),Wind.COLLAPSE_FIELD,0);
        sites.clear();
        fields.clear();
    }
}
