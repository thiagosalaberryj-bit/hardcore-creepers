package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.CreeperBlast;
import ar.hardcorecreepers.core.Core;
import ar.hardcorecreepers.core.CreeperPlayerTargetGoal;
import ar.hardcorecreepers.core.CreeperTactics;
import ar.hardcorecreepers.core.Flashbang;
import ar.hardcorecreepers.core.StormBlink;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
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
abstract class CreeperMixin {
    @Unique private static final ResourceLocation hc52$SPEED_CHARGE =
        ResourceLocation.fromNamespaceAndPath("hc5core", "tempestad_charge");
    @Unique private static final double hc52$SPEED_PER_CHARGE = 0.02;
    @Unique private static final double hc52$MAX_SPEED_BONUS = 5 * hc52$SPEED_PER_CHARGE;
    @Unique private static final int hc52$PRESSURE_STAGE_TICKS = 40;
    @Unique private static final int hc52$MAX_PRESSURE_STAGE = 5;
    @Unique private static final int hc52$PRESSURE_RESET_TICKS = 100;
    @Unique private static final int hc52$FIRST_PURSUIT_INTERVAL = 48;

    @Shadow private int swell;
    @Shadow private int maxSwell;
    @Unique private int hc5$nextFlash;
    @Unique private int hc52$pressureTicks;
    @Unique private int hc52$lastPressureTick;
    @Unique private int hc52$lastPursuitBolt = -100;
    @Unique private ServerPlayer hc5$flashbangListener;
    @Unique private int hc5$flashbangLastSeen;
    @Unique private int hc5$lastFlashbangWarning;

    @Inject(method="registerGoals", at=@At("TAIL"))
    private void hc5$addTactics(CallbackInfo ci) {
        Creeper creeper = (Creeper)(Object)this;
        creeper.goalSelector.addGoal(3, new CreeperTactics(creeper));
    }

    @Inject(method="tick", at=@At("HEAD"))
    private void hc5$tick(CallbackInfo ci) {
        Creeper c = (Creeper)(Object)this;
        if (!(c.level() instanceof ServerLevel level) || !c.isAlive() || !c.getTags().contains("hc5_ready") || c.getTags().contains("hc4_blast")) return;
        // Lock only after vanilla AI has actually started the fuse.
        if (c.getSwellDir() > 0 && !c.isIgnited() && !Core.cancelable(c)) c.ignite();
        if (c.getTags().contains("hc4_flashbang")) hc5$warnFlashbangTarget(level, c);
        if (!c.getTags().contains("hc4_tempestad")) return;
        hc52$tickTempestad(level, c);
    }

    @Unique
    private void hc52$tickTempestad(ServerLevel level, Creeper c) {
        var speed = c.getAttribute(Attributes.MOVEMENT_SPEED);
        var charge = speed == null ? null : speed.getModifier(hc52$SPEED_CHARGE);
        // Older worlds can contain a permanent +0.25 modifier.
        if (charge != null && charge.amount() > hc52$MAX_SPEED_BONUS) {
            speed.addOrReplacePermanentModifier(new AttributeModifier(hc52$SPEED_CHARGE,
                hc52$MAX_SPEED_BONUS, AttributeModifier.Operation.ADD_VALUE));
        }
        boolean pursuing = c.getTarget() instanceof Player player && player.isAlive() && c.canAttack(player)
            && c.distanceToSqr(player) <= 400;
        if (pursuing) {
            hc52$lastPressureTick = c.tickCount;
            hc52$pressureTicks = Math.min(hc52$pressureTicks + 1, hc52$PRESSURE_STAGE_TICKS * hc52$MAX_PRESSURE_STAGE);
        } else if (c.tickCount - hc52$lastPressureTick >= hc52$PRESSURE_RESET_TICKS) {
            hc52$pressureTicks = 0;
            if (charge != null) speed.removeModifier(hc52$SPEED_CHARGE);
        }

        if (c.tickCount % 5 == 0 && !c.isInvisible()) hc52$showCharges(level, c);
        if (swell == 0) hc5$nextFlash = 0;
        if (c.getSwellDir() > 0 || c.isIgnited()) {
            int fuse = hc52$effectiveFuse(maxSwell);
            if (swell >= hc5$nextFlash && swell < fuse) {
                Vec3 strike = c.position().add((c.getRandom().nextDouble() - 0.5) * 3, 0,
                    (c.getRandom().nextDouble() - 0.5) * 3);
                hc52$visualBolt(level, strike, true);
                hc51$sound(level, strike);
                hc5$nextFlash = swell + Math.max(3, Math.ceilDiv(fuse - swell, 4));
            }
            return;
        }

        if (!pursuing || swell != 0) return;
        boolean enhanced = Core.tacticsEnabled(c);
        // Let a newly spawned creeper land and show its approach before its first shift.
        if (enhanced && (hc52$pressureTicks < 8 || (charge != null && charge.amount() >= hc52$MAX_SPEED_BONUS))) return;
        int interval = enhanced ? Core.stormChargeTicks() : hc52$FIRST_PURSUIT_INTERVAL - 7 * hc52$pressureStage();
        if (c.tickCount - hc52$lastPursuitBolt >= interval) {
            Vec3 center = c.position();
            if (hc52$visualBolt(level, center, true) && hc52$charge(c)) {
                // Apply damage once per new charge. The actual bolt stays visual-only.
                for (ServerPlayer nearby : level.players()) {
                    if (nearby.isAlive() && !nearby.isSpectator() && !nearby.isCreative()
                        && c.distanceToSqr(nearby) <= 25 && c.hasLineOfSight(nearby)) {
                        nearby.hurt(level.damageSources().lightningBolt(), 1.0f);
                    }
                }
                // Damage belongs to the original strike, never to the landing point.
                if (enhanced) {
                    int count = charge == null ? 1 : 1 + (int)Math.round(charge.amount() / hc52$SPEED_PER_CHARGE);
                    StormBlink.tryShift(level, c, count);
                }
            }
            hc52$boltRing(level, center, 5, 3.5);
            hc51$sound(level, center);
            hc52$lastPursuitBolt = c.tickCount;
        }
    }

    @Unique
    private int hc52$pressureStage() {
        return hc52$pressureTicks / hc52$PRESSURE_STAGE_TICKS;
    }

    @Unique
    private int hc52$effectiveFuse(int baseFuse) {
        int minimum = Math.min(baseFuse, Math.max(10, Math.ceilDiv(baseFuse, 3)));
        return baseFuse - (baseFuse - minimum) * hc52$pressureStage() / hc52$MAX_PRESSURE_STAGE;
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD",
        target = "Lnet/minecraft/world/entity/monster/Creeper;maxSwell:I", opcode = Opcodes.GETFIELD, ordinal = 0))
    private int hc52$explosionThreshold(int baseFuse) {
        Creeper creeper = (Creeper) (Object) this;
        // Only shorten the detonation check. Keep the configured Fuse and vanilla cancellation.
        if (hc52$pressureTicks < hc52$PRESSURE_STAGE_TICKS || creeper.getSwellDir() <= 0
            || !creeper.getTags().contains("hc4_tempestad") || creeper.getTags().contains("hc4_blast")) return baseFuse;
        return hc52$effectiveFuse(baseFuse);
    }

    @Unique
    private void hc5$warnFlashbangTarget(ServerLevel level, Creeper creeper) {
        int tick = creeper.tickCount;
        double range = creeper.getAttributeValue(Attributes.FOLLOW_RANGE);
        ServerPlayer player = hc5$flashbangListener;
        if (player != null && (player.level() != level || !player.isAlive() || player.isCreative()
            || player.isSpectator() || creeper.distanceToSqr(player) > range * range
            || tick - hc5$flashbangLastSeen > 40)) {
            player = null;
        }
        if (tick % 4 == 0) {
            var conditions = TargetingConditions.forCombat().range(range);
            // The warning can start before the navigation has a route to the player.
            Player visible = creeper.getTarget() instanceof ServerPlayer target && conditions.test(creeper, target)
                ? target : level.getNearestPlayer(conditions, creeper);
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
        float volume = Mth.lerp(proximity, 0.25F, 1.4F);
        player.connection.send(new ClientboundSoundPacket(Flashbang.WARNING,
            SoundSource.HOSTILE, soundOrigin.x, soundOrigin.y, soundOrigin.z, volume, 1.0F,
            creeper.getRandom().nextLong()));
        hc5$lastFlashbangWarning = tick;
    }

    @Unique
    private static int hc5$flashbangWarningInterval(double distance) {
        if (distance <= 20) return 4;
        if (distance <= 40) return 10;
        if (distance <= 60) return 20;
        return 40;
    }

    @ModifyArg(method = "registerGoals", index = 1,
        slice = @Slice(from = @At(value = "NEW",
            target = "net/minecraft/world/entity/ai/goal/target/NearestAttackableTargetGoal")),
        at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/entity/ai/goal/GoalSelector;addGoal(ILnet/minecraft/world/entity/ai/goal/Goal;)V"))
    private Goal hc5$playerTarget(Goal original) {
        return new CreeperPlayerTargetGoal((Creeper) (Object) this);
    }

    @Redirect(method = "explodeCreeper", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"))
    private Explosion hc5$explodeVariant(Level level, Entity source, double x, double y, double z,
                                        float power, Level.ExplosionInteraction interaction) {
        if (!(level instanceof ServerLevel server) || !source.getTags().contains("hc5_ready")) {
            return level.explode(source, x, y, z, power, interaction);
        }
        CreeperBlast blast = CreeperBlast.fromTags(source.getTags(), power);
        boolean lab = source.getTags().contains("hc4_blast");
        if (!lab && blast.variant() == CreeperBlast.Variant.TEMPESTAD) {
            hc52$boltRing(server, source.position(), 12, 4);
        }
        var sound = !lab && blast.variant() == CreeperBlast.Variant.FLASHBANG
            ? Flashbang.EXPLOSION : SoundEvents.GENERIC_EXPLODE;
        return level.explode(source, Explosion.getDefaultDamageSource(level, source), null, x, y, z,
            power, false, interaction, blast, blast, sound);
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
    private void hc52$showCharges(ServerLevel level, Creeper creeper) {
        var speed = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        var charge = speed == null ? null : speed.getModifier(hc52$SPEED_CHARGE);
        int charges = charge == null ? 0 : (int) Math.round(charge.amount() / hc52$SPEED_PER_CHARGE);
        int sparks = 5 + 4 * charges;
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, creeper.getX(), creeper.getY(0.55), creeper.getZ(),
            sparks, 0.45, 0.65, 0.45, 0.04);
    }

    @Unique
    private void hc52$boltRing(ServerLevel level, Vec3 center, int count, double radius) {
        for (int i = 0; i < count; i++) {
            double angle = i * Math.TAU / count;
            hc52$visualBolt(level, center.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius), false);
        }
    }

    @Unique
    private boolean hc52$visualBolt(ServerLevel level, Vec3 pos, boolean showImpact) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return false;
        bolt.moveTo(pos.x, pos.y, pos.z);
        bolt.setVisualOnly(true);
        bolt.setSilent(!showImpact);
        bolt.addTag("hc5_cosmetic_bolt");
        if (!level.addFreshEntity(bolt)) return false;
        if (showImpact) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,pos.x,pos.y+1.5,pos.z,24,.4,1.3,.4,.04);
            level.sendParticles(ParticleTypes.FLASH,pos.x,pos.y+1.5,pos.z,1,0,0,0,0);
        }
        return true;
    }

    @Unique
    private void hc51$sound(ServerLevel level, Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.TRIDENT_THUNDER, SoundSource.HOSTILE, 2f, 1.3f);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2f, .8f);
    }
}
