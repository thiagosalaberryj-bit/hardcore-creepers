package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static ar.hardcorecreepers.core.BestiaryGoals.*;
import static ar.hardcorecreepers.core.CreeperBlast.Variant.*;

/** Server only. A living player owns transient attempts. Only confirmed results go in the ledger. */
final class SurvivalChallenges {
    private static final Map<ServerPlayer, Run> runs = new WeakHashMap<>();
    private static final ResourceLocation CHARGE = ResourceLocation.parse("hc5core:tempestad_charge");
    private static VariantProfiles profiles;
    private record Blast(long due, Variant variant, long night, float health, boolean damaged, boolean unguarded) {}
    private record Window(int id, long end) {}
    private record Exposure(long last, int ticks) {}
    private static final class Run {
        final Map<UUID, Blast> blasts = new HashMap<>();
        final Map<UUID, Window> windows = new HashMap<>();
        final Map<UUID, Integer> strikes = new HashMap<>();
        final Map<Holder<MobEffect>, Long> effects = new HashMap<>();
        final Map<UUID, Long> firstEffect = new HashMap<>();
        final Map<UUID, Exposure> clouds = new HashMap<>();
        boolean recover, flashed, flashChallenge;
        long milkDeadline, outsideUntil;
        long nextNotice;
    }

    static void register(IEventBus bus, VariantProfiles settings) {
        profiles = settings;
        bus.addListener(EventPriority.LOWEST, Singularity::pearl);
        bus.addListener(SurvivalChallenges::damage);
        bus.addListener(EventPriority.LOWEST, SurvivalChallenges::push);
        bus.addListener(EventPriority.LOWEST, SurvivalChallenges::totem);
        bus.addListener(EventPriority.LOWEST, SurvivalChallenges::effect);
        bus.addListener(EventPriority.LOWEST, SurvivalChallenges::removed);
        bus.addListener(EventPriority.LOWEST, SurvivalChallenges::expired);
        bus.addListener(SurvivalChallenges::cloudTick);
        bus.addListener(SurvivalChallenges::tick);
        bus.addListener(EventPriority.LOWEST, SurvivalChallenges::death);
    }

    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }
    private static Run run(ServerPlayer p) { return runs.computeIfAbsent(p, k -> new Run()); }
    static boolean allowed(ServerPlayer p, Creeper c) {
        return c != null && c.getTags().contains("hc4_managed") && c.getTags().contains("hc5_ready")
            && !c.getTags().contains("hc4_blast") && (!c.getTags().contains("hc4_test") || profiles.goals.laboratory.get())
            && profiles.enabled(Variant.of(c.getTags()).getSerializedName()) && eligible(p);
    }

    private static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) runs.remove(p);
    }

    static Variant alternative(ServerPlayer p, int id) {
        Variant ai = switch (id) {
            case 29 -> ACECHADOR;
            case 30 -> EMBOSCADOR;
            case 32 -> CAZADOR;
            case 33 -> KAMIKAZE;
            case 41, 42, 43 -> SINGULARIDAD;
            default -> null;
        };
        if (ai != null) return profiles.enhancedAI.get() && profiles.combat(ai).variantAI.get() ? null : ai;
        if (id != 19 && id != 20 && id != 21 && id != 35 && id != 37) return null;
        var root = p.server.getCommandStorage().get(VariantProfiles.STORAGE);
        if (!root.contains("abilities")) return null;
        var abilities = root.getCompound("abilities");
        var flash = abilities.getCompound("flashbang");
        var cloud = abilities.getCompound("corruptor");
        return switch (id) {
            case 19, 37 -> flash.getInt("range") == 0 || flash.getInt("duration") == 0 ? FLASHBANG : null;
            case 20 -> abilities.getCompound("fantasma").getBoolean("darkness") ? null : FANTASMA;
            // Allow a tick for conversion and a tick to enter the cloud.
            case 21 -> cloud.getInt("duration") < 202 ? CORRUPTOR : null;
            case 35 -> cloud.getBoolean("slowness") || cloud.getBoolean("weakness") || cloud.getBoolean("hunger")
                || cloud.getBoolean("nausea") || cloud.getBoolean("wither") ? null : CORRUPTOR;
            default -> null;
        };
    }

    static void progress(ServerPlayer p, CompoundTag state, int[] result, BestiaryRoster roster) {
        for (int i = 18; i <= GoalSettings.COUNT; i++) result[i] = state.getInt("goal" + i);
        var r = runs.get(p);
        if (r != null) {
            for (var exposure : r.clouds.values()) result[21] = Math.max(result[21], exposure.ticks / 20);
            for (int n : r.strikes.values()) result[23] = Math.max(result[23], n);
        }
        if (state.contains("night") && state.getLong("night") == night(p))
            result[25] = Math.max(result[25], Integer.bitCount(state.getInt("nightMask") & roster.mask()));
        // Old goal26 included deaths and knockback through shields. Keep earned awards only.
        result[26] = state.getInt("unguardedBest");
        result[28] = state.getInt("normal");
    }

    private static void earn(ServerPlayer p, int id) {
        var state = ledger(p);
        if (!profiles.roster().visible(id) || state.contains(Integer.toString(id))) return;
        state.putInt("goal" + id, profiles.goals.target(id));
        update(p, state);
    }

    private static void countCloseCall(CompoundTag state, Variant v) {
        String key = "unguarded_" + v.getSerializedName();
        int count = state.getInt(key) + 1;
        state.putInt(key, count);
        state.putInt("unguardedBest", Math.max(count, state.getInt("unguardedBest")));
    }

    private static long night(ServerPlayer p) {
        long time = p.server.overworld().getDayTime();
        long tick = time % WorldDays.LENGTH;
        return tick >= 13000 && tick < 23000 ? time / WorldDays.LENGTH : -1;
    }

    private static void damage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getNewDamage() > 0)
            hit(p, Core.managedExplosion(event.getSource()), true, !p.isBlocking() && event.getBlockedDamage() == 0);
    }

    private static void push(ExplosionKnockbackEvent event) {
        if (event.getAffectedEntity() instanceof ServerPlayer p && !p.getAbilities().flying
            && event.getExplosion().getDirectSourceEntity() instanceof Creeper c
            && event.getKnockbackVelocity().lengthSqr() > 0) hit(p, c, false, false);
    }

    // Damage and impulse are separate events for the very same explosion.
    private static void hit(ServerPlayer p, Creeper c, boolean damaged, boolean unguarded) {
        if (!allowed(p, c)) return;
        Run r = run(p);
        if (damaged) r.recover = true;
        if (damaged || !r.blasts.containsKey(c.getUUID()))
            r.blasts.put(c.getUUID(), new Blast(now(p) + 100, Variant.of(c.getTags()), night(p), p.getHealth(), damaged, unguarded));
    }

    private static void totem(LivingUseTotemEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && allowed(p, Core.managedExplosion(event.getSource())))
            earn(p, 24);
    }

    private static void survived(ServerPlayer p, Blast b) {
        var state = ledger(p);
        state.putInt("goal27", state.getInt("goal27") + 1);
        if (b.damaged && b.health > 0 && b.health <= 1) state.putInt("goal18", 1);
        if (b.unguarded && b.damaged && b.health > 0 && b.health <= 4) countCloseCall(state, b.variant);
        if (b.night >= 0) {
            if (!state.contains("night") || state.getLong("night") != b.night) {
                state.putLong("night", b.night);
                state.putInt("nightMask", 0);
            }
            int mask = state.getInt("nightMask") | (1 << b.variant.ordinal());
            state.putInt("nightMask", mask);
            var roster = profiles.roster();
            if (roster.size() > 0 && Integer.bitCount(mask & roster.mask()) >= roster.nightTarget())
                state.putInt("goal25", roster.nightTarget());
        }
        update(p, state);
    }

    static void struck(ServerPlayer p, Creeper storm) {
        if (!p.isAlive() || !allowed(p, storm)) return;
        if (run(p).strikes.merge(storm.getUUID(), 1, Integer::sum) >= 5) earn(p, 23);
    }

    static void flashed(ServerPlayer p, Creeper source) {
        if (allowed(p, source)) {
            Run r = run(p);
            r.flashed = true;
            r.flashChallenge = studied(ledger(p), FLASHBANG);
        }
    }

    private static void expired(MobEffectEvent.Expired event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getEffectInstance() == null) return;
        var r = runs.get(p);
        if (r == null) return;
        r.effects.remove(event.getEffectInstance().getEffect());
        if (event.getEffectInstance().is(Flashbang.FLASHED) && r.flashed) {
            r.flashed = false;
            if (p.isAlive() && eligible(p)) earn(p, 19);
        }
    }

    private static boolean inside(ServerPlayer p, AreaEffectCloud cloud) {
        return cloud.isAlive() && cloud.getTags().contains("hc4_cloud")
            && p.distanceToSqr(cloud) <= cloud.getRadius() * cloud.getRadius();
    }

    private static boolean inCloud(ServerPlayer p) {
        return !p.level().getEntitiesOfClass(AreaEffectCloud.class, p.getBoundingBox().inflate(32),
            c -> inside(p, c)).isEmpty();
    }

    private static void cloudTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AreaEffectCloud c) || !(c.level() instanceof ServerLevel level)
            || !c.getTags().contains("hc4_cloud")) return;
        for (var p : level.players()) {
            if (!inside(p, c) || !p.isAlive() || !eligible(p)) continue;
            var r = run(p);
            r.outsideUntil = 0;
            if (ledger(p).contains("21")) continue;
            long t = now(p);
            Exposure old = r.clouds.get(c.getUUID());
            int ticks = old != null && old.last == t - 1 ? old.ticks + 1 : 1;
            r.clouds.put(c.getUUID(), new Exposure(t, ticks));
            if (ticks == 200) earn(p, 21);
        }
    }

    private static void effect(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var old = event.getOldEffectInstance();
        var next = event.getEffectInstance();
        if (old != null && (old.getAmplifier() > next.getAmplifier()
            || old.getAmplifier() == next.getAmplifier() && old.getDuration() >= next.getDuration())) return;
        if (!(event.getEffectSource() instanceof AreaEffectCloud cloud) || !inside(p, cloud) || !eligible(p)
            || !studied(ledger(p), CORRUPTOR)) {
            var r = runs.get(p);
            if (r != null) r.effects.remove(next.getEffect());
            return;
        }
        Run r = run(p);
        long limit = r.firstEffect.computeIfAbsent(cloud.getUUID(), k -> now(p) + 200);
        r.milkDeadline = limit;
        r.effects.put(next.getEffect(), limit);
    }

    private static void removed(MobEffectEvent.Remove event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Run r = runs.get(p);
        if (r == null) return;
        if (event.getEffect().equals(Flashbang.FLASHED)) r.flashed = false;
        Long limit = r.effects.remove(event.getEffect());
        if (limit != null && event.getCure() == EffectCures.MILK
            && now(p) <= limit && eligible(p) && !inCloud(p)) {
            r.outsideUntil = now(p) + 100;
            r.milkDeadline = 0;
        }
    }

    // Called only from the maneuver's actual start and stop, independent of the demo HUD.
    static void maneuver(Creeper c, UUID opponent, Variant variant, boolean starting) {
        if (opponent == null || !(c.level() instanceof ServerLevel level)) return;
        int id = switch (variant) {
            case ACECHADOR -> 29;
            case EMBOSCADOR -> 30;
            case CAZADOR -> 32;
            default -> 0;
        };
        if (id == 0 || id == 32 && !starting) return;
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(opponent);
        if (p == null || !allowed(p, c) || ledger(p).contains(Integer.toString(id)) || !studied(ledger(p), variant)) return;
        Run r = run(p);
        if (id == 30 || id == 32) {
            String key = "hc5core:attempt_" + opponent;
            if (starting) {
                if (c.getPersistentData().getBoolean(key)) return;
                c.getPersistentData().putBoolean(key, true);
            } else {
                Window window = r.windows.get(c.getUUID());
                if (window == null || window.end != Long.MAX_VALUE) return;
            }
        }
        long end = starting && id != 32 ? Long.MAX_VALUE : now(p) + (id == 29 ? 60 : 200);
        r.windows.put(c.getUUID(), new Window(id, end));
    }

    static void kill(ServerPlayer p, Creeper c, CompoundTag state) {
        var r = runs.get(p);
        Window w = r == null ? null : r.windows.remove(c.getUUID());
        if (w != null && now(p) < w.end && studied(state, Trophies.variant(w.id))) state.putInt("goal" + w.id, 1);
        if (r != null && r.flashed && r.flashChallenge && p.hasEffect(Flashbang.FLASHED)) state.putInt("goal37", 1);
        Variant variant = Variant.of(c.getTags());
        if (variant == FANTASMA && p.hasEffect(MobEffects.DARKNESS)) state.putInt("goal20", 1);
        // kill() runs before encounter() adds this kill, so the study kill cannot win the trophy.
        if (!studied(state, variant)) return;
        switch (variant) {
            case KAMIKAZE -> {
                if (((Kamikaze.View)c).hc5$airborne()) state.putInt("goal33", 1);
            }
            case DEMOLEDOR -> {
                if (c.isIgnited() || c.getSwellDir() > 0) state.putInt("goal31", 1);
            }
            case FANTASMA -> {
                if (c.isInvisible()) state.putInt("goal34", 1);
            }
            case TEMPESTAD -> {
                var speed = c.getAttribute(Attributes.MOVEMENT_SPEED);
                var charge = speed == null ? null : speed.getModifier(CHARGE);
                if (charge != null && charge.amount() >= .10) state.putInt("goal36", 1);
            }
            default -> {}
        }
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Singularity.checkEscape(p);
        Run r = runs.get(p);
        if (r == null) return;
        if (!p.isAlive() || !eligible(p)) {
            runs.remove(p);
            return;
        }
        long t = now(p);
        if (r.recover && p.getHealth() >= p.getMaxHealth()) {
            r.recover = false;
            earn(p, 22);
        }
        r.blasts.values().removeIf(b -> {
            if (t < b.due) return false;
            survived(p, b);
            return true;
        });
        r.clouds.values().removeIf(exposure -> exposure.last < t - 1);
        if (r.outsideUntil > 0 && t >= r.outsideUntil) {
            r.outsideUntil = 0;
            if (!inCloud(p)) earn(p, 35);
        }
        if (p.tickCount % 20 == 0) {
            r.strikes.keySet().removeIf(id -> !(p.serverLevel().getEntity(id) instanceof Creeper c) || !c.isAlive());
            r.firstEffect.keySet().removeIf(id -> p.serverLevel().getEntity(id) == null);
            r.effects.values().removeIf(expiry -> expiry < t);
        }
        r.windows.entrySet().removeIf(e -> e.getValue().end <= t ||
            !(p.serverLevel().getEntity(e.getKey()) instanceof Creeper c) || !c.isAlive());
        if (t < r.nextNotice || !profiles.notifications.get()) return;
        int id = 0;
        long end = Long.MAX_VALUE;
        for (Window w : r.windows.values()) {
            if (w.end < end && !ledger(p).contains(Integer.toString(w.id))) {
                end = w.end;
                id = w.id;
            }
        }
        long milk = r.outsideUntil > t ? r.outsideUntil : r.milkDeadline;
        if (milk > t && milk < end && !ledger(p).contains("35")) {
            end = milk;
            id = 35;
        }
        if (id == 0) return;
        var name = Component.translatable(id == 35 && r.outsideUntil > t
            ? "hc5core.book.stayOut" : "hc5core.book.goal." + id + ".name");
        p.displayClientMessage(name.append(" · " + Math.ceilDiv(end - t, 20) + " s"), true);
        r.nextNotice = t + 20;
    }
}
