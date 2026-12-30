package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Bulwark;
import ar.hardcorecreepers.core.Core;
import ar.hardcorecreepers.core.GlobalCombat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
abstract class EnchantmentHelperMixin {
    // Blast Protection normally contributes two points per level. Keep one before
    // vanilla's cap. The specialized part is applied once after armor in Core.
    @ModifyReturnValue(method = "getDamageProtection", at = @At("RETURN"))
    private static float hc5$blastProtection(float points, ServerLevel level, LivingEntity victim, DamageSource source) {
        if (points <= 0 || !(victim instanceof ServerPlayer player) || Core.managedExplosion(source) == null)
            return points;
        return Math.max(0, points - GlobalCombat.blastLevels(player));
    }

    // Keep the fifth level for the anvil even with boosted enchanting power.
    @ModifyReturnValue(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static List<EnchantmentInstance> hc5$limitBulwark(List<EnchantmentInstance> candidates) {
        candidates.replaceAll(e -> e.level > 4 && e.enchantment.is(Bulwark.KEY)
            ? new EnchantmentInstance(e.enchantment, 4) : e);
        return candidates;
    }
}
