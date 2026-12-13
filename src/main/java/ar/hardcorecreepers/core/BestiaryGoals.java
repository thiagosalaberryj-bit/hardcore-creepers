package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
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
        bus.addListener(BestiaryGoals::crafted);
        bus.addListener(BestiaryGoals::shot);
        bus.addListener(BestiaryGoals::damage);
        bus.addListener(BestiaryGoals::pursuit);
        bus.addListener(BestiaryGoals::tick);
        bus.addListener(BestiaryGoals::login);
    }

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
            if (!player.server.isHardcore()) SurvivalChallenges.migrateDeaths(state, v, entry.getInt("deaths"));
        }
        if (fresh) state.putBoolean("crafted", player.getStats().getValue(Stats.ITEM_CRAFTED.get(Bestiary.BOOK.get())) > 0);
        state.putBoolean("survivalImported", true);
        root.put(KEY, state);
        return state;
    }

    private static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            var state = ledger(player);
            if (eligible(player)) update(player, state);
        }
    }

    private static void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getCrafting().is(Bestiary.BOOK.get())) {
            var state = ledger(player);
            if (!eligible(player)) return;
            state.putBoolean("crafted", true);
            update(player, state);
        }
    }

    static void encounter(ServerPlayer player, Variant variant, Creeper mob, boolean kill, boolean death) {
        var state = ledger(player);
        if (death) state.putInt("streak", 0);
        String id = variant.getSerializedName();
        if (!kill && !death && state.contains(id)) return;
        if (!eligible(player) || (mob != null && mob.getTags().contains("hc4_test") && !config.laboratory.get())) return;
        state.putInt(id, state.getInt(id) + (kill ? 1 : 0));
        if (death && !player.server.isHardcore()) SurvivalChallenges.countVariant(state, variant, false);
        if (kill) state.putInt("streak", state.getInt("streak") + 1);
        update(player, state);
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
        if (event.getEntity() instanceof ServerPlayer player) ledger(player).putInt("streak", 0);
        if (event.getEntity() instanceof Creeper mob && mob.getTags().contains("hc4_demoledor")
            && event.getSource().getEntity() instanceof ServerPlayer attacker && armored(attacker))
            mob.getPersistentData().putBoolean(ARMORED + attacker.getStringUUID(), true);
    }

    private static void shot(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.getLevel().isClientSide() || !(event.getEntity() instanceof Projectile projectile)
            || !(projectile.getOwner() instanceof ServerPlayer player) || !eligible(player)) return;
        var shot = new CompoundTag();
        shot.putUUID("shooter", player.getUUID());
        shot.putDouble("x", player.getX());
        shot.putDouble("y", player.getY());
        shot.putDouble("z", player.getZ());
        shot.putBoolean("armor", armored(player));
        projectile.getPersistentData().put(SHOT, shot);
    }

    static void kill(ServerPlayer player, Creeper mob, DamageSource source) {
        if (!eligible(player) || (mob.getTags().contains("hc4_test") && !config.laboratory.get())) return;
        var state = ledger(player);
        boolean clean = !armored(player) && !mob.getPersistentData().getBoolean(ARMORED + player.getStringUUID());
        if (source.getDirectEntity() instanceof Projectile projectile) {
            var shot = projectile.getPersistentData().getCompound(SHOT);
            boolean own = shot.hasUUID("shooter") && player.getUUID().equals(shot.getUUID("shooter"));
            clean &= own && !shot.getBoolean("armor");
            if (own) {
                double distance = mob.distanceToSqr(shot.getDouble("x"), shot.getDouble("y"), shot.getDouble("z"));
                state.putInt("range", Math.max(state.getInt("range"), (int) Math.sqrt(distance)));
            }
        }
        if (clean && Variant.of(mob.getTags()) == Variant.DEMOLEDOR) state.putBoolean("unarmored", true);
        if (mob.isIgnited() || mob.getSwellDir() > 0) state.putBoolean("fuse", true);
        SurvivalChallenges.kill(player, mob, state);
    }

    private static int[] progress(ServerPlayer player, CompoundTag state) {
        int seen = 0, studied = 0, kills = 0;
        for (Variant v : Variant.values()) {
            String id = v.getSerializedName();
            if (!state.contains(id)) continue;
            seen++;
            int count = state.getInt(id);
            kills += count;
            if (count >= profiles.studyKills.get()) studied++;
        }
        int[] result = java.util.Arrays.copyOf(new int[]{0, state.getBoolean("crafted") ? 1 : 0, seen - (state.contains("normal") ? 1 : 0),
            seen, studied, studied, seen, studied, kills, kills, kills, kills, kills, kills,
            state.getInt("range"), state.getBoolean("unarmored") ? 1 : 0, state.getInt("streak"), state.getBoolean("fuse") ? 1 : 0}, GoalSettings.COUNT + 1);
        SurvivalChallenges.progress(player, state, result);
        return result;
    }

    private record Requirement(int target, int count, Variant alternative) {
        static Requirement forGoal(ServerPlayer player, CompoundTag state, int id, int[] progress) {
            var variant = SurvivalChallenges.alternative(player, id);
            return variant == null ? new Requirement(config.target(id), progress[id], null)
                : new Requirement(5, state.getInt(variant.getSerializedName()), variant);
        }

        void describe(int id, CompoundTag tag) {
            tag.putInt("levels", config.levels(id));
            tag.putInt("target", target);
            tag.putBoolean("items", config.items.get() && GoalRewards.hasItems(id));
            if (alternative != null) tag.putString("alternative", alternative.getSerializedName());
            if (id >= 28 && id <= 37 && config.items.get()) tag.putBoolean("trophyPending", true);
        }
    }

    static void update(ServerPlayer player, CompoundTag state) {
        int[] progress = progress(player, state);
        int latest = 0;
        for (int id = 1; id <= GoalSettings.COUNT; id++) {
            String key = Integer.toString(id);
            if (state.contains(key)) continue;
            var rule = Requirement.forGoal(player, state, id, progress);
            if (rule.count < rule.target) continue;
            var award = new CompoundTag();
            rule.describe(id, award);
            award.putLong("day", 1 + player.server.overworld().getDayTime() / WorldDays.LENGTH);
            if (id == 7) {
                award.putString("owner", player.getGameProfile().getName());
                award.putString("profile", profiles.balance.id());
                award.putInt("kills", progress[8]);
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
        int[] progress = progress(player, state);
        var result = new CompoundTag();
        result.putBoolean("eligible", allowed);
        result.putBoolean("hardcore", player.server.isHardcore());
        result.putBoolean("rewards", config.rewards.get());
        int completed = 0, pending = 0;
        for (int id = 1; id <= GoalSettings.COUNT; id++) {
            String key = Integer.toString(id);
            var entry = state.getCompound(key).copy();
            if (state.contains(key)) {
                completed++;
                if (!entry.getBoolean("paid")) pending++;
                entry.putInt("progress", entry.getInt("target"));
            } else {
                var rule = Requirement.forGoal(player, state, id, progress);
                rule.describe(id, entry);
                entry.putInt("progress", Math.min(rule.count, rule.target));
            }
            result.put(key, entry);
        }
        result.putInt("completed", completed);
        result.putInt("pending", pending);
        return result;
    }

    static boolean claim(ServerPlayer player, int id, boolean automatic) {
        if (id < 1 || id > GoalSettings.COUNT || !player.isAlive() || !config.rewards.get() || !eligible(player)) return false;
        if (automatic ? !config.automatic.get() : !player.isHolding(Bestiary.BOOK.get())) return false;
        var award = ledger(player).getCompound(Integer.toString(id));
        if (!award.contains("day") || award.getBoolean("paid")) return false;
        boolean success = GoalRewards.give(player, id, award);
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
        }
    }
}
