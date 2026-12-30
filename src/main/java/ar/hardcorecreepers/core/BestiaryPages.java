package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.fml.ModList;

/** Read the same published stats and ability flags as the datapack. Never roll or change scores here. */
final class BestiaryPages {
    static CompoundTag create(ServerPlayer player, VariantProfiles profiles, CompoundTag journal) {
        var server = player.server;
        var board = server.getScoreboard();
        var published = server.getCommandStorage().get(VariantProfiles.STORAGE);
        var context = SpawnWeights.Context.at(player.createCommandSourceStack());
        var data = new CompoundTag();
        int difficulty = Core.read(board, "#d", 0);
        int day = Progression.day(board);
        boolean manual = Core.read(board, "#override", -1) >= 0;
        boolean enabled = Core.read(board, "#enabled", 1) == 1;
        var chances = profiles.localChances(player.createCommandSourceStack(), day, context, manual);
        int study = profiles.studyKills.get();
        data.putInt("study", study);
        data.putInt("day", day);
        data.putLong("worldDay", 1 + server.overworld().getDayTime() / WorldDays.LENGTH);
        if (context.biome() != null) data.putString("biome", context.biome().toString());
        data.putString("weather", context.thundering() ? "thunder" : context.raining() ? "rain" : "clear");
        data.putString("profile", profiles.balance.id());
        data.putBoolean("improved", ModList.get().isLoaded("improvedmobs"));
        data.putInt("difficulty", difficulty);
        data.putInt("cap", manual ? 250 : Math.min(profiles.difficultyCap.get(), profiles.balance.cap));
        data.putBoolean("manual", manual);
        data.putBoolean("paused", profiles.progressionRate.get() == 0);
        var maxima = new CompoundTag();
        Defense defense = null;
        data.putBoolean("scaleDamage", Core.read(board, "#growth_damage", 1) == 1);
        data.putInt("statLimit", profiles.difficultyCap.get());
        long kills = 0, deaths = 0, encounters = 0, first = Long.MAX_VALUE, last = 0;
        int best = 0;
        String mostDefeated = "";
        int unlocked = 0, next = Integer.MAX_VALUE, steps = 0, seen = 0, defeated = 0, studied = 0;
        var roster = profiles.roster();
        for (Variant variant : Variant.values()) {
            if (!roster.includes(variant)) continue;
            String id = variant.getSerializedName();
            var history = journal.getCompound(id);
            var page = new CompoundTag();
            var stats = published.getCompound("values").getCompound(id);
            var metrics = new CompoundTag();
            attributes(metrics, variant, stats);
            for (String key : BestiaryStats.METRICS) {
                maxima.putDouble(key, Math.max(maxima.getDouble(key), metrics.getDouble(key)));
            }
            int stage = Bestiary.stage(history);
            page.putInt("stage", stage);
            steps += stage;
            if (stage >= 1) {
                seen++;
                kills += history.getInt("kills");
                deaths += history.getInt("deaths");
                encounters += history.getLong("encounters");
                first = Math.min(first, history.getLong("first"));
                last = Math.max(last, history.getLong("last"));
                if (history.getInt("kills") > best) {
                    best = history.getInt("kills");
                    mostDefeated = id;
                }
            }
            if (stage >= 2) defeated++;

            if (stage == 3) studied++;
            int threshold = profiles.unlock(id);
            boolean eligible = enabled;
            boolean open = eligible && day >= threshold;
            if (open) unlocked++;
            else if (eligible) next = Math.min(next, threshold);
            page.putBoolean("open", open);
            page.putBoolean("enabled", eligible);
            page.putInt("unlock", threshold);
            if (open && variant != Variant.NORMAL && threshold == day && profiles.debutEnabled()
                && chances[variant.ordinal()] > 0) {
                page.putBoolean("debut", true);
                data.putBoolean("debut", true);
            }
            if (stage >= 1) {
                page.putDouble("size", stats.getDouble("scale"));
                if (stage >= 2) {
                    page.merge(metrics);
                    page.putDouble("chance", enabled ? chances[variant.ordinal()] : 0);
                    page.putString("preferredWeather", profiles.weather(id));
                    page.putInt("kills", Math.min(study, history.getInt("kills")));
                    var biomes = new ListTag();
                    for (String biome : profiles.preferredBiomes(id)) biomes.add(StringTag.valueOf(biome));
                    page.put("biomes", biomes);
                    page.put("effects", published.getCompound("abilities").getCompound(id).copy());
                    page.put("preview", profiles.preview(variant));
                    combatPage(page, variant, stats, profiles);
                    if (defense == null) defense = new Defense(player);
                    defense.preview(page, profiles, variant, data.getBoolean("scaleDamage") ? day : 1);
                }
            }
            if (stage == 3) page.put("history", history.copy());
            data.put(id, page);
        }
        // Only send relative lengths for defeated variants. Unseen entries stay hidden.
        for (Variant variant : Variant.values()) {
            var page = data.getCompound(variant.getSerializedName());
            if (page.getInt("stage") < 2) continue;
            for (String key : BestiaryStats.METRICS) {
                page.putInt(key + "Bar", BestiaryStats.segments(page.getDouble(key), maxima.getDouble(key)));
            }
        }
        data.putInt("unlocked", unlocked);
        data.putInt("studied", studied);
        data.putInt("next", next == Integer.MAX_VALUE ? -1 : next);
        data.putInt("seen", seen);
        data.putInt("defeated", defeated);
        data.putInt("percent", roster.size() == 0 ? 0 : steps * 100 / (3 * roster.size()));
        var totals = new CompoundTag();
        totals.putLong("kills", kills);
        totals.putLong("deaths", deaths);
        totals.putLong("encounters", encounters);
        if (seen > 0) {
            totals.putLong("first", first);
            totals.putLong("last", last);
        }
        if (best > 0) totals.putString("top", mostDefeated);
        data.put("totals", totals);
        return data;
    }

    private static void combatPage(CompoundTag page, Variant variant, CompoundTag stats,
                                   VariantProfiles profiles) {
        var combat = profiles.combat(variant);
        page.putBoolean("tactics", profiles.enhancedAI.get() && combat.variantAI.get()
            && (variant != Variant.DEMOLEDOR || !combat.cancelable()));
        page.putInt("block", profiles.shieldBlock(variant));
        page.putBoolean("cancel", combat.cancelable());
        page.putDouble("penetration", combat.penetration() * profiles.balance.penetration);
        if (combat.chargeIntervalSeconds != null) page.putInt("interval", combat.chargeIntervalSeconds.get());
        if (combat.searchSeconds != null) {
            page.putInt("search", combat.searchSeconds.get());
            page.putInt("scentRange", HunterTrail.RANGE);
            page.putInt("scentChance", HunterTrail.CHANCE_PERCENT);
        }
        page.putDouble("damage", stats.getInt("damagePercent") / 100.0 * BlastCurves.bonus(profiles.balance, variant, null));
    }

    private static void attributes(CompoundTag page, Variant variant, CompoundTag stats) {
        page.putDouble("health", stats.getDouble("maxHealth"));
        page.putDouble("speed", stats.getDouble("movementSpeed"));
        page.putDouble("follow", stats.getDouble("followRange"));
        page.putInt("power", stats.getInt("baseExplosionPower") * (variant == Variant.TEMPESTAD ? 2 : 1));
        page.putInt("fuse", stats.getInt("fuseTicks"));
    }

    /** Read defenses once per snapshot without calling hurt, spawning a mob or damaging equipment. */
    private static final class Defense {
        private final ServerPlayer player;
        private final DamageSource source;
        private final float armor, toughness, protection;
        private final double blastFactor;
        private final int resistance, shieldLevel;

        Defense(ServerPlayer player) {
            this.player = player;
            var shield = player.getMainHandItem().is(net.minecraft.world.item.Items.SHIELD)
                ? player.getMainHandItem() : player.getOffhandItem();
            shieldLevel = shield.is(net.minecraft.world.item.Items.SHIELD) ? Bulwark.level(shield, player.level()) : -1;
            source = player.damageSources().source(DamageTypes.PLAYER_EXPLOSION);
            armor = player.getArmorValue();
            toughness = (float) player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            // The preview source has no creeper, so apply the same EPF adjustment explicitly.
            int levels = GlobalCombat.blastLevels(player);
            protection = Math.max(0, EnchantmentHelper.getDamageProtection(player.serverLevel(), player, source) - levels);
            blastFactor = GlobalCombat.blastArmorFactor(levels);
            var effect = player.getEffect(MobEffects.DAMAGE_RESISTANCE);
            resistance = effect == null ? 0 : effect.getAmplifier() + 1;
        }

        void preview(CompoundTag page, VariantProfiles profiles, Variant variant, int day) {
            double multiplier = page.getDouble("damage");
            int blocked = shieldLevel < 0 ? 0 : Bulwark.percent(page.getInt("block"), shieldLevel);
            if (shieldLevel >= 0) page.putInt("shield", blocked);
            for (int distance : BestiaryStats.DISTANCES) {
                int power = page.getInt("power");
                float raw = BestiaryStats.openAir(power, distance);
                if (profiles.balance != Balance.CUSTOM && variant != Variant.FLASHBANG)
                    raw = BlastCurves.damage(profiles, variant, day, power, distance, raw, false, false);
                float scaled = source.type().scaling().getScalingFunction()
                    .scaleDamage(source, player, raw, player.level().getDifficulty());
                page.putFloat("bare" + distance, BlastCurves.finalHit(mitigate(scaled, 0) * multiplier));
                scaled -= scaled * (blocked / 100f);
                float equipped = CombatRules.getDamageAfterAbsorb(player, scaled, source, armor, toughness);
                // Core.damage scales the hit after mitigation and before absorption.
                page.putFloat("hit" + distance, BlastCurves.finalHit(mitigate(equipped, protection) * multiplier * blastFactor));
            }
        }

        private float mitigate(float hit, float enchantments) {
            float reduced = Math.max(0, hit * (25 - 5 * resistance) / 25f);
            return CombatRules.getDamageAfterMagicAbsorb(reduced, enchantments);
        }
    }
}
