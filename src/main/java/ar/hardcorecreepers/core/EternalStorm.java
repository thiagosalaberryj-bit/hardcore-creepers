package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The sky never creates a vanilla lightning bolt, sets fires or bypasses a roof. */
public final class EternalStorm {
    private static final net.minecraft.core.particles.DustParticleOptions BLUE =
        new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.05f,.7f,1f),1.25f);
    public static final SoundEvent STRIKE=SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:storm.strike"));
    public static final SoundEvent GROUND=SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:storm.ground"));
    public static final SoundEvent DISTANT=SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:storm.distant"));
    public static final SoundEvent TEMPEST=SoundEvent.createFixedRangeEvent(ResourceLocation.parse("hc5core:storm.tempest"),48f);
    public static final SoundEvent ROLL=SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:storm.roll"));
    private static final SoundEvent TENSION=SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:storm.tension"));
    public static final SoundEvent STATIC=SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:storm.static"));
    private record Mark(UUID owner, Vec3 pos, int phase, int age, boolean practice) {
        Mark next() { return new Mark(owner,pos,phase,age+1,practice); }
    }
    private record Arc(Creeper from, Creeper to, int due) {}
    private final List<Mark> marks = new ArrayList<>();
    private final List<Arc> arcs = new ArrayList<>();
    private record Secondary(Vec3 pos,long due) {}
    private final List<Secondary> secondary=new ArrayList<>();
    record Aftershock(Vec3 center, double radius, long end, int duration, boolean collapse) {}
    private final List<Aftershock> patches = new ArrayList<>();
    private static final ResourceLocation RANGE = ResourceLocation.parse("hc5core:eternal_range");
    private final Set<UUID> charged = new HashSet<>();
    private final Map<UUID,Long> nextStrike=new HashMap<>();
    private final Map<UUID,Integer> notified = new HashMap<>();
    private long episode;
    private long announced = -1;
    private int presageTicks;
    private int phase, ticks;

    public static boolean active(Creeper c) {
        return c.getTags().contains("hc4_tempestad") && GlobalCombat.event(c)==WorldEvent.STORM;
    }

    public static boolean visualBolt(ServerLevel level, Vec3 pos, boolean silent) {
        var bolt=EntityType.LIGHTNING_BOLT.create(level);
        if(bolt==null) return false;
        bolt.moveTo(pos.x,pos.y,pos.z);
        bolt.setVisualOnly(true);
        bolt.setSilent(silent);
        bolt.addTag("hc5_cosmetic_bolt");
        return level.addFreshEntity(bolt);
    }

    public static void secondary(ServerLevel level,Vec3 pos,int delay) {
        WorldEvents.get(level.getServer()).storm.secondary.add(new Secondary(pos,level.getGameTime()+delay));
    }

    private boolean discharge(ServerLevel level,Secondary strike) {
        if(level.getGameTime()<strike.due) return false;
        Vec3 p=strike.pos;
        if(level.hasChunkAt(BlockPos.containing(p)) && visualBolt(level,p,true))
            level.playSound(null,p.x,p.y,p.z,TEMPEST,SoundSource.HOSTILE,.22f,1.18f);
        return true;
    }

    public static void track(Creeper c, boolean active) {
        var attr=c.getAttribute(Attributes.FOLLOW_RANGE);
        if (attr==null || attr.hasModifier(RANGE)==active) return;
        if (active) attr.addTransientModifier(new AttributeModifier(RANGE,.25,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else attr.removeModifier(RANGE);
    }

    public static void aura(ServerLevel level, Creeper c, int charges) {
        double angle=c.tickCount*.19;
        for (int i=0;i<charges;i++) {
            double a=angle+i*2.4;
            var at=c.position().add(.39*Math.cos(a),.23+i*.29,.39*Math.sin(a));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,at.x,at.y,at.z,1,.03,.05,.03,0);
        }
        if (charges<5) return;
        for(var p:level.players()) if(p.distanceToSqr(c)<48*48) Wind.signal(p,Wind.SURGE,c.getId(),Vec3.ZERO);
        var face=Vec3.directionFromRotation(0,c.getYHeadRot());
        for(int side:new int[]{-1,1}){
            var eye=c.position().add(face.scale(.267)).add(side*face.z*.128,1.52,-side*face.x*.128);
            level.sendParticles(ParticleTypes.END_ROD,eye.x,eye.y,eye.z,1,.012,.012,.012,0);
        }
    }

    public static void residual(ServerLevel level,Vec3 origin,float power) {
        var storm=WorldEvents.get(level.getServer()).storm;
        // The vanilla entity damage query extends to twice the final blast power.
        double radius=2.0*power;
        storm.patches.add(new Aftershock(origin,radius,level.getGameTime()+StormRules.FIELD_TICKS,StormRules.FIELD_TICKS,false));
        for(var p:level.players()) if(p.distanceToSqr(origin)<(radius+64)*(radius+64))
            Wind.signal(p,Wind.RESIDUAL,Float.floatToIntBits((float)radius),origin);
    }

    static boolean fade(ServerLevel level,Aftershock patch,Set<ServerPlayer> shocked) {
        long left=patch.end-level.getGameTime();
        if(left<0 || !level.hasChunkAt(BlockPos.containing(patch.center))) return true;
        if(left%StormRules.PULSE!=0) return false;
        Vec3 center=patch.center;
        double radius=StormRules.fieldRadius(patch.radius,left,patch.duration);
        if(left<patch.duration) for(var p:level.players()){
            var foot=p.position();
            if(!eligible(p) || !p.onGround() || foot.y-center.y>1.5 || center.y-foot.y>patch.radius ||
                Math.hypot(foot.x-center.x,foot.z-center.z)>radius) continue;
            if(level.clip(new ClipContext(center.add(0,.5,0),p.getEyePosition(),ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS) continue;
            if(shocked!=null && !shocked.add(p)) continue;
            // Minecraft's ordinary hurt immunity would swallow two of every three pulses.
            int cooldown=p.invulnerableTime;
            try {
                p.invulnerableTime=0;
                p.hurt(level.damageSources().lightningBolt(),patch.collapse ? GlobalCombat.environmentalDamage(2f) : 2f);
            } finally {
                p.invulnerableTime=cooldown;
            }
        }
        return left==0;
    }

    public static boolean overloaded(Creeper c) {
        return GlobalCombat.event(c) == WorldEvent.STORM &&
            WorldEvents.get(c.getServer()).storm.charged.contains(c.getUUID());
    }

    private static boolean eligible(ServerPlayer p) {
        return p.isAlive() && p.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
    }

    void tick(ServerLevel level, EventCalendar clock) {
        boolean collapse=clock.collapseLive() && clock.combat()==WorldEvent.COLLAPSE;
        int next = collapse ? 4 : clock.stormPhase();
        if (clock.current()==WorldEvent.STORM && next==0) {
            if (announced!=clock.serial()) {
                announced=clock.serial();
                presageTicks=0;
            }
            int before=presageTicks++;
            if (before%90==0 || before%20==0) for(var p:level.players()) {
                // Start the score before the first thunder so its mix matches the later rolls.
                Wind.signal(p,Wind.SUPERCELL,-1,new Vec3(before%90==0?1:0,-clock.elapsed(),clock.stormPhaseElapsed()));
                if(before%90==0) p.playNotifySound(ROLL,SoundSource.WEATHER,.88f,.85f);
            }
        } else if (announced!=-1) {
            if (next==0) for (var p:level.players()) Wind.signal(p,Wind.SUPERCELL,0,Vec3.ZERO);
            announced=-1;
        }
        if (next == 0 && phase == 0) return;
        if (next == 0 || episode != clock.serial()) {
            for(var mark:marks) charge(level,mark.pos,0);
            marks.clear();
            secondary.clear();
            patches.clear();
            if(next==0) for(var p:level.players()) Wind.signal(p,Wind.SUPERCELL,0,Vec3.ZERO);
            arcs.clear();
            notified.clear();
            nextStrike.clear();
            charged.clear();
            episode = clock.serial();
            phase = ticks = 0;
            if (next == 0) return;
        }
        if (next != phase) {
            ticks = 0;
            phase = next;
        }
        int interval=collapse ? 100 : phase==1 ? 130 : 120-14*phase;
        boolean start = ticks>=20 && (ticks-20)%interval==0;
        for (var p : level.players()) {
            if(collapse) {
                if(start && eligible(p) && !EventActivity.cave(level,p.blockPosition())) {
                    int volley=(ticks-20)/interval;
                    int left=clock.remaining()*20-ticks%20;
                    int impact=StormRules.impactAge(phase,false);
                    // One projected strike and staggered flanks. Each has its own warning.
                    if(left>impact) mark(level,p,false,volley,0);
                    if(left>impact+12) mark(level,p,false,-1,12);
                    if(volley%2==1 && left>impact+26) mark(level,p,false,-1,26);
                }
                continue;
            }
            if(ticks%20==0 || !notified.containsKey(p.getUUID()))
                Wind.signal(p,Wind.SUPERCELL,phase,new Vec3(clock.remaining(),clock.stormPhaseRemaining(),clock.stormPhaseElapsed()));
            if (!eligible(p)) continue;
            if (notified.getOrDefault(p.getUUID(), 0) != phase) {
                p.sendSystemMessage(Component.translatable("hc5core.events.storm" + phase)
                    .withStyle(phase>=4 ? net.minecraft.ChatFormatting.GOLD : net.minecraft.ChatFormatting.AQUA));
                notified.put(p.getUUID(), phase);
            }
            if (start && !EventActivity.cave(level,p.blockPosition())) {
                int volley=(ticks-20)/interval;
                int count=phase>=4 && volley%2==0 ? 3 : phase>=2 ? 2 : 1;
                boolean practice=phase==1 && volley==0;
                int left=clock.remaining()*20-ticks%20;
                for (int i=0;i<count;i++) {
                    int delay=i*7;
                    if (left>delay+StormRules.impactAge(phase,practice))
                        mark(level,p,practice,i==0?volley:-1,delay);
                }
            }
            if (phase == 4 && ticks % 200 == 0) connect(level, p);
        }
        for (int i = marks.size()-1; i >= 0; i--) {
            var mark = advance(level, marks.get(i),collapse);
            if (mark == null) marks.remove(i);
            else marks.set(i, mark);
        }
        arcs.removeIf(a -> discharge(level, a));
        secondary.removeIf(s -> discharge(level,s));
        patches.removeIf(patch -> fade(level,patch,null));
        ticks++;
    }

    private void mark(ServerLevel level, ServerPlayer p, boolean practice, int volley, int delay) {
        // Resolve the surface ahead of a moving player, including mid-jump and at the waterline.
        var rng=level.random;
        var motion=p.getKnownMovement();
        double heading=motion.horizontalDistanceSqr()>.002 ? Math.atan2(motion.z,motion.x)
            : Math.toRadians(p.getYRot()+90);
        for(int n=0;n<12;n++) {
            boolean aimed=volley>=0 && !practice && n<5;
            double angle=aimed ? heading+(n==0?0:(rng.nextDouble()-.5)*.8)
                : n<5 ? heading+(rng.nextDouble()-.5)*1.85 : rng.nextDouble()*Math.TAU;
            double range=practice ? 2 : aimed
                ? StormRules.lead(motion.horizontalDistance(),phase,volley)+(n==0?0:rng.nextDouble()*1.5)
                : 6+rng.nextDouble()*15;
            var column=BlockPos.containing(p.getX()+Math.cos(angle)*range,p.getY(),p.getZ()+Math.sin(angle)*range);
            if(!level.hasChunkAt(column) || !level.getWorldBorder().isWithinBounds(column)) continue;
            var top=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,column);
            if(Math.abs(top.getY()-p.getY())>16 || !level.canSeeSky(top)) continue;
            var point=Vec3.atBottomCenterOf(top);
            if(marks.stream().anyMatch(other->other.pos.distanceToSqr(point)<36)) continue;
            marks.add(new Mark(p.getUUID(),point,phase,-delay,practice));
            return;
        }
    }

    private void charge(ServerLevel level, Vec3 center, int duration) {
        for (var viewer:level.players()) if(viewer.distanceToSqr(center)<96*96)
            Wind.signal(viewer,Wind.STATIC_CHARGE,duration,center);
    }

    private Mark advance(ServerLevel level, Mark mark,boolean collapse) {
        int age = mark.age;
        Vec3 center = mark.pos;
        BlockPos pos = BlockPos.containing(center);
        int lock = StormRules.lock(mark.practice);
        if (!(level.getPlayerByUUID(mark.owner) instanceof ServerPlayer p) || !eligible(p)
                || !level.hasChunkAt(pos) || !level.canSeeSky(pos)) {
            if (age>lock) charge(level,center,0);
            return null;
        }
        if(age<0) return mark.next();
        int duration = StormRules.impactAge(mark.phase,mark.practice);
        double radius = 3;
        // A scattered electric field with a bright core. Batch particles by layer rather
        // than sending one packet per point on a perimeter.
        if (age%3==0 && age<duration) {
            double charge=Math.clamp((age-lock)/(double)(duration-lock),0,1);
            double spread=radius*.38;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,center.x,center.y+.28,center.z,
                13+(int)(12*charge),spread,.16,spread,.034);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,center.x,center.y+.46+.45*charge,center.z,
                9+(int)(15*charge),.27,.26+.36*charge,.27,.065);
            if (age>=lock) level.sendParticles(BLUE,center.x,center.y+.27,center.z,
                6,spread*.58,.14,spread*.58,.01);
        }
        if (age == lock) charge(level,center,duration-lock);
        if (age < duration) return mark.next();
        for(var viewer:level.players()) if(viewer.distanceToSqr(center)<96*96)
            Wind.signal(viewer,Wind.ARC,-10,center);
        level.playSound(null, pos, GROUND, SoundSource.WEATHER, collapse?.68f:1.65f, 1f);
        for (int y=0; y<10; y++)
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y+y, center.z, 10, .3, .5, .3, .08);
        if (mark.practice) return null;
        // Ambient strikes are dangerous but only a Tempestad can charge a Singularity.
        if (collapse) WorldEvents.get(level.getServer()).lightning.ground(level,center);
        for (var e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(radius))) {
            if (!e.isAlive() || e.distanceToSqr(center) > radius*radius || !level.canSeeSky(e.blockPosition())) continue;
            if (level.clip(new ClipContext(center.add(0,1,0), e.getEyePosition(), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, e)).getType() != HitResult.Type.MISS) continue;
            if (collapse) {
                if(e instanceof ServerPlayer player && eligible(player)) skyHit(player,mark.phase,true);
            } else if (tempest(e)) {
                if (mark.phase >= 3) charged.add(e.getUUID());
            } else if (e instanceof ServerPlayer player && eligible(player) || mark.phase >= 3 && e instanceof Monster)
                skyHit(e,mark.phase);
        }
        return null;
    }

    // Direct bolts from the sky and Tempest share a half-second window. Fuse sparks
    // can occur every two ticks, and must not deal a full strike on every flash.
    boolean strike(ServerPlayer player,EventImpact bolt,float amount) {
        long now=player.serverLevel().getGameTime();
        if (now<nextStrike.getOrDefault(player.getUUID(),0L) || !player.hurt(bolt,amount)) return false;
        nextStrike.put(player.getUUID(),now+10);
        return true;
    }

    void skyHit(LivingEntity target,int stage) {
        skyHit(target,stage,false);
    }

    void skyHit(LivingEntity target,int stage,boolean collapse) {
        float amount=10f+Math.min(4,stage)*1.5f;
        if(collapse) amount=GlobalCombat.environmentalDamage(amount);
        var bolt=target.damageSources().lightningBolt();
        if (target instanceof ServerPlayer p) strike(p,new EventImpact(bolt,StormRules.strikeFloor(stage)),amount);
        else target.hurt(bolt,amount);
    }

    private static boolean tempest(LivingEntity c) {
        return c instanceof Creeper storm && c.isAlive() && c.getTags().contains("hc4_tempestad")
            && GlobalCombat.event(storm) == WorldEvent.STORM;
    }

    private void connect(ServerLevel level, ServerPlayer player) {
        var near = level.getEntitiesOfClass(Creeper.class, player.getBoundingBox().inflate(24), EternalStorm::tempest);
        near.removeIf(c -> arcs.stream().anyMatch(a -> a.from == c || a.to == c));
        for (var a : near) for (var b : near) {
            if (a == b || a.distanceToSqr(b)>144 || !a.hasLineOfSight(b)) continue;
            arcs.add(new Arc(a,b,ticks+40));
            level.playSound(null, a.blockPosition(), TENSION, SoundSource.HOSTILE, 1.2f, .74f);
            return;
        }
    }

    private boolean discharge(ServerLevel level, Arc arc) {
        if (phase != 4 || !tempest(arc.from) || !tempest(arc.to) || !arc.from.hasLineOfSight(arc.to)
            || arc.from.distanceToSqr(arc.to)>144) return true;
        if (ticks % 4 != 0) return false;
        var a = arc.from.getEyePosition();
        var b = arc.to.getEyePosition();
        boolean strike = ticks >= arc.due;
        for (int i=0; i<=20; i++) {
            var pos = a.lerp(b,i/20.0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x,pos.y,pos.z, strike ? 8 : 1,.06,.06,.06,.01);
        }
        if (!strike) return false;
        var mid=a.lerp(b,.5);
        level.playSound(null,mid.x,mid.y,mid.z,TEMPEST,SoundSource.HOSTILE,1.35f,1.18f);
        StormChain.arc(level,arc.from,arc.to);
        for (var p : level.players()) {
            if (eligible(p) && p.getBoundingBox().inflate(.35).clip(a,b).isPresent()) Bestiary.stormHit(p,arc.from,false);
        }
        return true;
    }
}
