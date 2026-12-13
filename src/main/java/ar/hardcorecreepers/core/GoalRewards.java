package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.EnchantedBookItem;

/** Rewards come exclusively from the server. Plan the entire inventory change before granting XP. */
final class GoalRewards {
    static boolean hasItems(int id) {
        return switch (id) {
            case 5, 6, 7, 9, 10, 11, 12, 13, 15, 16, 18, 20, 21, 23, 24, 25, 27 -> true;
            default -> false;
        };
    }

    private static ItemStack certificate(CompoundTag award) {
        var item = new ItemStack(Items.WRITTEN_BOOK);
        var title = Component.translatable("hc5core.book.certificate");
        var page = title.copy().append("\n\n").append(award.getString("owner")).append("\n\n")
            .append(Component.translatable("hc5core.book.level", award.getLong("day"))).append("\n")
            .append(Component.translatable("hc5core.profile." + award.getString("profile"))).append("\n\n")
            .append(Component.translatable("hc5core.book.kills")).append(" " + award.getLong("kills") + "\n")
            .append(Component.translatable("hc5core.book.deaths")).append(" " + award.getLong("deaths"));
        item.set(DataComponents.CUSTOM_NAME, title);
        item.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Hardcore Creepers"),
            award.getString("owner"), 0, List.of(Filterable.passThrough(page)), true));
        return item;
    }

    private static List<ItemStack> items(ServerPlayer player, int id, CompoundTag award) {
        if (!award.getBoolean("items")) return List.of();
        return switch (id) {
            case 5 -> List.of(new ItemStack(Items.EMERALD, 5));
            case 6 -> List.of(new ItemStack(Items.CREEPER_HEAD));
            case 7 -> List.of(certificate(award));
            case 9 -> List.of(new ItemStack(Items.GUNPOWDER, 16));
            case 10 -> List.of(new ItemStack(Items.GUNPOWDER, 32));
            case 11 -> List.of(new ItemStack(Items.EMERALD, 10));
            case 12 -> List.of(new ItemStack(Items.DIAMOND, 3));
            case 13 -> List.of(new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.GUNPOWDER, 64));
            case 15 -> List.of(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(
                player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.BLAST_PROTECTION), 4)));
            case 16, 21 -> List.of(new ItemStack(Items.GOLDEN_APPLE));
            case 18 -> List.of(new ItemStack(Items.GOLDEN_APPLE, 2));
            case 20 -> List.of(new ItemStack(Items.EMERALD, 5));
            case 23 -> List.of(new ItemStack(Items.DIAMOND, 2));
            case 24 -> List.of(new ItemStack(Items.TOTEM_OF_UNDYING));
            case 25 -> List.of(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(
                player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FEATHER_FALLING), 4)));
            case 27 -> List.of(new ItemStack(Items.EMERALD, 15));
            default -> List.of();
        };
    }

    static boolean give(ServerPlayer player, int id, CompoundTag award) {
        var inventory = player.getInventory();
        var plan = new ArrayList<>(inventory.items);
        for (var gift : items(player, id, award)) {
            int remaining = gift.getCount();
            // Merge first so that a full backpack with space in one stack still works.
            for (int pass = 0; pass < 2 && remaining > 0; pass++) {
                for (int slot = 0; slot < plan.size() && remaining > 0; slot++) {
                    var current = plan.get(slot);
                    if (pass == 0 ? !ItemStack.isSameItemSameComponents(current, gift) : !current.isEmpty()) continue;
                    int amount = Math.min(remaining, gift.getMaxStackSize() - current.getCount());
                    if (amount <= 0) continue;
                    plan.set(slot, gift.copyWithCount(current.getCount() + amount));
                    remaining -= amount;
                }
            }
            if (remaining > 0) return false;
        }
        award.putBoolean("paid", true);
        for (int i = 0; i < plan.size(); i++)
            if (inventory.items.get(i) != plan.get(i)) inventory.setItem(i, plan.get(i));
        inventory.setChanged();
        int levels = award.getInt("levels");
        if (levels > 0) player.giveExperienceLevels(levels);
        return true;
    }
}
