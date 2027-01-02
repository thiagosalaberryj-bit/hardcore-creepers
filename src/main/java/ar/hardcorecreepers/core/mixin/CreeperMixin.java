package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Bestiary;
import ar.hardcorecreepers.core.CreeperBlast;
import ar.hardcorecreepers.core.Core;
import ar.hardcorecreepers.core.CorruptorGas;
import ar.hardcorecreepers.core.CreeperPlayerTargetGoal;
import ar.hardcorecreepers.core.CreeperTactics;
import ar.hardcorecreepers.core.HunterTrail;
import ar.hardcorecreepers.core.Flashbang;
import ar.hardcorecreepers.core.Kamikaze;
import net.minecraft.world.entity.monster.Monster;
import ar.hardcorecreepers.core.Singularity;
import ar.hardcorecreepers.core.GlobalCombat;
import ar.hardcorecreepers.core.EternalStorm;
import ar.hardcorecreepers.core.CollapseLightning;
import ar.hardcorecreepers.core.StormBlink;
import ar.hardcorecreepers.core.StormFuse;
import ar.hardcorecreepers.core.StormFuseSync;
import ar.hardcorecreepers.core.ThreatOutline;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
abstract class CreeperMixin extends Monster implements StormFuseSync.View, Kamikaze.View, ThreatOutline {
    private CreeperMixin(EntityType<? extends Monster> type, Level level) { super(type, level); }

    @Shadow private void explodeCreeper() { throw new AssertionError(); }
    @Unique private Kamikaze hc5$jump;
    @Unique private HunterTrail hc5$trail;
    @Unique private static final EntityDataAccessor<Integer> hc5$outline =
        SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.INT);

    @Inject(method="defineSynchedData", at=@At("TAIL"))
    private void hc5$defineOutline(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(hc5$outline, -1);
    }

    @Override public int hc5$outlineTarget() { return entityData.get(hc5$outline); }

    @Unique private boolean hc5$outlinedVariant() {
        return getTags().contains("hc4_cazador") || getTags().contains("hc4_kamikaze");
    }

    @Inject(method="readAdditionalSaveData", at=@At("TAIL"))
    private void hc5$migrateOutline(CompoundTag tag, CallbackInfo ci) {
        // Remove the 2.1 permanent flag once. Leave potion effects and later manual flags alone.
        if (!tag.getBoolean("hc5LocalOutline") && hasGlowingTag() && hc5$outlinedVariant()) {
            setGlowingTag(false);
        }
    }

    @Inject(method="addAdditionalSaveData", at=@At("TAIL"))
    private void hc5$saveOutline(CompoundTag tag, CallbackInfo ci) {
        if (hc5$outlinedVariant()) tag.putBoolean("hc5LocalOutline", true);
    }

    @Override
    public boolean hc5$airborne() {
        return hc5$jump != null && hc5$jump.airborne() && !onGround();
    }

    @Override
    public void travel(Vec3 input) {
        if (hc5$jump != null && hc5$jump.moving() && isAlive()) hc5$jump.travel((Creeper)(Object)this);
        else super.travel(input);
    }

    @Inject(method="tick", at=@At("RETURN"))
    private void hc5$land(CallbackInfo ci) {
        if (!level().isClientSide) {
            // Scoreboard tags are server-only. The client needs the ghost marker even outside events.
            int target = getTags().contains("hc4_fantasma") ? ThreatOutline.GHOST : -1;
            if (hc5$outlinedVariant()) {
                boolean dangerous = getTags().contains("hc4_cazador") || hc5$airborne()
                    || swell > 0 || ((Creeper)(Object)this).isIgnited();
                target = dangerous && getTarget() instanceof Player p && p.isAlive() ? p.getId() : 0;
            }
            if (target != hc5$outlineTarget()) entityData.set(hc5$outline, target);
        }
        if (hc5$jump != null && isAlive() && hc5$jump.landed((Creeper)(Object)this)) {
            hc5$jump = null;
            explodeCreeper();
            Kamikaze.afterLanding((Creeper)(Object)this);
        }
    }

    @Unique private static final ResourceLocation hc52$SPEED_CHARGE =
        ResourceLocation.fromNamespaceAndPath("hc5core", "tempestad_charge");
    @Unique private static final double hc52$SPEED_PER_CHARGE = 0.02;
    @Unique private static final ResourceLocation hc5$OVERLOAD = ResourceLocation.parse("hc5core:overload");
    @Unique private static final double hc52$MAX_SPEED_BONUS = 5 * hc52$SPEED_PER_CHARGE;
    @Unique private static final int hc52$PRESSURE_STAGE_TICKS = 40;
    @Unique private static final int hc52$MAX_PRESSURE_STAGE = 5;
    @Unique private static final int hc52$PRESSURE_RESET_TICKS = 100;
    @Unique private static final int hc52$FIRST_PURSUIT_INTERVAL = 48;

    @Shadow private int swell;
    @Shadow private int maxSwell;
    @Shadow private int explosionRadius;
    @Shadow private int oldSwell;
    @Unique private StormFuse hc5$fuse;
    @Unique private boolean hc5$cooling;
    @Unique private boolean hc5$clientStorm;
    @Unique private boolean hc5$labTimer;
    @Unique private static final DustParticleOptions hc5$ARC =
        new DustParticleOptions(new Vector3f(.36f, .95f, 1), 1.25f);
    @Unique private int hc52$pressureTicks;
    @Unique private int hc52$lastPressureTick;
    @Unique private int hc52$lastPursuitBolt = -100;
    @Unique private int hc52$lastThunder = -100;
    @Unique private int hc5$shiftAttempt;
    @Unique private ServerPlayer hc5$flashbangListener;
    @Unique private int hc5$flashbangLastSeen;
    @Unique private int hc5$lastFlashbangWarning;

    // The directional cue and the Singularity charge have their own sound.
    @WrapWithCondition(method="tick", at=@At(value="INVOKE",
        target="Lnet/minecraft/world/entity/monster/Creeper;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"))
    private boolean hc5$playFuse(Creeper creeper, SoundEvent sound, float volume, float pitch) {
        return sound != SoundEvents.CREEPER_PRIMED || !(creeper.getTags().contains("hc4_flashbang")
            || creeper.getTags().contains("hc4_singularidad"));
    }

    @Inject(method="registerGoals", at=@At("TAIL"))
    private void hc5$addTactics(CallbackInfo ci) {
        Creeper creeper = (Creeper)(Object)this;
        creeper.goalSelector.addGoal(1, new ar.hardcorecreepers.core.Visitors(creeper));
        creeper.goalSelector.addGoal(2, new ar.hardcorecreepers.core.ForestTactics(creeper));
        creeper.goalSelector.addGoal(3, new CreeperTactics(creeper, hc5$trail));
    }

    @Inject(method="tick", at=@At("HEAD"))
    private void hc5$tick(CallbackInfo ci) {
        Creeper c = (Creeper)(Object)this;
        if (!c.level().isClientSide && c.getTags().contains("hc4_singularidad") && Singularity.collapsing(c)) {
            swell = maxSwell - 1;
            c.setSwellDir(1);
            c.setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (hc5$clientStorm && c.level().isClientSide && c.isAlive()
            && (c.getSwellDir() > 0 || c.isIgnited()) && maxSwell - swell <= 10 && swell < maxSwell) {
            hc5$warningRing(c, maxSwell - swell);
        }
        if (!(c.level() instanceof ServerLevel level) || !c.isAlive() || !c.getTags().contains("hc5_ready") || c.getTags().contains("hc4_blast")) return;
        if (c.getTags().contains("hc4_fantasma")) {
            ar.hardcorecreepers.core.Visitors.mark(c,level);
            ar.hardcorecreepers.core.Depths.tick(c, level);
        }
        if (c.getTags().contains("hc4_kamikaze") && Core.tacticsEnabled(c)) {
            if (hc5$jump == null) hc5$jump = new Kamikaze();
            if (hc5$jump.tick(c, level)) {
                swell = 0;
                c.setSwellDir(-1);
                return;
            }
        } else hc5$jump = null;
        if (c.getTags().contains("hc4_singularidad"))
            Singularity.tick(c, level, swell, maxSwell);
        // Lock only after vanilla AI has actually started the fuse.
        if (c.getSwellDir() > 0 && !c.isIgnited() && !Core.cancelable(c)) c.ignite();
        if (c.getTags().contains("hc4_flashbang")) hc5$warnFlashbangTarget(level, c);
        if (c.getTags().contains("hc4_corruptor") && (c.isIgnited() || c.getSwellDir() > 0))
            CorruptorGas.fuse(level, c, swell);
        if (!c.getTags().contains("hc4_tempestad")) return;
        hc52$tickTempestad(level, c);
    }

    @Override
    public StormFuseSync hc5$currentFuse() {
        if (hc5$fuse == null || !hc5$fuse.lit()) return null;
        var c = (Creeper)(Object)this;
        return new StormFuseSync(c.getId(), hc5$fuse.limit(), swell, c.getTags().contains("hc4_test"));
    }

    @Override
    public int hc5$remaining() {
        var c = (Creeper)(Object)this;
        return hc5$clientStorm && (c.getSwellDir() > 0 || c.isIgnited()) ? Math.max(1, maxSwell - swell) : 0;
    }

    @Override
    public boolean hc5$testFuse() { return hc5$labTimer; }

    @Override
    public void hc5$syncFuse(int length, int progress, boolean lab) {
        hc5$labTimer = lab;
        hc5$clientStorm = true;
        maxSwell = Math.max(3, length);
        oldSwell = swell = progress;
    }

    @Unique
    private static void hc5$warningRing(Creeper c, int left) {
        if ((left & 1) != 0) return;
        double radius = c.getBbWidth() * (.65 + .085 * left);
        for (int i = 0; i < 20; i++) {
            double angle = Math.TAU * i / 20 + left * .19;
            c.level().addParticle(hc5$ARC, c.getX() + Math.cos(angle) * radius,
                c.getY(.55), c.getZ() + Math.sin(angle) * radius, 0, 0, 0);
        }
    }

    // Only replace the threshold comparison. Leave the stored Fuse and other variants intact.
    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD",
        target = "Lnet/minecraft/world/entity/monster/Creeper;maxSwell:I", opcode = Opcodes.GETFIELD, ordinal = 0))
    private int hc5$stormThreshold(int configured) {
        return hc5$fuse != null && hc5$fuse.lit() ? hc5$fuse.limit() : configured;
    }

    @Unique
    private void hc52$tickTempestad(ServerLevel level, Creeper c) {
        boolean collapse = GlobalCombat.collapse(c);
        boolean eternal = EternalStorm.active(c);
        EternalStorm.track(c, eternal);
        double reach = collapse ? 1.35 : eternal ? 1.20 : 1;
        var speed = c.getAttribute(Attributes.MOVEMENT_SPEED);
        var charge = speed == null ? null : speed.getModifier(hc52$SPEED_CHARGE);
        // Older worlds can contain a permanent +0.25 modifier.
        if (charge != null && charge.amount() > hc52$MAX_SPEED_BONUS) {
            speed.addOrReplacePermanentModifier(new AttributeModifier(hc52$SPEED_CHARGE,
                hc52$MAX_SPEED_BONUS, AttributeModifier.Operation.ADD_VALUE));
        }
        boolean pursuing = c.getTarget() instanceof Player player && player.isAlive() && c.canAttack(player)
            && c.distanceToSqr(player) <= 400 * reach * reach;
        if (pursuing) {
            hc52$lastPressureTick = c.tickCount;
            hc52$pressureTicks = Math.min(hc52$pressureTicks + 1, hc52$PRESSURE_STAGE_TICKS * hc52$MAX_PRESSURE_STAGE);
        } else if (c.tickCount - hc52$lastPressureTick >= hc52$PRESSURE_RESET_TICKS) {
            hc52$pressureTicks = 0;
            hc5$shiftAttempt = 0;
            if (charge != null) speed.removeModifier(hc52$SPEED_CHARGE);
        }

        if (speed != null) {
            var stored = speed.getModifier(hc52$SPEED_CHARGE);
            double extra = hc52$MAX_SPEED_BONUS - (stored == null ? 0 : stored.amount());
            if (extra > 0 && EternalStorm.overloaded(c)) {
                var old = speed.getModifier(hc5$OVERLOAD);
                if (old == null || old.amount() != extra)
                    speed.addOrUpdateTransientModifier(new AttributeModifier(hc5$OVERLOAD, extra, AttributeModifier.Operation.ADD_VALUE));
            } else speed.removeModifier(hc5$OVERLOAD);
        }
        if (c.tickCount % 5 == 0 && !c.isInvisible()) hc52$showCharges(level, c);
        if (hc5$cooling && swell == 0) {
            // A single puff marks a complete reset, distinct from the pursuit charge sparks.
            level.sendParticles(ParticleTypes.SMOKE, c.getX(), c.getY(.55), c.getZ(), 10, .28, .25, .28, .025);
            hc5$cooling = false;
        }
        if (c.getSwellDir() > 0 || c.isIgnited()) {
            hc5$cooling = false;
            if (hc5$fuse == null) hc5$fuse = new StormFuse();
            if (!hc5$fuse.lit()) {
                swell = hc5$fuse.start(maxSwell, swell);
                StormFuseSync.start(c, hc5$currentFuse());
            }
            int left = hc5$fuse.limit() - swell;
            if (hc5$fuse.strike(swell)) {
                double angle = c.getRandom().nextDouble() * Math.TAU;
                double radius = reach * (.65 + 2.4 * (1 - (double)left / Math.max(1, maxSwell)));
                Vec3 hit = c.position().add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
                if (hc52$visualBolt(level, hit, false)) {
                    hc51$sound(level, hit, c, eternal);
                    if (collapse) Singularity.absorb(level, hit);
                    for (ServerPlayer nearby : hc52$targets(level, c, hit, 1.5 * reach))
                        Bestiary.stormHit(nearby, c, false);
                }
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y + .6, hit.z, 16, .25, .55, .25, .07);
            }
            return;
        }

        if (hc5$fuse != null) hc5$fuse.unlit(pursuing);
        hc5$cooling = swell > 0;
        if (!pursuing || swell != 0) return;
        boolean enhanced = Core.tacticsEnabled(c);
        // Let a newly spawned creeper land and show its approach before its first shift.
        if (enhanced && hc52$pressureTicks < 8) return;
        int interval = enhanced ? Core.stormChargeTicks() : hc52$FIRST_PURSUIT_INTERVAL - 7 * hc52$pressureStage();
        if (collapse) interval = GlobalCombat.chargeInterval(interval);
        if (eternal) interval = Math.max(1, Math.round(interval/1.2f));
        if (c.tickCount - hc52$lastPursuitBolt >= interval) {
            Vec3 center = c.position();
            boolean struck = hc52$visualBolt(level, center, true);
            if (struck) {
                if (collapse) Singularity.absorb(level, center);
                boolean newCharge = !EternalStorm.overloaded(c) && hc52$charge(c);
                for (ServerPlayer nearby : hc52$targets(level, c, center, 5 * reach))
                    Bestiary.stormHit(nearby, c, newCharge);
            }
            // Alternate flanks on every pursuit strike, even after speed has capped.
            if (enhanced && struck) {
                StormBlink.tryShift(level, c, ++hc5$shiftAttempt, hc52$chargeCount(c));
            }
            hc52$boltRing(level, center, 5, 3.5 * reach);
            if (struck) hc51$sound(level, center, c, eternal);
            hc52$lastPursuitBolt = c.tickCount;
        }
    }

    @Unique
    private int hc52$pressureStage() {
        return hc52$pressureTicks / hc52$PRESSURE_STAGE_TICKS;
    }

    @Unique
    private void hc5$warnFlashbangTarget(ServerLevel level, Creeper creeper) {
        int tick = creeper.tickCount;
        double range = creeper.getAttributeValue(Attributes.FOLLOW_RANGE);
        ServerPlayer player = hc5$flashbangListener;
        if (player != null && (player.level() != level || !player.isAlive()
            || (player.isCreative() && creeper.distanceToSqr(player) > 144)
            || player.isSpectator() || creeper.distanceToSqr(player) > range * range
            || tick - hc5$flashbangLastSeen > 40)) {
            player = null;
        }
        if (tick == 1 || tick % 4 == 0 || (player == null && (creeper.isIgnited() || creeper.getSwellDir() > 0))) {
            var conditions = TargetingConditions.forCombat().range(range);
            // The warning can start before the navigation has a route to the player.
            Player visible = creeper.getTarget() instanceof ServerPlayer target && conditions.test(creeper, target)
                ? target : level.getNearestPlayer(conditions, creeper);
            // A nearby creative observer can preview the cue without becoming an AI target.
            // Always give priority to the survival player being chased.
            if (visible == null && (player == null || player.isCreative())) {
                visible = level.getNearestPlayer(creeper.getX(), creeper.getY(), creeper.getZ(), 12,
                    observer -> observer instanceof ServerPlayer sp && sp.isCreative() && sp.isAlive()
                        && !sp.isSpectator() && creeper.hasLineOfSight(sp));
            }
            if (visible instanceof ServerPlayer target) {
                player = target;
                hc5$flashbangLastSeen = tick;
            }
        }
        boolean sameListener = player == hc5$flashbangListener;
        hc5$flashbangListener = player;
        if (player == null) return;

        double distance = creeper.distanceTo(player);
        int interval = hc5$flashbangWarningInterval(distance);
        if (sameListener && tick - hc5$lastFlashbangWarning < interval) return;

        // Keep the direction even at distances where the normal sound attenuation would mute the warning.
        Vec3 fromPlayer = creeper.getEyePosition().subtract(player.getEyePosition());
        double soundDistance = fromPlayer.length();
        Vec3 soundOrigin = soundDistance <= 8 ? creeper.getEyePosition()
            : player.getEyePosition().add(fromPlayer.scale(8.0 / soundDistance));
        float proximity = (float) (1.0 - Mth.clamp(distance / 60.0, 0.0, 1.0));
        float volume = Mth.lerp(proximity, .32F, .88F);
        player.connection.send(new ClientboundSoundPacket(Flashbang.WARNING,
            SoundSource.HOSTILE, soundOrigin.x, soundOrigin.y, soundOrigin.z, volume,
            Mth.lerp(proximity,.85f,1.02f) + (creeper.getRandom().nextFloat()-.5f)*.10f,
            creeper.getRandom().nextLong()));
        hc5$lastFlashbangWarning = tick;
    }

    @Unique
    private static int hc5$flashbangWarningInterval(double distance) {
        if (distance <= 6) return 6;
        if (distance <= 14) return 10;
        if (distance <= 26) return 15;
        if (distance <= 40) return 22;
        return distance <= 60 ? 30 : 42;
    }

    @ModifyArg(method = "registerGoals", index = 1,
        slice = @Slice(from = @At(value = "NEW",
            target = "net/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal")),
        at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/entity/ai/goal/GoalSelector;addGoal(ILnet/minecraft/world/entity/ai/goal/Goal;)V"))
    private Goal hc5$playerTarget(Goal original) {
        hc5$trail = new HunterTrail();
        return new CreeperPlayerTargetGoal((Creeper) (Object) this, hc5$trail);
    }

    @Inject(method = "explodeCreeper", at = @At("HEAD"), cancellable = true)
    private void hc5$collapse(CallbackInfo ci) {
        Creeper c = (Creeper)(Object)this;
        if (c.level() instanceof ServerLevel server && c.getTags().contains("hc5_ready")
            && c.getTags().contains("hc4_singularidad") && Singularity.hold(c, server, explosionRadius * (c.isPowered() ? 2 : 1))) ci.cancel();
    }

    @Redirect(method = "explodeCreeper", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"))
    private Explosion hc5$explodeVariant(Level level, Entity source, double x, double y, double z,
                                        float power, Level.ExplosionInteraction interaction) {
        if (source instanceof Creeper ghost && ar.hardcorecreepers.core.Visitors.protectedGhost(ghost))
            interaction = Level.ExplosionInteraction.NONE;
        if (!(level instanceof ServerLevel server) || !source.getTags().contains("hc5_ready")) {
            return level.explode(source, x, y, z, power, interaction);
        }
        Creeper c = (Creeper) source;
        boolean collapse = GlobalCombat.collapse(c);
        var variant = CreeperBlast.Variant.of(c.getTags());
        boolean singularity = variant == CreeperBlast.Variant.SINGULARIDAD;
        boolean charged = collapse && singularity && Singularity.charged(c);
        var calculator = collapse ? GlobalCombat.collapseBlast(c, power) : null;
        if (collapse) power = GlobalCombat.power(power, singularity, charged);
        boolean eternal = EternalStorm.active(c);
        if (eternal) power *= 1.10f;
        CreeperBlast blast = new CreeperBlast(variant, power, charged ? CreeperBlast.ELECTRIC_BURST
            : collapse && singularity ? CreeperBlast.BLUE_BURST
            : variant == CreeperBlast.Variant.DEMOLEDOR && Core.sandBlast(server,c)
                ? CreeperBlast.SAND_BURST : CreeperBlast.NORMAL_BURST);
        boolean lab = source.getTags().contains("hc4_blast");
        java.util.List<ServerPlayer> struck = java.util.List.of();
        if (!lab && blast.variant() == CreeperBlast.Variant.TEMPESTAD) {
            // Sample cover before the blast destroys blocks. The ring represents one discharge.
            struck = hc52$targets(server, c, source.position(), collapse ? 6.75 : eternal ? 6 : 5);
            if (collapse) Singularity.absorb(server, source.position());
            hc52$boltRing(server, source.position(), 12, collapse ? 5.4 : eternal ? 4.8 : 4);
        }
        var sound = blast.variant() == CreeperBlast.Variant.SINGULARIDAD ? Singularity.IMPACT
            : blast.variant() == CreeperBlast.Variant.FLASHBANG
            ? Flashbang.EXPLOSION : SoundEvents.GENERIC_EXPLODE;
        var explosion = level.explode(source, Explosion.getDefaultDamageSource(level, source), calculator, x, y, z,
            power, false, interaction, blast, blast, sound);
        for (var player : struck) if (player.isAlive()) Bestiary.stormHit(player, (Creeper) source, false);
        if (eternal && hc52$chargeCount(c)>=5) EternalStorm.residual(server,c.position(),power);
        if (collapse && blast.variant()==CreeperBlast.Variant.TEMPESTAD)
            CollapseLightning.afterBlast(server,c.position(),power);
        return explosion;
    }

    @Unique
    private static java.util.List<ServerPlayer> hc52$targets(ServerLevel level, Creeper storm, Vec3 hit, double radius) {
        return level.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && !p.isCreative()
            && p.distanceToSqr(hit) <= radius * radius && storm.hasLineOfSight(p)).toList();
    }

    // Never transfer the runner's permanent fire resistance or variant marker to survivors.
    @Inject(method = "spawnLingeringCloud", at = @At("HEAD"), cancellable = true)
    private void hc5$skipKamikazeCloud(CallbackInfo ci) {
        if (getTags().contains("hc4_managed") && getTags().contains("hc4_kamikaze")) ci.cancel();
    }

    @ModifyArg(method = "spawnLingeringCloud", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), index = 0)
    private Entity hc5$hidePotionSwirls(Entity entity) {
        Creeper creeper = (Creeper) (Object) this;
        if (creeper.getTags().contains("hc4_managed") && entity instanceof AreaEffectCloud cloud) {
            // The client skips terrain particles for air. Keep the cloud and its potion effects.
            cloud.setParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AIR.defaultBlockState()));
        }
        return entity;
    }

    @Unique
    private boolean hc52$charge(Creeper creeper) {
        AttributeInstance speed = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return false;
        AttributeModifier charge = speed.getModifier(hc52$SPEED_CHARGE);
        double bonus = charge == null ? 0 : charge.amount();
        if (bonus >= hc52$MAX_SPEED_BONUS) return false;

        speed.addOrReplacePermanentModifier(new AttributeModifier(hc52$SPEED_CHARGE,
            Math.min(bonus + hc52$SPEED_PER_CHARGE, hc52$MAX_SPEED_BONUS), AttributeModifier.Operation.ADD_VALUE));
        return true;
    }

    @Unique
    private int hc52$chargeCount(Creeper creeper) {
        if (EternalStorm.overloaded(creeper)) return 5;
        var speed = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        var charge = speed == null ? null : speed.getModifier(hc52$SPEED_CHARGE);
        return charge == null ? 0 : (int) Math.round(charge.amount() / hc52$SPEED_PER_CHARGE);
    }

    @Unique
    private void hc52$showCharges(ServerLevel level, Creeper creeper) {
        int charges = hc52$chargeCount(creeper);
        int sparks = 5 + 4 * charges;
        if (charges>0 && EternalStorm.active(creeper)) EternalStorm.aura(level,creeper,charges);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, creeper.getX(), creeper.getY(0.55), creeper.getZ(),
            sparks, 0.45, 0.65, 0.45, 0.04);
    }

    @Unique
    private void hc52$boltRing(ServerLevel level, Vec3 center, int count, double radius) {
        boolean eternal=EternalStorm.active((Creeper)(Object)this);
        for (int i = 0; i < count; i++) {
            double angle = i * Math.TAU / count;
            var pos=center.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
            if(eternal) EternalStorm.secondary(level,pos,i+1);
            else EternalStorm.visualBolt(level,pos,true);
        }
    }

    @Unique
    private boolean hc52$visualBolt(ServerLevel level, Vec3 pos, boolean showImpact) {
        if (!EternalStorm.visualBolt(level,pos,!showImpact || EternalStorm.active((Creeper)(Object)this) || GlobalCombat.collapse((Creeper)(Object)this))) return false;
        if (showImpact) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,pos.x,pos.y+1.5,pos.z,24,.4,1.3,.4,.04);
            level.sendParticles(ParticleTypes.FLASH,pos.x,pos.y+1.5,pos.z,1,0,0,0,0);
        }
        return true;
    }

    @Unique
    private void hc51$sound(ServerLevel level, Vec3 pos, Creeper c, boolean eternal) {
        if (eternal || GlobalCombat.collapse(c)) {
            float gain=c.tickCount-hc52$lastThunder<6?.46f:1.35f;
            if (!eternal) gain*=.48f;
            hc52$lastThunder = c.tickCount;
            level.playSound(null, pos.x, pos.y, pos.z, EternalStorm.TEMPEST, SoundSource.HOSTILE, gain, 1.18f);
            return;
        }
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.TRIDENT_THUNDER, SoundSource.HOSTILE, 2f, 1.3f);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2f, .8f);
    }
}
