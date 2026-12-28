package ar.hardcorecreepers.core;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static ar.hardcorecreepers.core.HorizonTimeline.*;

/** Each rift has its own warning, dangerous interval and release, even across overlapping volleys. */
final class GravityWells {
    private static final class Well {
        final Vec3 center;
        final long born;
        final Map<UUID,Integer> contact=new HashMap<>();
        final Map<UUID,Long> escaped=new HashMap<>();
        UUID traveler;
        final boolean collapse;
        Well(Vec3 center,long born,boolean collapse) {
            this.center=center; this.born=born; this.collapse=collapse;
        }
    }

    private final List<Well> active=new ArrayList<>();
    private final Map<UUID,Long> cooldown=new HashMap<>();
    private final Set<UUID> warned=new HashSet<>(), explained=new HashSet<>();

    List<Vec3> positions() { return active.stream().map(w -> w.center).toList(); }
    boolean isEmpty() { return active.isEmpty(); }
    void clear() {
        active.clear();
        cooldown.clear();
        warned.clear();
        explained.clear();
    }

    void open(ServerLevel level,int slot) {
        var groups=new ArrayList<Vec3>();
        for (var p:level.players()) {
            if (!HorizonField.eligible(p)
                || groups.stream().anyMatch(pos -> p.distanceToSqr(pos)<20*20)) continue;
            groups.add(p.position());
            if (active.stream().filter(w -> p.distanceToSqr(w.center)<24*24).count()>=7) continue;
            Vec3 center=site(level,p,slot);
            if (center==null) continue;
            var well=new Well(center,level.getGameTime(),GlobalCombat.event(level)==WorldEvent.COLLAPSE);
            active.add(well);
            HorizonField.signal(level,Wind.GRAVITY_WELL,0,center);
            for (var nearby:level.players())
                if (HorizonField.eligible(nearby) && nearby.distanceToSqr(center)<18*18 && warned.add(nearby.getUUID()))
                    nearby.sendSystemMessage(Component.translatable(well.collapse?"hc5core.events.collapseWell":"hc5core.events.well"));
            if (slot==2) channel(level,p,well);
        }
    }

    private Vec3 site(ServerLevel level,ServerPlayer p,int slot) {
        var move=p.getKnownMovement().multiply(1,0,1);
        // Sample the current heading once. No velocity extrapolation or tracking.
        boolean moving=move.horizontalDistanceSqr()>.0025;
        var forward=moving ? move.normalize() : Vec3.directionFromRotation(0,level.random.nextFloat()*360);
        double bearing=slot==1 ? 0 : (slot==2 ? 1 : -1)*(1.15+level.random.nextDouble()*1.3);
        double flank=level.random.nextBoolean()?3:-3;
        Vec3 best=null;
        double score=Double.NEGATIVE_INFINITY;
        for (int j=0;j<8;j++) {
            var dir=forward.yRot((float)(j<2 ? bearing : level.random.nextDouble()*Math.TAU));
            var side=new Vec3(-dir.z,0,dir.x).scale(j%2==0 ? flank : -flank);
            for (int k=0;k<3;k++) {
                var point=BlockPos.containing(p.position().add(dir.scale(10+k)).add(side));
                if (!level.hasChunksAt(point.offset(-1,0,-1),point.offset(1,0,1))) continue;
                var top=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,point);
                var center=Vec3.atBottomCenterOf(top).add(0,.12,0);
                double dy=Math.abs(center.y-p.getY());
                if (dy>8 || !level.getWorldBorder().isWithinBounds(top) || !level.getFluidState(top.below()).isEmpty()
                    || !level.canSeeSky(top) || !level.getBlockState(top.below()).isSolidRender(level,top.below())
                    || active.stream().anyMatch(w -> w.center.subtract(center).horizontalDistanceSqr()<SEPARATION*SEPARATION)
                    || level.players().stream().anyMatch(other -> other.position().subtract(center).horizontalDistanceSqr()<49)) continue;
                int flat=0;
                for (int x=-1;x<=1;x++) for (int z=-1;z<=1;z++)
                    if (level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,top.offset(x,0,z)).getY()==top.getY()) flat++;
                double quality=flat*2-dy*3-j*.85-k;
                if (quality>score) { score=quality; best=center; }
                if (quality>17) return best;
            }
        }
        return best;
    }

    private static boolean singularity(Entity e) {
        return e instanceof Creeper && e.getTags().contains("hc4_singularidad");
    }

    private static boolean supportsWells(WorldEvent event) {
        return event==WorldEvent.HORIZON || event==WorldEvent.COLLAPSE;
    }

    private static boolean canTravel(Creeper c) {
        return singularity(c) && c.isAlive() && !c.isPassenger() && !c.isVehicle() && !c.isLeashed()
            && !c.isIgnited() && c.getSwellDir()<=0 && !Singularity.collapsing(c)
            && Core.tacticsEnabled(c) && supportsWells(GlobalCombat.event(c));
    }

    private void channel(ServerLevel level,ServerPlayer p,Well w) {
        if (active.stream().anyMatch(other -> other.traveler!=null && other.center.distanceToSqr(w.center)<32*32)) return;
        // An unlit pursuer can take a shortcut, but never arrive inside ignition range.
        Creeper mob=null;
        double best=Double.POSITIVE_INFINITY;
        for (var entity:level.getAllEntities()) {
            if (!(entity instanceof Creeper c) || !canTravel(c) || cooldown.getOrDefault(c.getUUID(),0L)>w.born
                || p.distanceToSqr(c)<=p.distanceToSqr(w.center)+64 || channeling(c)) continue;
            double distance=c.distanceToSqr(w.center);
            if (distance<best) { best=distance; mob=c; }
        }
        if (mob==null) return;
        w.traveler=mob.getUUID();
        mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.GLOWING,TRAVEL_TICKS,0,false,false,false));
        HorizonField.signal(level,Wind.WELL_PATH,mob.getId(),w.center);
        cooldown.put(w.traveler,w.born+600);
        if (explained.add(p.getUUID()))
            p.sendSystemMessage(Component.translatable("hc5core.events.wellPath"));
    }

    boolean channeling(Creeper c) {
        return active.stream().anyMatch(w -> c.getUUID().equals(w.traveler));
    }

    void interrupt(Creeper c) {
        for (var w:active) if (c.getUUID().equals(w.traveler)) {
            w.traveler=null;
            HorizonField.signal((ServerLevel)c.level(),Wind.WELL_BLINK,0,c.position());
        }
    }

    private void travel(ServerLevel level,Well w,int age) {
        if (!(level.getEntity(w.traveler) instanceof Creeper c) || !canTravel(c)) {
            w.traveler=null;
            return;
        }
        if (age<TRAVEL_TICKS) {
            c.getNavigation().stop();
            if (age%4==0) HorizonField.signal(level,Wind.WELL_PATH,c.getId(),w.center);
            return;
        }
        w.traveler=null;
        var pos=BlockPos.containing(w.center);
        var to=Vec3.atBottomCenterOf(pos);
        var box=c.getBoundingBox().move(to.subtract(c.position()));
        if (!level.getWorldBorder().isWithinBounds(box)
            || !level.getBlockState(pos.below()).isSolidRender(level,pos.below())
            || !level.canSeeSky(pos) || !level.noCollision(c,box) || level.containsAnyLiquid(box)
            || !level.getEntities(c,box,e -> e instanceof LivingEntity && !e.isSpectator()).isEmpty()
            || level.players().stream().anyMatch(p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(to)<=81)) return;
        c.getNavigation().stop();
        HorizonField.signal(level,Wind.WELL_BLINK,0,c.position());
        c.teleportTo(to.x,to.y,to.z);
        HorizonField.signal(level,Wind.WELL_BLINK,1,c.position());
        c.setDeltaMovement(Vec3.ZERO);
        c.fallDistance=0;
        // Briefly outline the arrival so the dark body remains readable in the particle stream.
        c.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.GLOWING,36,0,false,false,false));
    }

    boolean escape(ServerPlayer player) {
        if (!HorizonField.eligible(player)) return false;
        long now=player.level().getGameTime();
        for (var w:active) {
            if (now-w.born>=RELEASE || player.distanceToSqr(w.center)>CORE*CORE
                || w.escaped.getOrDefault(player.getUUID(),0L)>now) continue;
            w.contact.remove(player.getUUID());
            w.escaped.put(player.getUUID(),now+30);
            var launch=Vec3.directionFromRotation(0,player.getYRot()).scale(1.04).add(0,.53,0);
            player.setDeltaMovement(launch);
            player.hurtMarked=true;
            return true;
        }
        return false;
    }

    static void crushHit(LivingEntity living) {
        boolean collapse=living.level() instanceof ServerLevel l && GlobalCombat.event(l)==WorldEvent.COLLAPSE;
        living.hurt(new EventImpact(living.damageSources().magic(),6f),collapse ? GlobalCombat.environmentalDamage(6f) : 6f);
    }

    void tick(ServerLevel level,long now) {
        cooldown.values().removeIf(until -> until<=now);
        active.removeIf(w -> now-w.born>=END);
        for (var w:active) {
            int age=(int)(now-w.born);
            var center=w.center;
            if (!level.hasChunkAt(BlockPos.containing(center))) continue;
            if (age%5==0) HorizonField.signal(level,Wind.GRAVITY_WELL,age,center);
            if (w.traveler!=null) travel(level,w,age);
            if (age>RELEASE) continue;
            double radius=wellRadius(age);

            Set<UUID> inside=new HashSet<>();
            for (var e:level.getEntities((Entity)null,new AABB(center,center).inflate(radius),HorizonField::eligible)) {
                if (singularity(e) || e.distanceToSqr(center)>radius*radius || w.escaped.getOrDefault(e.getUUID(),0L)>now) continue;
                var diff=center.subtract(e.position());
                boolean core=diff.lengthSqr()<=CORE*CORE;
                if (age<RELEASE && !core && e instanceof LivingEntity living) GForce.rim(living);
                if (core && age<RELEASE && e instanceof LivingEntity living && (living instanceof ServerPlayer
                    || living instanceof net.minecraft.world.entity.monster.Enemy)) {
                    inside.add(e.getUUID());
                    int ticks=w.contact.merge(e.getUUID(),1,Integer::sum);
                    if (ticks==1 && e instanceof ServerPlayer p)
                        p.displayClientMessage(Component.translatable("hc5core.events.wellEscape"),true);
                    if (age>=WARNING && crush(ticks)) crushHit(living);
                }
                if (diff.lengthSqr()<.04 && age<RELEASE) continue;
                var direction=diff.lengthSqr()<.0001 ? Vec3.directionFromRotation(0,e.getYRot()) : diff.normalize();
                double strength=core ? .042 : .098;
                if (Math.abs(diff.y)<.5) direction=direction.multiply(1,0,1);
                else if (diff.y>0 && e.getDeltaMovement().y<.25) direction=direction.add(0,.95,0);
                if(w.collapse) strength*=.65+.35*Math.min(1,age/20.);
                Vec3 pull=direction.scale(age==RELEASE ? -.42 : strength);
                if (e instanceof ServerPlayer p) WorldEvents.get(p.server).pull(p,pull);
                else { e.push(pull.x,pull.y,pull.z); e.hasImpulse=true; }
            }
            w.contact.keySet().retainAll(inside);
        }
    }
}
