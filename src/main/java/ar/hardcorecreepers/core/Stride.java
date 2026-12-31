package ar.hardcorecreepers.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;

public final class Stride {
    private static final ResourceKey<Enchantment> POWER = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.parse("hc5core:zancada"));

    public static int rank(Player p) {
        var legs = p.getItemBySlot(EquipmentSlot.LEGS);
        if (legs.isEmpty() || !legs.isEnchanted()) return 0;
        var power = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(POWER);
        return Math.min(3, legs.getTagEnchantments().getLevel(power));
    }

    public static int bonusPercent(int rank) {
        return switch (rank) {
            case 1 -> 5;
            case 2 -> 10;
            case 3 -> 20;
            default -> 0;
        };
    }

    public static int active(Player p) {
        if (!p.isAlive() || p.isShiftKeyDown() || p.isCrouching() || p.isPassenger() || p.isSpectator()
            || p.isSwimming() || p.isInWaterOrBubble() || p.isInLava() || p.isFallFlying()
            || p.getAbilities().flying || p.onClimbable()) return 0;
        return rank(p);
    }

    private Stride() {}
}
