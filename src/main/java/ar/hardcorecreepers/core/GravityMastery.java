package ar.hardcorecreepers.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Block reach is a chest-slot attribute. Only the optional pickup assistance runs here. */
final class GravityMastery {
    private static final ResourceKey<Enchantment> POWER = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.parse("hc5core:dominio_gravitatorio"));
    private static final String DROPPED = "hc5core:tossed";

    static void register(IEventBus bus) {
        bus.addListener(GravityMastery::tick);
        bus.addListener((ItemTossEvent e) -> {
            if (e.getPlayer() instanceof ServerPlayer p)
                e.getEntity().getPersistentData().putUUID(DROPPED, p.getUUID());
        });
    }

    private static int radius(ServerPlayer p) {
        var armor = p.getItemBySlot(EquipmentSlot.CHEST);
        if (!armor.isEnchanted()) return 0;
        var power = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(POWER);
        int rank = armor.getTagEnchantments().getLevel(power);
        return rank == 0 ? 0 : 2 + 2 * Math.min(3, rank);
    }

    static void tick(EntityTickEvent.Post event) {
        var drop = event.getEntity();
        if (!(drop instanceof ItemEntity || drop instanceof ExperienceOrb)
            || !(drop.level() instanceof ServerLevel level) || !drop.isAlive()) return;
        // The nearest player retains priority. Never transfer the stack or XP here:
        // the ordinary pickup still checks permissions, cooldowns and mod hooks.
        var nearest = level.getNearestPlayer(drop, 8);
        if (drop instanceof ItemEntity item) {
            var tag = item.getPersistentData();
            if (tag.hasUUID(DROPPED)) {
                var owner = level.getPlayerByUUID(tag.getUUID(DROPPED));
                if (owner instanceof ServerPlayer p) {
                    int range = radius(p);
                    if (p.distanceToSqr(item) > (range == 0 ? 64 : range * range)) tag.remove(DROPPED);
                    else if (nearest == p) return;
                }
            }
            if (item.hasPickUpDelay() || item.getTarget() != null && (nearest == null || !item.getTarget().equals(nearest.getUUID()))) return;
        }
        if (!(nearest instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator()) return;
        int range = radius(p);
        if (range == 0 || p.distanceToSqr(drop) > range * range
            || WorldEvents.get(p.server).natural.player(p.getUUID()).getBoolean("magnetOff")) return;
        var inv = p.getInventory();
        if (drop instanceof ItemEntity item && inv.getFreeSlot() < 0 && inv.getSlotWithRemainingSpace(item.getItem()) < 0) return;
        var center = drop.getBoundingBox().getCenter();
        var target = p.getBoundingBox().getCenter();
        if (level.clip(new ClipContext(center, target, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, drop)).getType() != HitResult.Type.MISS) return;
        var delta = target.subtract(center);
        if (delta.lengthSqr() < .25) return;
        drop.setDeltaMovement(drop.getDeltaMovement().scale(.55).add(delta.normalize().scale(.21)));
        drop.hasImpulse = true;
    }
}
