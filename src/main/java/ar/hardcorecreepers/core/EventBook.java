package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

/** The calendar includes previews. Only an actual encounter may award a power. */
final class EventBook {
    private record Quote(int revision, List<ItemStack> items) {}
    private static final WeakHashMap<ServerPlayer, Quote> quotes = new WeakHashMap<>();

    // Require a fresh confirmation after a server-side price change.
    static void invalidateQuotes() {
        quotes.replaceAll((player, quote) -> new Quote(quote.revision + 1, List.of()));
    }

    private static Holder<Enchantment> power(ServerPlayer player, WorldEvent event) {
        return player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(
            ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("hc5core:" + event.power())));
    }

    static void anvil(AnvilUpdateEvent event) {
        if (event.getRight().isEmpty() || !(event.getPlayer() instanceof ServerPlayer p)) return;
        for (var e : WorldEvent.values()) {
            if (event.getRight().getEnchantments().getLevel(power(p, e)) > 0
                || event.getRight().getOrDefault(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS,
                    net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).getLevel(power(p, e)) > 0) {
                event.setCanceled(true);
                return;
            }
        }
    }

    static void award(CompoundTag history, WorldEvent event) {
        String key = "learned_" + event.id();
        history.putInt(key, history.getInt(key) + 1);
    }

    private static int free(CompoundTag history, WorldEvent event) {
        return history.getInt("learned_" + event.id()) - history.getInt("used_" + event.id());
    }

    private static int maxRank(EventSettings.Options options, Holder<Enchantment> power) {
        return Math.min(options.ranks(), power.value().getMaxLevel());
    }

    private static int lapisSpace(ServerPlayer player) {
        int count = 0;
        var plain = new ItemStack(Items.LAPIS_LAZULI);
        for (var item : player.getInventory().items) {
            if (item.isEmpty()) return plain.getMaxStackSize();
            if (ItemStack.isSameItemSameComponents(plain, item)) count += item.getMaxStackSize() - item.getCount();
        }
        return count;
    }

    static CompoundTag snapshot(ServerPlayer player, VariantProfiles profiles, int day) {
        var clock = WorldEvents.get(player.server).natural;
        var history = clock.player(player.getUUID());
        var result = new CompoundTag();
        var ready = profiles.events.available(day, profiles);
        var wins = history.getCompound("wins");
        ready.removeIf(e -> !e.playable() || !EventCalendar.qualified(e, wins));
        var inv = player.getInventory();
        var items = new ArrayList<ItemStack>();
        for (int i = 0; i < inv.getContainerSize(); i++) items.add(inv.getItem(i));
        var quote = quotes.get(player);
        if (quote == null || !ItemStack.listMatches(quote.items, items)) {
            quote = new Quote(quote == null ? 1 : quote.revision + 1, items.stream().map(ItemStack::copy).toList());
            quotes.put(player, quote);
        }
        result.putInt("revision", quote.revision);
        result.putInt("xp", player.experienceLevel);
        result.putInt("lapis", inv.countItem(Items.LAPIS_LAZULI));
        int space = lapisSpace(player);
        for (var e : profiles.events.available(Integer.MAX_VALUE, profiles)) {
            String id = e.id();
            var page = new CompoundTag();
            result.put(id, page);
            for (var key : List.of("wins", "encounters", "deaths", "firstSeen", "lastWin", "firstWin"))
                page.putInt(key, history.getCompound(key).getInt(id));
            page.putBoolean("ready", ready.contains(e));
            if (e == WorldEvent.HORIZON) page.putInt("horizonPhase", clock.horizonPhase());
            if (page.getInt("encounters") > 0) {
                int copies = pictures(history, e);
                page.putInt("pictures", copies);
                var picture = Collectibles.landscape(e);
                page.putBoolean("room", room(player, picture));
                if (copies == 0) {
                    page.putInt("pictureDays", pictureDays(history, e, player.server.overworld().getDayTime()));
                    page.putBoolean("carryingPicture", carrying(player, e));
                }
            }
            page.putBoolean("active", clock.current() == e && clock.participating(player.getUUID()));
            var options = profiles.events.forEvent(e);
            // A recorded victory can predate the power. Share its payout with EventGoal
            // without teaching an enchantment or granting a relic from an old record.
            if (e.playable() && wins.getInt(id) > 0) {
                var reward = options.reward();
                page.putBoolean("claimed", history.getBoolean("claimed_" + id));
                page.putInt("bonusXp", reward.xp());
                page.putInt("bonusLapis", reward.lapis());
                page.putBoolean("space", space >= reward.lapis());
                page.putBoolean("claimAllowed", profiles.goals.rewards.get() && BestiaryGoals.eligible(player));
            }
            if (history.getInt("learned_" + id) <= 0) continue;
            page.putBoolean("learned", true);
            if (e == WorldEvent.HORIZON) page.putBoolean("magnetOff", history.getBoolean("magnetOff"));
            if (e.legendary()) {
                page.putInt("edition",history.getInt(StormCore.edition(e)));
                page.putString("coreSite",history.getString(StormCore.site(e)));
                page.putBoolean("coreRoom",inv.getFreeSlot()>=0);
            }
            page.putInt("free", free(history, e));
            var power = power(player, e);
            page.putInt("maxRank", maxRank(options, power));
            for (int i = 0; i < items.size(); i++) {
                var stack = items.get(i);
                if (stack.isEmpty() || !power.value().isSupportedItem(stack)) continue;
                int rank = stack.getEnchantments().getLevel(power);
                var piece = new CompoundTag();
                page.put("slot" + i, piece);
                piece.putInt("rank", rank);
                if (rank >= maxRank(options, power)) continue;
                var cost = options.price(rank, free(history, e));
                piece.putInt("xp", cost.xp());
                piece.putInt("lapis", cost.lapis());
            }
        }
        return result;
    }

    static int pictures(CompoundTag history, WorldEvent e) {
        return Math.max(0, history.getCompound("encounters").getInt(e.id()) - history.getInt("pictures_" + e.id()));
    }

    static int pictureDays(CompoundTag history, WorldEvent e, long now) {
        // Old saves have a withdrawal count but no timestamp. Allow their first replacement immediately.
        if (history.getInt("pictures_" + e.id()) <= 0) return -1;
        long next = history.getLong("pictureAfter_" + e.id());
        return (int) Math.ceilDiv(Math.max(0L, next - now), WorldDays.LENGTH);
    }

    static boolean canWithdraw(CompoundTag history, WorldEvent e, long now, boolean replace) {
        if (!replace) return pictures(history, e) > 0;
        return history.getCompound("encounters").getInt(e.id()) > 0 && pictures(history, e) == 0
            && pictureDays(history, e, now) == 0;
    }

    static void withdrawn(CompoundTag history, WorldEvent e, long now, boolean replace) {
        String key = "pictures_" + e.id();
        if (!replace) history.putInt(key, history.getInt(key) + 1);
        history.putLong("pictureAfter_" + e.id(), now + WorldDays.WEEK);
    }

    private static boolean carrying(ServerPlayer player, WorldEvent event) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (Collectibles.isLandscape(inv.getItem(i), event)) return true;
        return Collectibles.isLandscape(player.containerMenu.getCarried(), event);
    }

    private static boolean room(ServerPlayer player, ItemStack stack) {
        var inv = player.getInventory();
        return inv.getFreeSlot() >= 0 || inv.getSlotWithRemainingSpace(stack) >= 0;
    }

    static boolean claimVictory(ServerPlayer p, VariantProfiles profiles, WorldEvent e) {
        var world = WorldEvents.get(p.server);
        var history = world.natural.player(p.getUUID());
        if (!e.playable() || history.getBoolean("claimed_" + e.id()) || history.getCompound("wins").getInt(e.id()) <= 0) return false;
        var reward = profiles.events.forEvent(e).reward();
        if (lapisSpace(p) < reward.lapis()) return false;
        history.putBoolean("claimed_" + e.id(), true);
        p.giveExperienceLevels(reward.xp());
        if (reward.lapis() > 0) p.getInventory().add(new ItemStack(Items.LAPIS_LAZULI, reward.lapis()));
        world.setDirty();
        p.getInventory().setChanged();
        p.inventoryMenu.broadcastChanges();
        return true;
    }

    static boolean submit(ServerPlayer p, VariantProfiles profiles, int event, int slot, int revision, int rank) {
        if (event < 0 || event >= WorldEvent.values().length || !p.isAlive() || p.isSpectator()
            || !p.isHolding(Bestiary.BOOK.get())) return false;
        var e = WorldEvent.values()[event];
        if (!profiles.events.available(Integer.MAX_VALUE, profiles).contains(e)) return false;
        var options = profiles.events.forEvent(e);
        var world = WorldEvents.get(p.server);
        var history = world.natural.player(p.getUUID());
        var inv = p.getInventory();
        if (slot == -2 || slot == -5) {
            long now = p.server.overworld().getDayTime();
            boolean replace = slot == -5;
            var picture = Collectibles.landscape(e);
            if (!canWithdraw(history, e, now, replace) || replace && carrying(p, e)
                || !room(p, picture) || !inv.add(picture)) return false;
            withdrawn(history, e, now, replace);
        } else if (slot == -1) {
            return profiles.goals.rewards.get() && BestiaryGoals.eligible(p) && claimVictory(p, profiles, e);
        } else if (history.getInt("learned_" + e.id()) <= 0) return false;
        else if (slot == -4 && e == WorldEvent.HORIZON) {
            history.putBoolean("magnetOff", rank == 0);
        } else if (slot == -3 && e.legendary()) {
            if (!StormCore.claim(p,history,revision,e)) return false;
        } else {
            var quote = quotes.get(p);
            if (quote == null || quote.revision != revision || slot < 0 || slot >= quote.items.size()) return false;
            var stack = inv.getItem(slot);
            var power = power(p, e);
            int current = stack.getEnchantments().getLevel(power);
            if (stack.isEmpty() || !ItemStack.matches(stack, quote.items.get(slot))
                || !power.value().isSupportedItem(stack) || current != rank
                || current < 0 || current >= maxRank(options, power)) return false;
            // Clients acknowledge the old rank. They never choose the resulting rank.
            int next = current + 1;
            var cost = options.price(current, free(history, e));
            if (p.experienceLevel < cost.xp() || inv.countItem(Items.LAPIS_LAZULI) < cost.lapis()) return false;
            var upgraded = stack.copy();
            net.minecraft.world.item.enchantment.EnchantmentHelper.updateEnchantments(upgraded, ench -> ench.set(power, next));
            if (upgraded.getEnchantments().getLevel(power) != next) return false;
            if (cost.xp() == 0) {
                String key = "used_" + e.id();
                history.putInt(key, history.getInt(key) + 1);
            } else {
                p.giveExperienceLevels(-cost.xp());
                int remaining = cost.lapis();
                for (int i = 0; remaining > 0 && i < inv.getContainerSize(); i++)
                    if (inv.getItem(i).is(Items.LAPIS_LAZULI)) remaining -= inv.removeItem(i, remaining).getCount();
            }
            inv.setItem(slot, upgraded);
            quotes.put(p, new Quote(revision + 1, List.of()));
        }
        world.setDirty();
        inv.setChanged();
        p.inventoryMenu.broadcastChanges();
        return true;
    }
}
