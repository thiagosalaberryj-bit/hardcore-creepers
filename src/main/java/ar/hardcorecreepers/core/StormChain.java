package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Remember the firing tick, shared by every projectile from a multishot volley. */
final class StormChain {
    private static final ResourceKey<Enchantment> CHAIN = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.parse("hc5core:cadena_de_tormenta"));
    private static final String FIRED = "hc5core:storm_volley";
    private static final String POWER = "hc5core:chain_rank";
    private static final String SHOOTER = "hc5core:chain_shooter";

    static void register(IEventBus bus) {
        bus.addListener(StormChain::fired);
        bus.addListener(EventPriority.LOWEST,StormChain::concentrate);
        bus.addListener(EventPriority.LOWEST,StormChain::impact);
    }

    private static void fired(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() || !(e.getLevel() instanceof ServerLevel level)
            || !(e.getEntity() instanceof AbstractArrow a) || !(a.getOwner() instanceof ServerPlayer p)) return;
        var weapon=a.getWeaponItem();
        if (weapon==null || !(a.shotFromCrossbow() || weapon.is(Items.BOW) && a.isCritArrow())) return;
        var enchant=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(CHAIN);
        int rank=weapon.getTagEnchantments().getLevel(enchant);
        if (rank<=0) return;
        a.getPersistentData().putInt(POWER,Math.min(3,rank));
        a.getPersistentData().putLong(FIRED,level.getGameTime());
        // A borrowed weapon still works. Mastery requires the original, eligible shooter at release.
        if (BestiaryGoals.eligible(p) && EventGoal.learned(p,WorldEvent.STORM))
            a.getPersistentData().putUUID(SHOOTER,p.getUUID());
    }

    private static boolean hostile(ServerPlayer p,LivingEntity mob) {
        return mob instanceof Enemy && !mob.isAlliedTo(p) && !p.isAlliedTo(mob)
            && mob.getControllingPassenger()!=p && !mob.isInvulnerable();
    }

    static boolean ready(CompoundTag history,long now,long fired) {
        return !history.contains("chainAt")
            || now-history.getLong("chainAt")>=50 && fired>history.getLong("chainVolley");
    }

    private record Charge(ServerPlayer player, CompoundTag data, int rank) {}

    private static Charge charged(DamageSource source,LivingEntity first) {
        if (!(source.getDirectEntity() instanceof AbstractArrow arrow)
            || !(source.getEntity() instanceof ServerPlayer p) || arrow.getOwner()!=p
            || p.level()!=arrow.level() || !hostile(p,first)) return null;
        var data=arrow.getPersistentData();
        int rank=Math.min(3,data.getInt(POWER));
        if (rank<=0 || !data.contains(FIRED)) return null;
        var history=WorldEvents.get(p.server).natural.player(p.getUUID());
        return ready(history,p.level().getGameTime(),data.getLong(FIRED)) ? new Charge(p,data,rank) : null;
    }

    private static List<LivingEntity> nearby(ServerPlayer p,LivingEntity from,List<LivingEntity> visited) {
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,from.getBoundingBox().inflate(6),
            m -> m.isAlive() && hostile(p,m) && !visited.contains(m) && from.distanceToSqr(m)<=36 && from.hasLineOfSight(m));
    }

    // Only the single-target bonus modifies the incoming hit, before absorption.
    private static void concentrate(LivingDamageEvent.Pre e) {
        if (e.getNewDamage()<=0) return;
        var first=e.getEntity();
        var charge=charged(e.getSource(),first);
        if (charge!=null && nearby(charge.player,first,List.of(first)).isEmpty())
            e.setNewDamage(e.getNewDamage()+charge.rank+1);
    }

    private static void impact(LivingDamageEvent.Post e) {
        // Post reports health damage after absorption. Lethal hits also count.
        if (e.getNewDamage()<=0) return;
        var first=e.getEntity();
        var charge=charged(e.getSource(),first);
        if (charge==null) return;
        var p=charge.player;
        var level=p.serverLevel();
        var data=charge.data;
        var state=WorldEvents.get(p.server);
        var history=state.natural.player(p.getUUID());
        history.putLong("chainAt",level.getGameTime());
        history.putLong("chainVolley",data.getLong(FIRED));
        state.setDirty();
        data.remove(POWER);
        List<LivingEntity> route=new ArrayList<>();
        route.add(first);
        for (int i=0;i<=charge.rank;i++) {
            var from=route.getLast();
            var next=nearby(p,from,route).stream().min(Comparator.comparingDouble(from::distanceToSqr)).orElse(null);
            if (next==null) break;
            route.add(next);
        }
        level.playSound(null,first.blockPosition(),EternalStorm.STRIKE,SoundSource.PLAYERS,.55f,1.7f);
        if (route.size()==1) {
            arc(level,first,first);
            return;
        }
        float damage=Math.min(6,e.getNewDamage()*.5f);
        int hits=1;
        for(int i=1;i<route.size();i++) {
            var to=route.get(i);
            arc(level,route.get(i-1),to);
            float before=to.getHealth();
            if(to.hurt(level.damageSources().indirectMagic(p,p),damage) && to.getHealth()<before) hits++;
        }
        if (hits>=3 && data.hasUUID(SHOOTER) && p.getUUID().equals(data.getUUID(SHOOTER)))
            EventGoal.CHAIN.mastery(p);
    }

    static void arc(ServerLevel level,LivingEntity from,LivingEntity to) {
        var start=from.getBoundingBox().getCenter();
        if(from==to) start=start.add(0,2.3,0);
        for(var p:level.players()) if(p.distanceToSqr(from)<80*80) Wind.signal(p,Wind.ARC,to.getId(),start);
    }
}
