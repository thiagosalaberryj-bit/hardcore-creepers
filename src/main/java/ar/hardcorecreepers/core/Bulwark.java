package ar.hardcorecreepers.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetEnchantmentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

public final class Bulwark {
    public static final ResourceKey<Enchantment> KEY = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.fromNamespaceAndPath("hc5core", "bulwark"));

    static int level(ItemStack shield, Level world) {
        var enchantment = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(KEY);
        return Math.min(5, shield.getEnchantmentLevel(enchantment));
    }

    static int percent(int base, int level) {
        return Math.min(100, base + 5 * level);
    }

    static void block(LivingShieldBlockEvent event) {
        if (!event.getOriginalBlock() || !event.getBlocked()) return;
        var creeper = Core.managedExplosion(event.getDamageSource());
        var shield = event.getEntity().getUseItem();
        if (creeper == null || creeper.level().isClientSide || !shield.is(Items.SHIELD)) return;
        int blocked = percent(Core.combat(creeper).shieldBlock.get(), level(shield, creeper.level()));
        event.setBlockedDamage(event.getBlockedDamage() * (blocked / 100f));
    }

    // Vanilla's unrestricted trade and random enchantment tags would also offer level V.
    static void trades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.LIBRARIAN) {
            event.getTrades().get(3).add(new VillagerTrades.EnchantBookForEmeralds(10, 1, 4,
                TagKey.create(Registries.ENCHANTMENT, KEY.location())));
        }
    }

    static void loot(LootTableLoadEvent event) {
        if (!event.getKey().equals(BuiltInLootTables.SIMPLE_DUNGEON)
            && !event.getKey().equals(BuiltInLootTables.STRONGHOLD_LIBRARY)) return;
        var enchantment = event.getRegistries().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(KEY);
        event.getTable().addPool(LootPool.lootPool().name("hc5core_bulwark")
            .when(LootItemRandomChanceCondition.randomChance(.1f))
            .add(LootItem.lootTableItem(Items.BOOK).apply(new SetEnchantmentsFunction.Builder()
                .withEnchantment(enchantment, UniformGenerator.between(1, 4)))).build());
    }

    private Bulwark() {}
}
