package ar.hardcorecreepers.core;

import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** One charge per player, shared by all pairs of boots. Only unfinished recharges need saving. */
public final class Seismic {
    private static final ResourceKey<Enchantment> POWER = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.parse("hc5core:impacto_sismico"));
    static final String RECOVERY = "seismicRecovery";
    private static final WeakHashMap<ServerPlayer, Fall> falls = new WeakHashMap<>();
    private static final class Fall {
        int sneak, lastTick, descent, sent = -1;
        boolean primed;
        double top;
        long walked;
        Strike strike;
    }
    private record Strike(int tick, int target, boolean full, float smash) {}

    static void register(IEventBus game) {
        // PlayerTick.Post still sees speculative vertical motion. Wait for the
        // authoritative position that corresponds to the received fall distance.
        game.addListener((ServerTickEvent.Post e) -> {
            for (var p : e.getServer().getPlayerList().getPlayers()) tick(p);
        });
        game.addListener(Seismic::attack);
        game.addListener(Seismic::hit);
    }

    public static int rank(Player p, ItemStack boots) {
        if (boots.isEmpty() || !boots.isEnchanted()) return 0;
        var power = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(POWER);
        return Math.min(2, boots.getTagEnchantments().getLevel(power));
    }
    private static int rank(ServerPlayer p) { return rank(p,p.getItemBySlot(EquipmentSlot.FEET)); }
    private static CompoundTag history(ServerPlayer p) { return WorldEvents.get(p.server).natural.player(p.getUUID()); }
    private static boolean eligible(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.getAbilities().flying && !p.isPassenger()
            && !p.isInWaterOrBubble() && !p.isInLava() && !p.isFallFlying() && !p.onClimbable();
    }

    private static void tick(ServerPlayer p) {
        if (rank(p)==0 || !eligible(p)) {
            falls.remove(p);
            return;
        }
        var f=falls.computeIfAbsent(p, ignored -> new Fall());
        var h=history(p);
        long now=EventActivity.walking(p);
        if (f.lastTick+1==p.tickCount && f.sent>=0 && now>f.walked && p.onGround() && h.contains(RECOVERY))
            recover(p,f,h,(int)Math.min(1600,now-f.walked),0);
        f.walked=now;
        f.lastTick=p.tickCount;
        if (f.sent<0) sync(p,f,h,false);
        if (!p.isShiftKeyDown() || h.contains(RECOVERY) || p.fallDistance<=0) {
            f.primed=false;
            f.sneak=0;
            return;
        }
        f.top=p.getY()+p.fallDistance;
        f.descent=p.tickCount;
        if (++f.sneak>=5 && p.fallDistance>=4.5 && !f.primed) {
            f.primed=true;
            p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.65f,1.3f);
            Wind.signal(p,Wind.SHOCK,0,p.position());
        }
    }

    private static void sync(ServerPlayer p,Fall f,CompoundTag h,boolean flash) {
        var tag=h.getCompound(RECOVERY);
        int cm=h.contains(RECOVERY) ? tag.getInt("cm") : 1600;
        int hits=tag.getInt("hits");
        int state=(cm/25)*4+hits;
        if (state!=f.sent) Wind.signal(p,Wind.SEISMIC,cm,new Vec3(hits,flash?1:0,0));
        f.sent=state;
    }

    private static void recover(ServerPlayer p,Fall f,CompoundTag h,int cm,int hits) {
        var tag=h.getCompound(RECOVERY);
        cm+=tag.getInt("cm");
        hits+=tag.getInt("hits");
        boolean ready=cm>=1600 || hits>=3;
        if (ready) {
            h.remove(RECOVERY);
            p.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.5f,1.8f);
        } else {
            tag.putInt("cm",cm);
            tag.putInt("hits",hits);
        }
        WorldEvents.get(p.server).setDirty();
        sync(p,f,h,ready);
    }

    private static boolean hostile(ServerPlayer p,LivingEntity target) {
        return target instanceof Enemy && !(target instanceof Player) && !(target instanceof OwnableEntity)
            && !p.isAlliedTo(target);
    }

    // Sample the cooldown before Player.attack resets it. Count only the primary successful hit.
    private static void attack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var f=falls.get(p);
        if (f==null) return;
        f.strike=null;
        if (!(event.getTarget() instanceof LivingEntity target) || !hostile(p,target)) return;
        float smash=p.getMainHandItem().getItem() instanceof MaceItem && MaceItem.canSmashAttack(p) ? p.fallDistance : 0;
        f.strike=new Strike(p.tickCount,target.getId(),p.getAttackStrengthScale(.5f)>=1,smash);
    }

    private static void hit(LivingDamageEvent.Post e) {
        if (!(e.getSource().getDirectEntity() instanceof ServerPlayer p)) return;
        var f=falls.get(p);
        if (f==null || f.strike==null || f.strike.target()!=e.getEntity().getId()) return;
        var s=f.strike;
        f.strike=null;
        if (s.tick()!=p.tickCount || e.getNewDamage()<=0 || rank(p)==0 || !eligible(p)) return;
        var h=history(p);
        if (h.contains(RECOVERY)) {
            if (s.full()) recover(p,f,h,0,1);
        } else if (s.smash()>0) {
            impact(p,f,s.smash()-Wind.lift(p),1,e.getEntity());
        }
    }

    static boolean land(ServerPlayer p, LivingFallEvent e,float lift) {
        var f=falls.get(p);
        if (f==null || !p.onGround() || e.getDistance()<=0 || e.getDamageMultiplier()<=0) return false;
        double distance=Math.max(e.getDistance(),Math.min(f.top-p.getY(),e.getDistance()+4));
        boolean used=impact(p,f,distance-lift,e.getDamageMultiplier(),null);
        f.sneak=0;
        return used;
    }

    static double radius(int rank,double distance) {
        return (rank==1 ? 4 : 6)*Math.min(1,distance/16);
    }
    static float damage(int rank,int potential,double fraction) {
        return (float)(Math.min(rank==1 ? 8 : 12, potential*(rank==1 ? .5 : .75))*Math.max(0,1-fraction));
    }

    private static boolean impact(ServerPlayer p,Fall f,double distance,float multiplier,LivingEntity primary) {
        if (distance<6.9999 || f.sneak<5 || !p.isShiftKeyDown() || !eligible(p)
            || f.descent<p.tickCount-2 || history(p).contains(RECOVERY)) return false;
        int rank=rank(p);
        if (rank==0) return false;
        // fallDistance is a float. Do not round an exact seven-block fall up to eight.
        if (Math.abs(distance-Math.rint(distance))<.0001) distance=Math.rint(distance);
        int potential=Mth.ceil((distance-p.getAttributeValue(Attributes.SAFE_FALL_DISTANCE))
            *multiplier*p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER));
        if (potential<=0) return false;
        var h=history(p);
        h.put(RECOVERY,new CompoundTag());
        f.sneak=0;
        f.walked=EventActivity.walking(p);
        WorldEvents.get(p.server).setDirty();
        sync(p,f,h,false);

        var level=p.serverLevel();
        double radius=radius(rank,distance);
        Wind.effect(level,p.position(),Wind.SHOCK,(int)Math.round(radius*100));
        level.playSound(null,p.blockPosition(),SoundEvents.MACE_SMASH_GROUND_HEAVY,SoundSource.PLAYERS,1.3f,.72f);
        int pushed = 0;
        for (var mob : level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius))) {
            if (mob==primary || !mob.isAlive() || !hostile(p,mob)) continue;
            double fraction=mob.distanceTo(p)/radius;
            if (fraction>=1 || !p.hasLineOfSight(mob)) continue;
            if (mob.hurt(p.damageSources().playerAttack(p),damage(rank,potential,fraction))) {
                var before = mob.getDeltaMovement();
                mob.knockback((.45+Math.min(1.15,distance*.055))*(1-fraction),p.getX()-mob.getX(),p.getZ()-mob.getZ());
                if (mob.getDeltaMovement().subtract(before).horizontalDistanceSqr() > 0) pushed++;
            }
        }
        if (pushed >= 3) EventGoal.MAKE_WAY.mastery(p);
        return true;
    }
}
