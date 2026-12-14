package ar.hardcorecreepers.core.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ShieldItem.class)
abstract class ShieldItemMixin extends Item {
    private ShieldItemMixin(Properties properties) { super(properties); }

    @Override
    public int getEnchantmentValue() {
        return this == Items.SHIELD ? 10 : super.getEnchantmentValue();
    }
}
