package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.Arrow;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class SecretGoals {
    private static final Map<ServerPlayer, int[]> photos = new WeakHashMap<>();
    private static final Variant[] VARIANTS = Variant.values();
    private static VariantProfiles profiles;

    static void register(IEventBus bus, VariantProfiles config) {
        profiles = config;
        bus.addListener(EventPriority.LOWEST, SecretGoals::arrow);
        bus.addListener(SecretGoals::photo);
    }

    private static void earn(ServerPlayer player, int id) {
        var state = BestiaryGoals.ledger(player);
        if (state.contains(Integer.toString(id))) return;
        state.putInt("goal" + id, 1);
        BestiaryGoals.update(player, state);
    }

    private static void arrow(LivingDeathEvent event) {
        if (event.getEntity() instanceof Creeper mob && mob.getTarget() instanceof ServerPlayer p
            && p.isAlive() && event.getSource().getEntity() instanceof AbstractSkeleton
            && event.getSource().getDirectEntity() instanceof Arrow
            && Variant.of(mob.getTags()) != Variant.NORMAL && SurvivalChallenges.allowed(p, mob)) earn(p, 38);
    }

    private static void photo(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!p.isAlive() || !p.isHolding(Bestiary.BOOK.get()) || !BestiaryGoals.eligible(p)
            || BestiaryGoals.ledger(p).contains("39")) {
            photos.remove(p);
            return;
        }
        // Keep separate streaks so replacing a variant cannot inherit its predecessor's time.
        var roster = profiles.roster();
        int needed = roster.photoTarget();
        int present = 0;
        for (var mob : p.serverLevel().getEntitiesOfClass(Creeper.class, p.getBoundingBox().inflate(12))) {
            if (!mob.isAlive() || p.distanceToSqr(mob) > 144 || !SurvivalChallenges.allowed(p, mob)) continue;
            var variant = Variant.of(mob.getTags());
            if (variant != Variant.NORMAL && roster.includes(variant)) present |= 1 << variant.ordinal();
        }
        if (needed == 0 || Integer.bitCount(present) < needed) {
            photos.remove(p);
            return;
        }
        int[] streak = photos.computeIfAbsent(p, k -> new int[VARIANTS.length]);
        int ready = 0;
        for (int i=0; i<streak.length; i++) {
            if ((present & (1 << i)) == 0) streak[i] = 0;
            else if (++streak[i] >= 100) ready++;
        }
        if (ready >= needed) {
            photos.remove(p);
            earn(p, 39);
        }
    }

    static void open(ServerPlayer p) {
        if (!p.isAlive() || !BestiaryGoals.eligible(p)) return;
        var state = BestiaryGoals.ledger(p);
        if (state.contains("40")) return;
        var roster = profiles.roster();
        if (roster.size() == 0) return;
        boolean physical = profiles.goals.items.get() && profiles.goals.trophies.get();
        for (int id = 1; id <= GoalSettings.COUNT; id++) {
            if (!Trophies.challenge(id) || !roster.includes(Trophies.variant(id))) continue;
            var award = state.getCompound(Integer.toString(id));
            if (!award.contains("day")) return;
            if (physical && !award.getBoolean("trophyClaimed")) return;
        }
        if (physical) {
            var seen = EnumSet.noneOf(Variant.class);
            var chunks = p.serverLevel().getChunkSource();
            for (int x=SectionPos.blockToSectionCoord(p.getBlockX()-8); x<=SectionPos.blockToSectionCoord(p.getBlockX()+8); x++) {
                for (int z=SectionPos.blockToSectionCoord(p.getBlockZ()-8); z<=SectionPos.blockToSectionCoord(p.getBlockZ()+8); z++) {
                    var chunk = chunks.getChunkNow(x,z);
                    if (chunk == null) continue;
                    for (var block : chunk.getBlockEntities().values()) {
                        if (block instanceof TrophyEntity trophy && !trophy.isRemoved() && !trophy.gold()
                            && trophy.belongsTo(p.getUUID()) && trophy.getBlockPos().getCenter().distanceToSqr(p.position()) <= 64)
                            seen.add(trophy.variant());
                    }
                }
            }
            for (var v : VARIANTS) if (roster.includes(v) && !seen.contains(v)) return;
        }
        earn(p, 40);
    }
}
