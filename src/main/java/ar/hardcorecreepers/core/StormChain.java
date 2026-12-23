package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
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

    static void register(IEventBus bus) {
        bus.addListener(StormChain::fired);
        bus.addListener(EventPriority.LOWEST,StormChain::impact);
    }

    private static void fired(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() || !(e.getLevel() instanceof ServerLevel level)
            || !(e.getEntity() instanceof AbstractArrow a) || !(a.getOwner() instanceof ServerPlayer)) return;
        var weapon=a.getWeaponItem();
        if (weapon==null || !(a.shotFromCrossbow() || weapon.is(Items.BOW) && a.isCritArrow())) return;
        var enchant=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(CHAIN);
        int rank=weapon.getEnchantments().getLevel(enchant);
        if (rank<=0) return;
        a.getPersistentData().putInt(POWER,Math.min(3,rank));
        a.getPersistentData().putLong(FIRED,level.getGameTime());
    }

    private static boolean hostile(ServerPlayer p,LivingEntity mob) {
        return mob instanceof Enemy && mob.isAlive() && !mob.isAlliedTo(p) && !p.isAlliedTo(mob)
            && mob.getControllingPassenger()!=p && !mob.isInvulnerable();
    }

    private static void impact(LivingDamageEvent.Pre e) {
        if (!(e.getSource().getDirectEntity() instanceof AbstractArrow arrow)
            || !(arrow.getOwner() instanceof ServerPlayer p) || !(arrow.level() instanceof ServerLevel level)
            || p.level()!=level || e.getNewDamage()<=0 || !hostile(p,e.getEntity())) return;
        int rank=arrow.getPersistentData().getInt(POWER);
        if (rank<=0) return;
        var state=WorldEvents.get(p.server);
        var history=state.natural.player(p.getUUID());
        long now=level.getGameTime(), fired=arrow.getPersistentData().getLong(FIRED);
        if (history.contains("chainAt") && (now-history.getLong("chainAt")<50 || fired<=history.getLong("chainVolley"))) return;
        history.putLong("chainAt",now);
        history.putLong("chainVolley",fired);
        state.setDirty();
        arrow.getPersistentData().remove(POWER);
        LivingEntity first=e.getEntity();
        List<LivingEntity> route=new ArrayList<>();
        route.add(first);
        for (int i=0;i<=rank;i++) {
            var from=route.getLast();
            var next=level.getEntitiesOfClass(LivingEntity.class,from.getBoundingBox().inflate(6),
                m -> hostile(p,m) && !route.contains(m) && from.distanceToSqr(m)<=36 && from.hasLineOfSight(m))
                .stream().min(Comparator.comparingDouble(m -> from.distanceToSqr(m))).orElse(null);
            if (next==null) break;
            route.add(next);
        }
        level.playSound(null,first.blockPosition(),EternalStorm.STRIKE,SoundSource.PLAYERS,.55f,1.7f);
        if (route.size()==1) {
            e.setNewDamage(e.getNewDamage()+rank+1);
            arc(level,first,first);
            return;
        }
        float damage=Math.min(6,e.getNewDamage()*.5f);
        int hits=1;
        for(int i=1;i<route.size();i++) {
            var to=route.get(i);
            arc(level,route.get(i-1),to);
            if(to.hurt(level.damageSources().indirectMagic(p,p),damage)) hits++;
        }
        if (hits>=3 && history.getInt("learned_storm")>0 && !history.getBoolean("chainMaster")) {
            history.putBoolean("chainMaster",true);
            p.giveExperienceLevels(6);
            var lapis=new net.minecraft.world.item.ItemStack(Items.LAPIS_LAZULI,24);
            if (!p.getInventory().add(lapis)) p.drop(lapis,false);
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("hc5core.events.chainMaster"));
            goal(p,"three_targets");
        }
    }

    static void goal(ServerPlayer p,String path) {
        var goal=p.server.getAdvancements().get(ResourceLocation.parse("hc5core:events/"+path));
        if (goal!=null) p.getAdvancements().award(goal,"done");
    }

    static void arc(ServerLevel level,LivingEntity from,LivingEntity to) {
        var start=from.getBoundingBox().getCenter();
        if(from==to) start=start.add(0,2.3,0);
        for(var p:level.players()) if(p.distanceToSqr(from)<80*80) Wind.signal(p,Wind.ARC,to.getId(),start);
    }
}
