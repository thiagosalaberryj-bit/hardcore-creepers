package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.EnchantedBookItem;

/** Rewards come exclusively from the server. Plan the entire inventory change before granting XP. */
final class GoalRewards {
    static boolean hasItems(int id) {
        return switch (id) {
            case 5, 6, 7, 9, 10, 11, 12, 13, 15, 16, 17, 18, 20, 21, 23, 24, 25, 27, 38, 39, 40, 42, 43 -> true;
            default -> false;
        };
    }

    private static ItemStack trident(ServerPlayer player) {
        var trident = new ItemStack(Items.TRIDENT);
        var enchants = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        trident.enchant(enchants.getOrThrow(Enchantments.LOYALTY), 3);
        trident.enchant(enchants.getOrThrow(Enchantments.UNBREAKING), 3);
        return trident;
    }

    static ItemStack collectible(ServerPlayer player, int id, CompoundTag award) {
        return switch (id) {
            case 7 -> Diploma.create(award);
            case 57 -> Diploma.certificate(award);
            case 38 -> Collectibles.DISC.toStack();
            case 39 -> Collectibles.painting();
            default -> Trophies.prize(player, id);
        };
    }

    private static List<ItemStack> items(ServerPlayer player, int id, CompoundTag award) {
        if (award.getBoolean("trophyPending")) return List.of(Trophies.prize(player, id));
        if (!award.getBoolean("items")) return List.of();
        return switch (id) {
            case 5, 20 -> List.of(new ItemStack(Items.EMERALD, 8));
            case 6 -> List.of(new ItemStack(Items.CREEPER_HEAD));
            case 7, 38, 39 -> List.of(collectible(player, id, award));
            case 9 -> List.of(new ItemStack(Items.GUNPOWDER, 16));
            case 10 -> List.of(new ItemStack(Items.GUNPOWDER, 32));
            case 11 -> List.of(new ItemStack(Items.EMERALD, 16));
            case 12 -> List.of(new ItemStack(Items.NETHERITE_INGOT, 1));
            case 13 -> List.of(new ItemStack(Items.NETHERITE_INGOT, 3), new ItemStack(Items.GUNPOWDER, 64));
            case 15 -> List.of(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(
                player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.BLAST_PROTECTION), 4)));
            case 16 -> List.of(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
            case 17 -> List.of(trident(player));
            case 18, 21 -> List.of(new ItemStack(Items.GOLDEN_APPLE, 5));
            case 23 -> List.of(new ItemStack(Items.NETHERITE_INGOT));
            case 24 -> List.of(new ItemStack(Items.TOTEM_OF_UNDYING));
            case 25 -> List.of(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(
                player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FEATHER_FALLING), 4)));
            case 27 -> List.of(new ItemStack(Items.EMERALD, 24));
            case 53, 54 -> List.of(new ItemStack(Items.LAPIS_LAZULI, 16));
            case 55 -> List.of(new ItemStack(Items.LAPIS_LAZULI, 24));
            case 56 -> List.of(new ItemStack(Items.LAPIS_LAZULI, 32));
            case 57 -> List.of(new ItemStack(Items.LAPIS_LAZULI, 64), collectible(player, id, award));
            case 60 -> List.of(Collectibles.THUNDER_DISC.toStack());
            case 58 -> List.of(new ItemStack(Items.WIND_CHARGE, 4));
            case 59 -> {
                var potion = net.minecraft.world.item.alchemy.PotionContents.createItemStack(
                    Items.POTION, net.minecraft.world.item.alchemy.Potions.LONG_NIGHT_VISION);
                yield List.of(potion, potion.copy());
            }
            case 42 -> List.of(new ItemStack(Items.ENDER_PEARL, 16));
            case 43 -> List.of(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
            case 40 -> List.of(Trophies.prize(player, 40), new ItemStack(Items.NETHER_STAR));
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
        int levels = award.getBoolean("paid") ? 0 : award.getInt("levels");
        award.putBoolean("paid", true);
        if (award.getBoolean("trophyPending")) {
            award.remove("trophyPending");
            award.putBoolean("trophyClaimed", true);
            Trophies.Scores.get(player.server).update(player, Trophies.variant(id), true);
        }
        for (int i = 0; i < plan.size(); i++)
            if (inventory.items.get(i) != plan.get(i)) inventory.setItem(i, plan.get(i));
        inventory.setChanged();
        if (levels > 0) player.giveExperienceLevels(levels);
        return true;
    }
}
