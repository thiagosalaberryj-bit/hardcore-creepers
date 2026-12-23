package ar.hardcorecreepers.core;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** One server-side field per fuse. Never persist growth, exposure or an unfinished escape. */
public final class Singularity {
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "hc5core");
    private static final Holder<SoundEvent> PULSE = SOUNDS.register("singularity.pulse", SoundEvent::createVariableRangeEvent);
    private static final Holder<SoundEvent> COLLAPSE = SOUNDS.register("singularity.collapse", SoundEvent::createVariableRangeEvent);
    public static final Holder<SoundEvent> IMPACT = SOUNDS.register("singularity.impact", SoundEvent::createVariableRangeEvent);
    private static final String REMAINING = "hc5core:collapse_ticks";
    private static final String CHARGED = "hc5core:electromagnetic_episode";
    private static final int SHRINK_TICKS = 11;
    private static final int HORIZON_TICKS = 27;
    public static final int OPEN_TICKS = 13;
    public static final int CLOSE_TICKS = 5;
    private static final int COLLAPSE_TICKS = SHRINK_TICKS + HORIZON_TICKS;
    private static final ResourceLocation GROWTH = ResourceLocation.parse("hc5core:collapse");
    private static final Map<Creeper, Singularity> active = new WeakHashMap<>();
    private static final Map<ServerPlayer, Escape> escapes = new WeakHashMap<>();
    private record Escape(Vec3 center, int radius, long tick, ResourceLocation dimension) {}
    private final Map<ServerPlayer, Long> pulled = new WeakHashMap<>();
    private double progress;
    private int radius;
    private boolean pulsed;
    private int nextPulse;

    public static boolean charged(Creeper c) {
        var tag = c.getPersistentData();
        return tag.contains(CHARGED) && GlobalCombat.collapse(c)
            && tag.getLong(CHARGED) == WorldEvents.get(c.getServer()).natural.serial();
    }

    /** Only actual Tempestad strikes call this. Its cosmetic satellite bolts cannot charge a field. */
    public static void absorb(ServerLevel level, Vec3 hit) {
        if (GlobalCombat.event(level) != WorldEvent.COLLAPSE) return;
        for (var entry : active.entrySet()) {
            var c = entry.getKey();
            int radius = entry.getValue().radius;
            if (c == null || !c.isAlive() || c.level() != level || !GlobalCombat.collapse(c)
                || c.distanceToSqr(hit) > radius * radius || charged(c)) continue;
            c.getPersistentData().putLong(CHARGED, WorldEvents.get(level.getServer()).natural.serial());
            level.playSound(null, c.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 3f, .55f);
            for (var p : level.players()) if (p.distanceToSqr(c) <= 64 * 64)
                p.sendSystemMessage(Component.translatable("hc5core.events.charged"));
            sparks(level, c);
        }
    }

    private static void sparks(ServerLevel level, Creeper c) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.getX(), c.getY()+1.65, c.getZ(), 28, 1, 1, 1, .15);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.getX(), c.getY()+1.65, c.getZ(), 9, .7, .7, .7, .06);
    }

    private static boolean valid(ServerPlayer p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && !p.getAbilities().flying;
    }

    public static boolean collapsing(Creeper c) {
        return c.getPersistentData().contains(REMAINING);
    }

    // Retain the real source until vanilla can detonate it once. Persist the countdown
    // so reloading the chunk neither resets the fuse nor skips straight to damage.
    public static boolean hold(Creeper c, ServerLevel world, int power) {
        var data = c.getPersistentData();
        if (collapsing(c)) {
            int ticks = data.getInt(REMAINING) - 1;
            if (ticks % 4 == 0 && charged(c)) sparks(world, c);
            data.putInt(REMAINING, ticks);
            if (ticks >= HORIZON_TICKS && !c.isInvisible()) {
                // Shrink from the actual grown size, even under a low ceiling. Each step
                // uses the persisted base scale, so a chunk reload can resume mid-shrink.
                int left = ticks - HORIZON_TICKS;
                var scale = c.getAttribute(Attributes.SCALE);
                if (scale != null) {
                    double ratio = (double) left / (left + 1);
                    scale.setBaseValue(.0625 + (scale.getBaseValue() - .0625) * ratio * ratio);
                }
            }
            if (ticks == HORIZON_TICKS) {
                c.setInvisible(true);
                world.sendParticles(CreeperBlast.HORIZON.get(), c.getX(), c.getY() + 1.65, c.getZ(),
                    0, power, HORIZON_TICKS, GlobalCombat.collapse(c) ? 1.75 : 0, 1);
            }
            return ticks > 0;
        }
        data.putInt(REMAINING, COLLAPSE_TICKS);
        active.remove(c);
        c.ignite();
        c.setNoAi(true);
        c.setNoGravity(true);
        c.setInvulnerable(true);
        c.setCustomNameVisible(false);
        c.setDeltaMovement(Vec3.ZERO);
        var scale = c.getAttribute(Attributes.SCALE);
        if (scale != null) {
            var growth = scale.getModifier(GROWTH);
            if (growth != null) {
                scale.removeModifier(GROWTH);
                scale.setBaseValue(scale.getBaseValue() + growth.amount());
            }
        }
        world.playSound(null, c.blockPosition(), COLLAPSE.value(), SoundSource.HOSTILE, 1.6f, 1f);
        return true;
    }

    public static void tick(Creeper c, ServerLevel world, int elapsed, int limit) {
        var scale = c.getAttribute(Attributes.SCALE);
        var settings = Core.combat(c);
        boolean enabled = Core.tacticsEnabled(c);
        if (enabled && !c.isIgnited() && c.getTarget() instanceof ServerPlayer target && valid(target)
            && c.distanceToSqr(target) <= Math.pow(settings.triggerDistance.get(), 2) && c.hasLineOfSight(target)) {
            c.setSwellDir(1);
            if (!Core.cancelable(c)) c.ignite();
        }
        if (!enabled || !c.isIgnited() && c.getSwellDir() <= 0) {
            c.getPersistentData().remove(CHARGED);
            if (scale != null) scale.removeModifier(GROWTH);
            active.remove(c);
            if (enabled && c.tickCount % 8 == 0)
                world.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL,
                    c.getX(), c.getY(.5), c.getZ(), 4, .25, .25, .25, .025);
            return;
        }
        c.getNavigation().stop();
        var field = active.computeIfAbsent(c, ignored -> new Singularity());
        field.progress = (elapsed + 1.0) / Math.max(1, limit);
        double t = Math.min(1, field.progress);
        if (scale != null && elapsed % 2 == 0) {
            double growth = elapsed + 2 >= limit ? 1 : t * t;
            double add = Math.max(0, settings.finalScale.get() - scale.getBaseValue()) * growth;
            double size = scale.getBaseValue() + add;
            // Low ceilings cap physical growth. The field continues to charge.
            if (world.noCollision(c, AABB.ofSize(c.position().add(0, .85 * size, 0), .6 * size, 1.7 * size, .6 * size)))
                scale.addOrUpdateTransientModifier(new AttributeModifier(GROWTH, add, AttributeModifier.Operation.ADD_VALUE));
        }
        // Overlap the original pulse so the field sounds continuous as it accelerates.
        if (elapsed >= field.nextPulse && (elapsed == 0 || limit - elapsed >= 4)) {
            world.playSound(null, c.blockPosition(), PULSE.value(), SoundSource.HOSTILE, 1.3f, (float)(.8 + .5 * t));
            field.nextPulse = elapsed + (int)Math.round(8 - 4 * t);
        }
        var event = GlobalCombat.event(c);
        boolean horizon = event == WorldEvent.HORIZON;
        int radius = field.radius = GlobalCombat.radius(event, settings.range(), t);
        if (charged(c) && elapsed % 5 == 0) sparks(world, c);
        if (elapsed % 3 == 0 || horizon && t >= 1)
            PacketDistributor.sendToPlayersTrackingEntity(c, new GravityWave(c.getId(), radius, elapsed, (float)t, horizon));
        if (elapsed < Math.min(10, limit / 5)) return;
        boolean pulse = horizon && !field.pulsed;
        if (pulse) {
            field.pulsed = true;
            world.playSound(null, c.blockPosition(), PULSE.value(), SoundSource.HOSTILE, 2f, .5f);
        }
        if (horizon) {
            for (var shot : world.getEntitiesOfClass(Projectile.class, c.getBoundingBox().inflate(radius))) {
                if (shot.onGround() || shot.getDeltaMovement().lengthSqr() < .001
                    || shot.distanceToSqr(c) > radius * radius || !c.hasLineOfSight(shot)) continue;
                var velocity = shot.getDeltaMovement();
                var inward = c.getBoundingBox().getCenter().subtract(shot.position()).normalize();
                shot.setDeltaMovement(velocity.normalize().add(inward.scale(.06 * t)).normalize().scale(velocity.length()));
                shot.hasImpulse = true;
            }
        }
        for (ServerPlayer p : world.getEntitiesOfClass(ServerPlayer.class, c.getBoundingBox().inflate(radius), Singularity::valid)) {
            if (p.distanceToSqr(c) > radius * radius || !c.hasLineOfSight(p)) continue;
            Vec3 offset = c.position().subtract(p.position()).multiply(1, 0, 1);
            if (offset.lengthSqr() > .36) {
                double factor = GlobalCombat.pullFactor(event, offset.length(), radius, t);
                double force = settings.gravity.get() * (.60 + .90 * t) * factor * (pulse ? 1.8 : 1);
                Vec3 inward = offset.normalize();
                // Bend the existing pull without adding speed. Ease back to radial inside sword reach.
                double turn = Math.clamp((offset.length() - 2.5) / 3, 0, 1) * (.66 + .24 * t);
                Vec3 pull = horizon ? inward : inward.yRot((float)turn);
                double impulse = Math.min(force, .39 * factor - p.getDeltaMovement().dot(pull));
                if (impulse > 0) {
                    if (event == null) {
                        p.push(pull.x * impulse, 0, pull.z * impulse);
                        p.hurtMarked = true;
                    } else WorldEvents.get(world.getServer()).pull(p, pull.scale(impulse));
                }
            }
            if (elapsed % 4 == 0 || !p.hasEffect(MobEffects.MOVEMENT_SLOWDOWN))
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, settings.slowLevel.get() - 1, false, false, true), c);
            if (SurvivalChallenges.allowed(p, c)) field.pulled.put(p, world.getGameTime());
        }
    }

    private boolean affected(ServerPlayer p) {
        return pulled.getOrDefault(p, -10L) >= p.level().getGameTime() - 1;
    }

    static void kill(ServerPlayer p, Creeper c, DamageSource source, CompoundTag state) {
        var field = active.get(c);
        if (field == null || !field.affected(p) || !SurvivalChallenges.allowed(p, c)) return;
        if (field.progress >= .8 && source.is(DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() == p
            && p.getMainHandItem().is(ItemTags.SWORDS) && BestiaryGoals.studied(state, CreeperBlast.Variant.SINGULARIDAD))
            state.putInt("goal41", 1);
        if (source.getDirectEntity() instanceof Arrow arrow && arrow.getOwner() == p
            && p.distanceToSqr(c) >= 36 && field.progress <= .5) state.putInt("goal43", 1);
    }

    static void pearl(EntityTeleportEvent.EnderPearl event) {
        var p = event.getPlayer();
        if (event.isCanceled() || !valid(p)) return;
        for (var entry : active.entrySet()) {
            var c = entry.getKey();
            var field = entry.getValue();
            if (c == null || !c.isAlive() || c.level() != p.level() || field.progress < .5
                || !field.affected(p) || !SurvivalChallenges.allowed(p, c)) continue;
            int radius = field.radius;
            if (p.distanceToSqr(c) <= radius * radius && c.distanceToSqr(event.getTargetX(), event.getTargetY(), event.getTargetZ()) > radius * radius) {
                escapes.put(p, new Escape(c.position(), radius, p.level().getGameTime(), p.level().dimension().location()));
                return;
            }
        }
    }

    static void checkEscape(ServerPlayer p) {
        var escape = escapes.get(p);
        if (escape == null) return;
        long age = p.level().getGameTime() - escape.tick;
        if (age == 0) return;
        escapes.remove(p);
        if (age > 2 || !valid(p) || !BestiaryGoals.eligible(p) || !escape.dimension.equals(p.level().dimension().location())
            || p.distanceToSqr(escape.center) <= escape.radius * escape.radius) return;
        var state = BestiaryGoals.ledger(p);
        state.putInt("goal42", 1);
        BestiaryGoals.update(p, state);
    }

    private Singularity() {}
}
