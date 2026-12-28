package ar.hardcorecreepers.core;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Short-lived effects owned by the overworld calendar. The terrain has its own independent recovery tick. */
final class HorizonField {
    final GravityWells wells=new GravityWells();
    private final Map<UUID,Long> shields = new HashMap<>();
    private long serial, waveStart;
    private final List<Vec3> fronts=new ArrayList<>();
    private final Set<UUID> passed=new HashSet<>();
    private record Suspension(Entity entity,long start,HorizonTimeline.Lift lift) {}
    private final Map<UUID,Suspension> floating=new HashMap<>();

    static boolean eligible(Entity e) {
        if (!e.isAlive() || e.isPassenger() || e.isSpectator() || e instanceof FakePlayer) return false;
        if (e instanceof ServerPlayer p) return p.gameMode.getGameModeForPlayer()==GameType.SURVIVAL
            && !p.isSleeping() && !p.isFallFlying();
        return e instanceof LivingEntity || e instanceof ItemEntity;
    }

    static boolean clear(ServerLevel level, Entity e, Vec3 target) {
        return level.clip(new ClipContext(e.getEyePosition(),target,ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,e)).getType()==HitResult.Type.MISS;
    }

    private void clear() {
        shields.clear();
        fronts.clear();
        passed.clear();
        floating.clear();
        wells.clear();
    }

    void step(ServerLevel level, EventCalendar clock, int phase, int age, int length) {
        if (phase==0 || serial!=clock.serial()) {
            clear();
            serial=clock.serial();
        }
        if (phase==0) return;
        int pulse=HorizonTimeline.pulse(phase,length,age);
        boolean tremor=phase==1 && length>=60 && (age==length/2 || age==length*3/4);
        int hold=HorizonTimeline.hold(phase,length,age);
        boolean wave=phase==3 && length>=40 && age==HorizonTimeline.time(3,length,160);
        if (phase==3 && length>=60 && age==HorizonTimeline.time(3,length,196)) {
            for (var p:level.players()) if (eligible(p))
                for (var mob:level.getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(48),
                    e -> e.isAlive() && e.getTags().contains("hc4_singularidad") && p.hasLineOfSight(e)))
                    mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.GLOWING,160,0,false,false,false));
        }
        if (wave) waveStart=level.getGameTime();
        if (pulse>0 && pulse!=4) PulseIsland.horizon(level,clock);
        if (tremor || pulse>0) {
            var seen = new HashSet<UUID>();
            var groups = new ArrayList<Vec3>();
            for (var p:level.players()) {
                if (!eligible(p) || !level.canSeeSky(BlockPos.containing(p.getEyePosition()))) continue;
                if (wave) { fronts.add(p.position()); continue; }
                if (pulse!=4 && groups.stream().noneMatch(g -> g.distanceToSqr(p.position())<20*20)) {
                    var center=p.position();
                    groups.add(center);
                    terrain(level,center,phase,3,10,4,hold);
                    terrain(level,center,phase,20,32,8,hold);
                }
                for (var e:level.getEntities(p,p.getBoundingBox().inflate(12),HorizonField::eligible)) {
                    if (p.distanceToSqr(e)>144 || tremor && !(e instanceof ItemEntity ||
                            e instanceof net.minecraft.world.entity.animal.Animal)) continue;
                    if (pulse==4) {
                        if (seen.add(e.getUUID()) && clear(level,e,p.getEyePosition())) {
                            var kick=e.position().subtract(p.position()).multiply(1,0,1).normalize().scale(.38);
                            e.push(kick.x,.18,kick.z);
                            e.hurtMarked=true;
                        }
                    } else lift(level,e,phase,seen,hold);
                }
                if (!tremor && pulse!=4) lift(level,p,phase,seen,hold);
            }
        }
        // Mid-wave accents track custom durations. The final reinforcements can also carry a shield.
        if (phase==2 && age==length/2 || phase==4 && age==Math.min(2,length-1)) {
            for (var p:level.players()) if (eligible(p)) {
                var nearby = level.getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(48),
                    c -> c.isAlive() && c.getTags().contains("hc4_singularidad") && !shields.containsKey(c.getUUID())
                        && GlobalCombat.event(c)==WorldEvent.HORIZON && p.hasLineOfSight(c));
                nearby.sort(Comparator.comparingDouble(p::distanceToSqr));
                for (var c:nearby.subList(0, Math.min(2,nearby.size())))
                    shields.put(c.getUUID(),level.getGameTime()+240);
                if (!nearby.isEmpty()) p.sendSystemMessage(Component.translatable("hc5core.events.orbit"));
            }
        }
        int slot=HorizonTimeline.wellSlot(phase,length,age);
        if (slot!=0) wells.open(level,slot);
    }

    private void terrain(ServerLevel level,Vec3 origin,int phase,int min,int max,int count,int hold) {
        double offset=level.random.nextDouble()*Math.TAU;
        int attempts=Math.max(32,count*6);
        for (int i=0;i<attempts && count>0;i++) {
            double angle=offset+i*2.399963;
            double radius=min+level.random.nextDouble()*(max-min);
            var col=BlockPos.containing(origin.add(radius*Math.cos(angle),0,radius*Math.sin(angle)));
            if (!level.hasChunkAt(col)) continue;
            var pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,col).below();
            if (Math.abs(pos.getY()+1-origin.y)<=2+radius*.27 && RisingBlock.raise(level,pos,phase,serial,hold)) count--;
        }
    }

    private void lift(ServerLevel level,Entity e,int phase,Set<UUID> seen,int hold) {
        if (!seen.add(e.getUUID()) || e instanceof LivingEntity living && PulseIsland.aboard(living)
            || e.isNoGravity() || e.isInWaterOrBubble() || e.isInLava()
            || !level.canSeeSky(BlockPos.containing(e.getEyePosition()))) return;
        var lift=new HorizonTimeline.Lift(e.getY(),1.25+.55*phase,hold);
        floating.put(e.getUUID(),new Suspension(e,level.getGameTime(),lift));
        if (e instanceof ServerPlayer p) {
            // The local player owns movement. Send the curve once, preserving lateral input.
            Wind.signal(p,Wind.LIFT,hold,new Vec3(0,lift.base(),lift.height()));
        } else move(e,lift,1);
    }

    private static void move(Entity e,HorizonTimeline.Lift lift,int age) {
        // NoAI mobs ignore travel velocity. Move once through normal collision resolution
        // and clear only the vertical component so gravity cannot accumulate in midair.
        double dy=lift.velocity(age,e.getY());
        e.move(net.minecraft.world.entity.MoverType.SELF,new Vec3(0,dy,0));
        e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y,0));
        e.hasImpulse=true;
    }

    private static boolean advance(ServerLevel level,Suspension suspension,long now) {
        var e=suspension.entity();
        var lift=suspension.lift();
        int age=(int)(now-suspension.start());
        if (e.level()!=level || !eligible(e) || e.isNoGravity() || e.isInWaterOrBubble() || e.isInLava()
            || Math.abs(e.getY()-lift.y(age))>4 || age>=lift.duration()) return false;
        e.fallDistance=0;
        if (!(e instanceof ServerPlayer)) move(e,lift,age+1);
        return true;
    }

    void collapse(ServerLevel level, EventCalendar clock) {
        if (serial!=clock.serial()) {
            clear();
            serial=clock.serial();
        }
        if (PulseIsland.due(clock.remaining())) {
            PulseIsland.pulse(level,clock);
            var seen=new HashSet<UUID>();
            for (var p:level.players()) {
                if (!eligible(p)) continue;
                lift(level,p,5,seen,80);
                for (var e:level.getEntities(p,p.getBoundingBox().inflate(32),HorizonField::eligible))
                    if (p.distanceToSqr(e)<=32*32) lift(level,e,5,seen,80);
            }
        }
        if (clock.remaining()*20<HorizonTimeline.END) return;
        int beat=clock.elapsed()%30;
        if (beat==4) wells.open(level,2);
        if (beat==10 || beat==24) wells.open(level,3);
        if (beat==14 || beat==28) wells.open(level,1);
    }

    List<Vec3> activeWells() { return wells.positions(); }

    void tick(ServerLevel level, EventCalendar clock) {
        if (shields.isEmpty() && wells.isEmpty() && fronts.isEmpty() && floating.isEmpty()) return;
        if (serial!=clock.serial() || clock.horizonPhase()==0 && !clock.collapseLive()) { clear(); return; }
        long now=level.getGameTime();
        floating.values().removeIf(s -> !advance(level,s,now));
        if (!fronts.isEmpty()) {
            int age=(int)(now-waveStart);
            if (age%75==0) passed.clear();
            if (age>=150 || clock.horizonPhase()!=3) { fronts.clear(); passed.clear(); }
            double r=(age%75)*.435;
            for (var center:fronts) {
                if (age%6==0 && r>=3 && r<=32) terrain(level,center,3,(int)r,(int)r+1,5,HorizonTimeline.FRONT_HOLD);
                for (var e:level.getEntities((Entity)null,new AABB(center,center).inflate(r+1,5,r+1),HorizonField::eligible))
                    if (Math.abs(e.position().subtract(center).horizontalDistance()-r)<.65) lift(level,e,3,passed,HorizonTimeline.FRONT_HOLD);
            }
        }
        shields.entrySet().removeIf(entry -> {
            var e=level.getEntity(entry.getKey());
            if (now>=entry.getValue() || e==null || !e.isAlive()) return true;
            if (now%5==0) signal(level,Wind.ORBIT,e.getId(),e.position());
            return false;
        });
        wells.tick(level,now);
    }

    static void signal(ServerLevel level,int kind,int value,Vec3 pos) {
        for (var p:level.players()) if (p.distanceToSqr(pos)<64*64) Wind.signal(p,kind,value,pos);
    }

    static void hit(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof Creeper c)) return;
        var event=GlobalCombat.event(c);
        if (event!=WorldEvent.HORIZON && event!=WorldEvent.COLLAPSE) return;
        var field=WorldEvents.get(c.getServer()).horizon;
        field.wells.interrupt(c);
        var shield=field.shields;
        if (!shield.containsKey(c.getUUID())) return;
        if (e.getSource().getDirectEntity() instanceof AbstractArrow) shield.remove(c.getUUID());
        else if (!e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) e.setAmount(e.getAmount()*.55f);
    }
}
