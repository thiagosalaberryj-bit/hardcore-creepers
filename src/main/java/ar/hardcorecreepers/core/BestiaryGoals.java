package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Server-owned progress. The book item carries neither rewards nor player state. */
final class BestiaryGoals {
    private static final String KEY = "hc5core:achievements";
    private static final String SHOT = "hc5core:shot";
    private static final String ARMORED = "hc5core:armored_";
    private static VariantProfiles profiles;
    private static GoalSettings config;

    static void register(IEventBus bus, VariantProfiles settings) {
        profiles = settings;
        config = settings.goals;
        SurvivalChallenges.register(bus, settings);
        SecretGoals.register(bus, profiles);
        bus.addListener(BestiaryGoals::crafted);
        bus.addListener(BestiaryGoals::shot);
        bus.addListener(BestiaryGoals::damage);
        bus.addListener(BestiaryGoals::pursuit);
        bus.addListener(BestiaryGoals::tick);
        bus.addListener(BestiaryGoals::login);
    }

    static VariantProfiles settings() { return profiles; }

    static boolean eligible(ServerPlayer player) {
        return !(player instanceof FakePlayer) && !player.isSpectator()
            && (!player.isCreative() || config.creative.get())
            && (config.laboratory.get() || Core.read(player.server.getScoreboard(), "#lab", 0) != 1);
    }

    // Do this before recording new events. The old diary has no game mode or lab metadata.
    static CompoundTag ledger(ServerPlayer player) {
        var diary = Bestiary.journal(player);
        var root = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        var state = root.getCompound(KEY);
        if (state.getBoolean("survivalImported")) return state;
        boolean fresh = !root.contains(KEY);
        for (Variant v : Variant.values()) {
            String key = v.getSerializedName();
            var entry = diary.getCompound(key);
            if (fresh && Bestiary.stage(entry) > 0) state.putInt(key, entry.getInt("kills"));
        }
        if (fresh) state.putBoolean("crafted", player.getStats().getValue(Stats.ITEM_CRAFTED.get(Bestiary.BOOK.get())) > 0);
        state.putBoolean("survivalImported", true);
        root.put(KEY, state);
        return state;
    }

    private static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            var state = ledger(player);
            if (eligible(player)) {
                update(player, state);
                EventGoal.sync(player, profiles);
            }
        }
    }

    private static void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getCrafting().is(Bestiary.BOOK.get())) {
            var state = ledger(player);
            if (!eligible(player)) return;
            boolean first = !state.contains("1");
            state.putBoolean("crafted", true);
            update(player, state);
            if (first) EventGoal.sync(player, profiles);
        }
    }

    static void encounter(ServerPlayer player, Variant variant, Creeper mob, boolean kill, boolean death) {
        var state = ledger(player);
        if (death) resetStreak(state);
        String id = variant.getSerializedName();
        if (!kill && !death && state.contains(id)) return;
        if (!eligible(player) || (mob != null && mob.getTags().contains("hc4_test") && !config.laboratory.get())) return;
        state.putInt(id, state.getInt(id) + (kill ? 1 : 0));
        if (kill) {
            state.putInt("streak", state.getInt("streak") + 1);
            if (variant != Variant.NORMAL) state.putBoolean("streakSpecial", true);
        }
        update(player, state);
    }

    private static void resetStreak(CompoundTag state) {
        state.remove("streak");
        state.remove("streakSpecial");
    }

    private static boolean armored(ServerPlayer player) {
        for (var stack : player.getArmorSlots()) if (!stack.isEmpty()) return true;
        return false;
    }

    private static void pursuit(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Creeper mob && mob.getTarget() instanceof ServerPlayer target
            && mob.getTags().contains("hc4_demoledor") && armored(target))
            mob.getPersistentData().putBoolean(ARMORED + target.getStringUUID(), true);
    }

    private static void damage(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0) return;
        if (event.getEntity() instanceof ServerPlayer victim && event.getSource().getEntity() instanceof Creeper source
            && source.getTags().contains("hc4_kamikaze"))
            WorldEvents.get(victim.server).sand.struck(source, victim.getUUID());
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow && !(arrow instanceof ThrownTrident)
            && event.getSource().getEntity() instanceof ServerPlayer p && arrow.getOwner() == p
            && event.getEntity() instanceof net.minecraft.world.entity.monster.Enemy
            && !event.getEntity().isAlliedTo(p) && !p.isAlliedTo(event.getEntity())
            && event.getEntity().getControllingPassenger() != p) {
            var shot = arrow.getPersistentData().getCompound(SHOT);
            if (galeHit(shot, p.getUUID(), event.getEntity().position()))
                EventGoal.AIR_SHOT.mastery(p);
        }
        if (event.getEntity() instanceof ServerPlayer player && Bestiary.creeperDamage(player, event.getSource()))
            resetStreak(ledger(player));
        if (event.getEntity() instanceof Creeper mob && mob.getTags().contains("hc4_demoledor")
            && event.getSource().getEntity() instanceof ServerPlayer attacker && armored(attacker))
            mob.getPersistentData().putBoolean(ARMORED + attacker.getStringUUID(), true);
    }

    static boolean galeHit(CompoundTag shot, UUID player, Vec3 target) {
        return shot.getBoolean("gale") && shot.hasUUID("shooter") && player.equals(shot.getUUID("shooter"))
            && target.distanceToSqr(shot.getDouble("x"), shot.getDouble("y"), shot.getDouble("z")) >= 100;
    }

    private static void shot(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.getLevel().isClientSide() || !(event.getEntity() instanceof Projectile projectile)
            || !(projectile.getOwner() instanceof ServerPlayer player) || !eligible(player)) return;
        var shot = new CompoundTag();
        shot.putUUID("shooter", player.getUUID());
        if (Wind.afterGale(player) && EventGoal.learned(player, WorldEvent.SAND)) shot.putBoolean("gale", true);
        shot.putDouble("x", player.getX());
        shot.putDouble("y", player.getY());
        shot.putDouble("z", player.getZ());
        projectile.getPersistentData().put(SHOT, shot);
    }

    static void kill(ServerPlayer player, Creeper mob, DamageSource source) {
        if (!eligible(player) || (mob.getTags().contains("hc4_test") && !config.laboratory.get())) return;
        var state = ledger(player);
        if (!profiles.enabled(Variant.of(mob.getTags()).getSerializedName())) return;
        if (source.getDirectEntity() instanceof Projectile projectile) {
            var shot = projectile.getPersistentData().getCompound(SHOT);
            boolean own = shot.hasUUID("shooter") && player.getUUID().equals(shot.getUUID("shooter"));
            if (own) {
                double distance = mob.distanceToSqr(shot.getDouble("x"), shot.getDouble("y"), shot.getDouble("z"));
                state.putInt("range", Math.max(state.getInt("range"), (int) Math.sqrt(distance)));
            }
        }
        var variant = Variant.of(mob.getTags());
        if (variant == Variant.DEMOLEDOR && source.is(DamageTypes.PLAYER_ATTACK)
            && source.getDirectEntity() == player && player.getMainHandItem().is(ItemTags.SWORDS)
            && !armored(player) && !mob.getPersistentData().getBoolean(ARMORED + player.getStringUUID()))
            state.putBoolean("swordDuel", true);
        if (variant == Variant.TEMPESTAD && (mob.isIgnited() || mob.getSwellDir() > 0))
            state.putBoolean("stormFuse", true);
        if (variant == Variant.SINGULARIDAD) Singularity.kill(player, mob, source, state);
        SurvivalChallenges.kill(player, mob, state);
    }

    static boolean studied(CompoundTag state, Variant variant) {
        return state.getInt(variant.getSerializedName()) >= profiles.studyKills.get();
    }

    private record Progress(int[] counts, BestiaryRoster roster) {}

    private static Progress progress(ServerPlayer player, CompoundTag state) {
        var roster = profiles.roster();
        int seen = 0, studied = 0, kills = 0, specials = 0;
        for (Variant v : Variant.values()) {
            String id = v.getSerializedName();
            if (!state.contains(id)) continue;
            int count = state.getInt(id);
            kills += count;
            if (!roster.includes(v)) continue;
            if (v != Variant.NORMAL) specials++;
            seen++;
            if (count >= profiles.studyKills.get()) studied++;
        }
        int[] result = java.util.Arrays.copyOf(new int[]{0, state.getBoolean("crafted") ? 1 : 0, specials,
            seen, studied, studied, seen, studied, kills, kills, kills, kills, kills, kills,
            state.getInt("range"), state.getBoolean("swordDuel") ? 1 : 0, state.getInt("streak"), state.getBoolean("stormFuse") ? 1 : 0}, GoalSettings.COUNT + 1);
        SurvivalChallenges.progress(player, state, result, roster);
        return new Progress(result, roster);
    }

    private static int targetFor(int id, BestiaryRoster roster, Variant alternative) {
        if (id == 25) return roster.nightTarget();
        int target = alternative == null ? config.target(id) : 5;
        return id >= 3 && id <= 7 ? Math.min(target, roster.size()) : target;
    }

    static Component objective(ServerPlayer player, int id) {
        var roster = profiles.roster();
        var task = taskText(player, roster, id);
        if (id == 1) {
            int regular = 0, secrets = 0;
            for (int i = 1; i <= GoalSettings.COUNT; i++) if (roster.visible(i)) {
                if (i >= 38 && i <= 40) secrets++;
                else regular++;
            }
            var history = WorldEvents.get(player.server).natural.player(player.getUUID());
            int mask = EventGoal.bookMask(history, profiles);
            regular += (int)EventGoal.bookIds(mask, false).count();
            secrets += (int)EventGoal.bookIds(mask, true).count();
            return task.copy().append("\n").append(Component.translatable("hc5core.book.treeSummary", regular, secrets));
        }
        if (BestiaryRoster.challenge(id) && id != 28)
            return Component.translatable("hc5core.book.studyFirst",
                Component.translatable("hc5core.variant." + BestiaryRoster.variant(id).getSerializedName()))
                .append(" ").append(task);
        return task;
    }

    private static Component taskText(ServerPlayer player, BestiaryRoster roster, int id) {
        var variant = SurvivalChallenges.alternative(player, id);
        int target = targetFor(id, roster, variant);
        String key = "hc5core.book.";
        if (id == 40 && (!config.trophies.get() || !config.items.get()))
            return Component.translatable(key + "noMuseum");
        if (variant != null) return Component.translatable(key + "alternative",
            Component.translatable("hc5core.variant." + variant.getSerializedName()), target);
        if (id == 16 && roster.specials() == 0) return Component.translatable(key + "normalStreak", target);
        if (id == 39) return Component.translatable(key + "groupPhoto", roster.photoTarget());
        return Component.translatable(key + "goal." + id + ".task", target);
    }

    private record Requirement(int target, int count, Variant alternative) {
        static Requirement forGoal(ServerPlayer player, CompoundTag state, int id, Progress progress) {
            var variant = SurvivalChallenges.alternative(player, id);
            int target = targetFor(id, progress.roster, variant);
            int count = variant == null ? progress.counts[id] : state.getInt(variant.getSerializedName());
            // Reserve the last step for a special. Extra normal kills keep the streak alive.
            if (id == 16 && progress.roster.specials() > 0 && !state.getBoolean("streakSpecial")) count = Math.min(count, target - 1);
            if (Trophies.challenge(id)) {
                if (!studied(state, Trophies.variant(id))) count = 0;
                else if (id == 28 || variant != null) count -= profiles.studyKills.get();
            }
            return new Requirement(target, Math.max(0, count), variant);
        }

        void describe(int id, CompoundTag tag) {
            tag.putInt("levels", config.levels(id));
            tag.putInt("target", target);
            tag.putBoolean("items", config.items.get() && GoalRewards.hasItems(id) && (id != 40 || config.trophies.get()));
            if (id == 40 && (!config.trophies.get() || !config.items.get())) tag.putBoolean("noMuseum", true);
            if (alternative != null) tag.putString("alternative", alternative.getSerializedName());
            if (Trophies.challenge(id) && config.items.get() && config.trophies.get()) tag.putBoolean("trophyPending", true);
        }
    }

    static void update(ServerPlayer player, CompoundTag state) {
        var progress = progress(player, state);
        int latest = 0;
        for (int id = 1; id <= GoalSettings.COUNT; id++) {
            String key = Integer.toString(id);
            if (!progress.roster.visible(id) || state.contains(key)) continue;
            var rule = Requirement.forGoal(player, state, id, progress);
            if (rule.count < rule.target) continue;
            var award = new CompoundTag();
            rule.describe(id, award);
            award.putLong("day", 1 + player.server.overworld().getDayTime() / WorldDays.LENGTH);
            if (id == 7) {
                award.putString("owner", player.getGameProfile().getName());
                award.putString("profile", profiles.balance.id());
                award.putInt("kills", progress.counts[8]);
                int deaths = 0;
                for (var v : Variant.values()) deaths += Bestiary.journal(player).getCompound(v.getSerializedName()).getInt("deaths");
                award.putInt("deaths", deaths);
            }
            state.put(key, award);
            latest = id;
            var advancement = player.server.getAdvancements().get(ResourceLocation.parse("hc5core:bestiary/goal_" + id));
            if (advancement != null) player.getAdvancements().award(advancement, "earned");
        }
        if (latest != 0 && profiles.notifications.get()) Bestiary.notice(player, "goalUnlocked", Integer.toString(latest));
    }

    static CompoundTag snapshot(ServerPlayer player) {
        var state = ledger(player);
        boolean allowed = eligible(player);
        if (allowed) update(player, state);
        var progress = progress(player, state);
        var result = new CompoundTag();
        result.putBoolean("eligible", allowed);
        result.putBoolean("rewards", config.rewards.get());
        int completed = 0, pending = 0, trophies = 0;
        for (int id = 1; id <= GoalSettings.COUNT; id++) {
            String key = Integer.toString(id);
            if (!progress.roster.visible(id)) continue;
            var entry = state.getCompound(key).copy();
            if (id >= 38 && id <= 40 && !state.contains(key)) continue;
            if (state.contains(key)) {
                completed++;
                if (entry.getBoolean("trophyClaimed")) trophies++;
                // Stage 4 could pay levels before the physical trophy existed.
                if (entry.getBoolean("trophyPending") && entry.getBoolean("paid")) {
                    entry.putBoolean("paid", false);
                    entry.putBoolean("trophyOnly", true);
                }
                if (!entry.getBoolean("paid")) pending++;
                else if (allowed && config.rewards.get()) describeReplacement(player, id, entry);
                entry.putInt("progress", entry.getInt("target"));
            } else {
                var rule = Requirement.forGoal(player, state, id, progress);
                rule.describe(id, entry);
                entry.putInt("progress", Math.min(rule.count, rule.target));
                if (Trophies.challenge(id) && !studied(state, Trophies.variant(id))) {
                    String variant = Trophies.variant(id).getSerializedName();
                    entry.putString("studyFirst", variant);
                    entry.putInt("studyRemaining", profiles.studyKills.get() - state.getInt(variant));
                }
            }
            if (entry.getBoolean("trophyPending") || entry.getBoolean("trophyClaimed"))
                entry.putString("trophy", Trophies.variant(id).getSerializedName());
            result.put(key, entry);
        }
        result.putInt("roster", progress.roster.mask());
        result.putInt("completed", completed);
        result.putInt("pending", pending);
        result.putInt("trophies", trophies);
        EventGoal.append(WorldEvents.get(player.server).natural.player(player.getUUID()), profiles, result);
        if (allowed && config.rewards.get()) describeReplacement(player, 57, result.getCompound("57"));
        return result;
    }

    private static void describeReplacement(ServerPlayer player, int id, CompoundTag entry) {
        if (!replaceable(id, entry)) return;
        int days = replacementDays(player, entry);
        entry.putInt("replacementDays", days);
        if (days == 0) entry.putBoolean("canReplace", !carrying(player, GoalRewards.collectible(player, id, entry)));
    }

    private static boolean replaceable(int id, CompoundTag award) {
        if (!config.items.get() || !award.contains("day") || !award.getBoolean("paid")) return false;
        if (Trophies.challenge(id)) return config.trophies.get() && award.getBoolean("trophyClaimed");
        return award.getBoolean("items") && (id == 7 || id == 38 || id == 39 || id == 57 || id == 40 && config.trophies.get());
    }

    private static boolean carrying(ServerPlayer player, ItemStack gift) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++)
            if (inventory.getItem(i).is(gift.getItem())) return true;
        return player.containerMenu.getCarried().is(gift.getItem());
    }

    private static int replacementDays(ServerPlayer player, CompoundTag award) {
        return WorldDays.replacementDays(player.server.overworld().getDayTime(),
            award.getLong("replaceAfter"), award.getLong("day"));
    }

    static boolean replace(ServerPlayer player, int id) {
        if (!player.isAlive() || !config.rewards.get() || !eligible(player) || !player.isHolding(Bestiary.BOOK.get())) return false;
        if (id != 57 && (id < 1 || id > GoalSettings.COUNT || !profiles.roster().visible(id))) return false;
        var award = id == 57 ? Chronicler.award(WorldEvents.get(player.server).natural.player(player.getUUID()))
            : ledger(player).getCompound(Integer.toString(id));
        if (!replaceable(id, award) || replacementDays(player, award) != 0) return false;
        var gift = GoalRewards.collectible(player, id, award);
        if (carrying(player, gift) || player.getInventory().getFreeSlot() < 0 || !player.getInventory().add(gift)) return false;
        award.putLong("replaceAfter", player.server.overworld().getDayTime() + WorldDays.WEEK);
        if (id == 57) WorldEvents.get(player.server).setDirty();
        return true;
    }

    static boolean claim(ServerPlayer player, int id, boolean automatic) {
        if (!player.isAlive() || !config.rewards.get() || !eligible(player)) return false;
        if (automatic ? !config.automatic.get() : !player.isHolding(Bestiary.BOOK.get())) return false;
        if (id > GoalSettings.COUNT) {
            var goal = EventGoal.find(id);
            return goal != null && goal.claim(player, profiles);
        }
        if (id < 1 || !profiles.roster().visible(id)) return false;
        var award = ledger(player).getCompound(Integer.toString(id));
        if (!award.contains("day") || award.getBoolean("paid") && !award.getBoolean("trophyPending")) return false;
        boolean success = GoalRewards.give(player, id, award);
        if (success && replaceable(id, award))
            award.putLong("replaceAfter", player.server.overworld().getDayTime() + WorldDays.WEEK);
        if (success) player.displayClientMessage(Component.translatable("hc5core.book.received",
            Component.translatable("hc5core.book.goal." + id + ".name")), true);
        return success;
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 40 == 0
            && config.automatic.get() && config.rewards.get() && eligible(player)) {
            var state = ledger(player);
            for (int i = 1; i <= GoalSettings.COUNT; i++) {
                if (state.contains(Integer.toString(i))) claim(player, i, true);
            }
            var history = WorldEvents.get(player.server).natural.player(player.getUUID());
            for (var goal : EventGoal.values())
                if (goal.day(history) > 0 && !goal.paid(history)) claim(player, goal.id, true);
        }
    }
}
