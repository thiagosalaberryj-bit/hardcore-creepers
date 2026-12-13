package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Bestiary;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

/** UI-only stacks. The three secrets share the same lock. */
final class GoalIcons {
    private static final ItemStack[] CACHE = new ItemStack[39];

    static ItemStack at(int goal) {
        int id = Math.clamp(goal, 1, 38);
        if (CACHE[id] == null) {
            var icon = Bestiary.BOOK.toStack();
            icon.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(id));
            CACHE[id] = icon;
        }
        return CACHE[id];
    }
}
