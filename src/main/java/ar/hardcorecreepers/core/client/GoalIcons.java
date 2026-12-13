package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Bestiary;
import ar.hardcorecreepers.core.Collectibles;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

/** UI-only stacks. The three secrets share the same lock. */
final class GoalIcons {
    private static final ItemStack[] CACHE = new ItemStack[44];

    static ItemStack at(int goal) {
        int id = Math.clamp(goal, 0, 43);
        if (CACHE[id] == null) {
            var icon = switch (id) {
                case 38 -> Collectibles.DISC.toStack();
                case 39 -> Collectibles.painting();
                case 40 -> new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("hc5core:trophy_tempestad_gold")));
                default -> Bestiary.BOOK.toStack();
            };
            if (id < 38 || id > 40) icon.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(id == 0 ? 38 : id));
            CACHE[id] = icon;
        }
        return CACHE[id];
    }
}
