package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Bulwark;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
abstract class EnchantmentHelperMixin {
    // Keep the fifth level for the anvil even with boosted enchanting power.
    @ModifyReturnValue(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static List<EnchantmentInstance> hc5$limitBulwark(List<EnchantmentInstance> candidates) {
        candidates.replaceAll(e -> e.level > 4 && e.enchantment.is(Bulwark.KEY)
            ? new EnchantmentInstance(e.enchantment, 4) : e);
        return candidates;
    }
}
