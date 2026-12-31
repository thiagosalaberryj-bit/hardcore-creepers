package ar.hardcorecreepers.core;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

/** One mark per charged melee hit. Neither a sweep nor damage from the trail can start another. */
public final class ToxicTrail {
    public static final ResourceKey<Enchantment> POWER = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.parse("hc5core:estela_toxica"));
    private static final AttributeModifier SLOW = new AttributeModifier(POWER.location(),-.25,
        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final DustColorTransitionOptions TRACE = new DustColorTransitionOptions(
        new Vector3f(.82f,.42f,1f),new Vector3f(.4f,.21f,.68f),1.42f);
    private static final DustParticleOptions MARK = new DustParticleOptions(new Vector3f(.58f,1,.8f),1.02f);
    private static final String READY = "hc5core:trailReady";
    private static final int RECHARGE = 120;
    private record Attack(int tick,int target,int rank) {}
    private record Patch(Vec3 center,int until) {}
    private static final Map<ServerPlayer,Attack> attacks = new WeakHashMap<>();
    private static final Map<UUID,ToxicTrail> trails = new HashMap<>();
    private static final Set<Mob> slowed = new HashSet<>();
    private final ArrayDeque<Patch> path = new ArrayDeque<>();
    private final Map<UUID,Integer> exposure = new HashMap<>();
    private final Mob carrier;
    private final int end;

    private ToxicTrail(Mob carrier,int end) {
        this.carrier=carrier;
        this.end=end;
    }

    static void register(IEventBus bus) {
        bus.addListener(ToxicTrail::attack);
        bus.addListener(ToxicTrail::hit);
        bus.addListener(ToxicTrail::tick);
        bus.addListener((ServerStoppedEvent e)->{ attacks.clear(); trails.clear(); slowed.clear(); });
    }

    private static boolean hostile(ServerPlayer p, Mob m) {
        return m instanceof Enemy && m.isAlive() && !m.isAlliedTo(p) && !p.isAlliedTo(m) && p.canAttack(m);
    }

    private static void attack(AttackEntityEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        attacks.remove(p);
        if (!(e.getTarget() instanceof Mob m) || !hostile(p,m) || p.getAttackStrengthScale(.5f)<.9f
            || p.getPersistentData().getLong(READY)>p.level().getGameTime()) return;
        var stack=p.getMainHandItem();
        if (!stack.isEnchanted()) return;
        var power=p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(POWER);
        int rank=Math.min(3,stack.getTagEnchantments().getLevel(power));
        if (rank>0 && power.value().isSupportedItem(stack)) attacks.put(p,new Attack(p.tickCount,m.getId(),rank));
    }

    private static void hit(LivingDamageEvent.Post e) {
        if (e.getNewDamage()<=0 || !e.getSource().is(DamageTypes.PLAYER_ATTACK)
            || !(e.getSource().getDirectEntity() instanceof ServerPlayer p) || !(e.getEntity() instanceof Mob m)) return;
        Attack a=attacks.get(p);
        if (a==null || a.tick!=p.tickCount || a.target!=m.getId()) return;
        attacks.remove(p);
        var level=p.serverLevel();
        p.getPersistentData().putLong(READY,level.getGameTime()+RECHARGE);
        Wind.trail(p,RECHARGE);
        var trail=new ToxicTrail(m,p.server.getTickCount()+20*(1+a.rank));
        trails.put(p.getUUID(),trail);
        trail.drop(m.position(),p.server.getTickCount());
        level.playSound(null,m.blockPosition(),SoundEvents.BREWING_STAND_BREW,SoundSource.PLAYERS,.65f,1.45f);
    }

    private void drop(Vec3 pos,int now) {
        if (!path.isEmpty() && pos.distanceToSqr(path.getLast().center)<.09) path.removeLast();
        path.addLast(new Patch(pos,now+30));
    }

    private static void tick(ServerTickEvent.Post e) {
        if (trails.isEmpty() && slowed.isEmpty()) return;
        int now=e.getServer().getTickCount();
        Set<Mob> touched=new HashSet<>();
        trails.entrySet().removeIf(entry -> {
            var p=e.getServer().getPlayerList().getPlayer(entry.getKey());
            var trail=entry.getValue();
            if (p==null || !p.isAlive() || p.level()!=trail.carrier.level()) return true;
            if (now< trail.end && !trail.carrier.isRemoved() && trail.carrier.isAlive() && now%2==0)
                trail.drop(trail.carrier.position(),now);
            trail.path.removeIf(patch -> now>=patch.until);
            if (trail.path.isEmpty()) return true;
            trail.apply(p,now,touched);
            return false;
        });
        for (Mob m:slowed) if (!touched.contains(m)) {
            var speed=m.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed!=null) speed.removeModifier(SLOW.id());
        }
        slowed.clear();
        slowed.addAll(touched);
    }

    private void apply(ServerPlayer p,int now,Set<Mob> touched) {
        ServerLevel level=p.serverLevel();
        for (Patch patch:path) {
            Vec3 pos=patch.center;
            if (now%5==0) level.sendParticles(TRACE,pos.x,pos.y+.25,pos.z,patch.until-now>10 ? 6 : 2,.48,.13,.48,0);
            for (var mob:level.getEntitiesOfClass(Mob.class,AABB.ofSize(pos,3,2,3))) {
                if (touched.contains(mob) || mob.distanceToSqr(pos)>2.25 || !hostile(p,mob)) continue;
                touched.add(mob);
                var speed=mob.getAttribute(Attributes.MOVEMENT_SPEED);
                if (speed!=null && !speed.hasModifier(SLOW.id())) speed.addTransientModifier(SLOW);
                int time=exposure.merge(mob.getUUID(),1,Integer::sum);
                if (time<=80 && time%20==0) mob.hurt(level.damageSources().indirectMagic(p,p),1);
            }
        }
        if (now<end && now%2==0 && carrier.isAlive()) {
            double radius=carrier.getBbWidth()*.62+.12;
            for (int i=0;i<2;i++) {
                double angle=now*.18+Math.PI*i;
                level.sendParticles(MARK,carrier.getX()+radius*Math.cos(angle),
                    carrier.getY()+carrier.getBbHeight()*(.55+.22*Math.sin(angle)),
                    carrier.getZ()+radius*Math.sin(angle),2,.035,.055,.035,0);
            }
        }
    }
}
