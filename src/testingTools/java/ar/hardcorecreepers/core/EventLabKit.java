package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Prepare the entire exchange on copies. Never use Inventory.add (can drop or discard overflow). */
enum EventLabKit {
    PROTECTION("Protección IV"),
    MIXED("Explosiones IV en pantalones"),
    BLAST("Explosiones IV en todo");

    final String label;
    EventLabKit(String label) { this.label = label; }

    private static final String MARK = "hc5_event_lab_gear";
    private static final int BAG = Inventory.INVENTORY_SIZE;
    private static final List<Item> ARMOR = List.of(Items.NETHERITE_BOOTS, Items.NETHERITE_LEGGINGS,
        Items.NETHERITE_CHESTPLATE, Items.NETHERITE_HELMET);

    boolean equip(ServerPlayer player) {
        var inventory = player.getInventory();
        var slots = new ArrayList<ItemStack>();
        for (int i = 0; i < inventory.getContainerSize(); i++) slots.add(inventory.getItem(i).copy());
        var registry = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        if (!prepare(slots, registry)) return false;
        player.stopUsingItem();
        for (int i = 0; i < slots.size(); i++)
            if (!ItemStack.matches(inventory.getItem(i), slots.get(i))) inventory.setItem(i, slots.get(i));
        inventory.setChanged();
        player.inventoryMenu.broadcastChanges();
        EventLab.restoreHealth(player);
        return true;
    }

    boolean prepare(List<ItemStack> slots, Registry<Enchantment> registry) {
        // Preserve weapon positions even when the player rearranges the hotbar.
        int sword = -1, bow = -1;
        for (int i = 0; i < slots.size(); i++) {
            var stack = slots.get(i);
            if (!stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(MARK)) continue;
            if (i < BAG && stack.is(Items.NETHERITE_SWORD)) sword = i;
            if (i < BAG && stack.is(Items.BOW)) bow = i;
            slots.set(i, ItemStack.EMPTY);
        }
        if (sword >= 0) slots.set(sword, gear(registry, Items.NETHERITE_SWORD, Enchantments.SHARPNESS, 5));
        if (bow >= 0) slots.set(bow, gear(registry, Items.BOW, Enchantments.POWER, 5));
        if (sword < 0 && !store(slots, gear(registry, Items.NETHERITE_SWORD, Enchantments.SHARPNESS, 5))) return false;
        if (bow < 0 && !store(slots, gear(registry, Items.BOW, Enchantments.POWER, 5))) return false;
        // Displaced personal armor or offhand items go into the bag intact.
        for (int i = BAG; i <= Inventory.SLOT_OFFHAND; i++) {
            if (!store(slots, slots.get(i))) return false;
            if (i == Inventory.SLOT_OFFHAND) slots.set(i, gear(registry, Items.SHIELD, Bulwark.KEY, 5));
            else {
                Item item = ARMOR.get(i - BAG);
                boolean blast = this == BLAST || this == MIXED && item == Items.NETHERITE_LEGGINGS;
                slots.set(i, gear(registry, item, blast ? Enchantments.BLAST_PROTECTION : Enchantments.PROTECTION, 4));
            }
        }
        return refill(slots, Items.GOLDEN_CARROT, 64) && refill(slots, Items.GOLDEN_APPLE, 32)
            && refill(slots, Items.ENDER_PEARL, 16) && refill(slots, Items.ARROW, 192);
    }

    private static ItemStack gear(Registry<Enchantment> registry, Item item, ResourceKey<Enchantment> key, int level) {
        var stack = new ItemStack(item);
        stack.enchant(registry.getHolderOrThrow(key), level);
        stack.enchant(registry.getHolderOrThrow(Enchantments.UNBREAKING), 3);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(MARK, true));
        return stack;
    }

    private static boolean refill(List<ItemStack> slots, Item item, int missing) {
        for (int i = 0; i < BAG; i++) if (slots.get(i).is(item)) missing -= slots.get(i).getCount();
        return missing <= 0 || store(slots, new ItemStack(item, missing));
    }

    private static boolean store(List<ItemStack> slots, ItemStack stack) {
        for (int i = 0; i < BAG && !stack.isEmpty(); i++) {
            var target = slots.get(i);
            if (ItemStack.isSameItemSameComponents(target, stack)) {
                int count = Math.min(stack.getCount(), Math.max(0, target.getMaxStackSize() - target.getCount()));
                target.grow(count);
                stack.shrink(count);
            }
        }
        for (int i = 0; i < BAG && !stack.isEmpty(); i++)
            if (slots.get(i).isEmpty()) slots.set(i, stack.split(stack.getMaxStackSize()));
        return stack.isEmpty();
    }
}
