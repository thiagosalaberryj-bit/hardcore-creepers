package ar.hardcorecreepers.core.mixin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
abstract class CreeperMixin {
    @Unique private static final ResourceLocation hc52$SPEED_CHARGE =
        ResourceLocation.fromNamespaceAndPath("hc5core", "tempestad_charge");
    @Unique private static final double hc52$SPEED_PER_CHARGE = 0.05;
    @Unique private static final double hc52$MAX_SPEED_BONUS = 0.25;
    @Unique private static final int hc52$PURSUIT_COOLDOWN_TICKS = 80;

    @Shadow private int swell;
    @Shadow private int maxSwell;
    @Unique private int hc5$nextFlash;
    @Unique private int hc52$pursuitCooldown;

    @Inject(method="tick", at=@At("HEAD"))
    private void hc5$tick(CallbackInfo ci) {
        Creeper c = (Creeper)(Object)this;
        if (!(c.level() instanceof ServerLevel level) || !c.isAlive() || !c.getTags().contains("hc5_ready") || c.getTags().contains("hc4_blast")) return;
        // Lock only after vanilla AI has actually started the fuse.
        if (c.getTags().contains("hc5_irreversible") && c.getSwellDir() > 0 && !c.isIgnited()) c.ignite();
        if (!c.getTags().contains("hc4_tempestad")) return;
        if (hc52$pursuitCooldown > 0) --hc52$pursuitCooldown;
        if (swell == 0) hc5$nextFlash = 0;
        if (c.getSwellDir() > 0 || c.isIgnited()) {
            if (hc5$nextFlash < maxSwell && swell >= hc5$nextFlash) {
                Vec3 strike = c.position().add((c.getRandom().nextDouble() - 0.5) * 3, 0,
                    (c.getRandom().nextDouble() - 0.5) * 3);
                hc52$visualBolt(level, strike);
                hc51$sound(level, strike);
                hc5$nextFlash += 6;
            }
            return;
        }

        if (swell == 0 && hc52$pursuitCooldown == 0 && c.getTarget() instanceof Player player
            && player.isAlive() && c.distanceToSqr(player) <= 400
            && c.getDeltaMovement().horizontalDistanceSqr() > 0.0025) {
            Vec3 center = c.position();
            if (hc52$visualBolt(level, center)) hc52$charge(c);
            hc52$boltRing(level, center, 5, 3.5);
            hc51$sound(level, center);
            hc52$pursuitCooldown = hc52$PURSUIT_COOLDOWN_TICKS;
        }
    }

    @Inject(method="explodeCreeper", at=@At("HEAD"))
    private void hc51$finalBurst(CallbackInfo ci) {
        Creeper c = (Creeper)(Object)this;
        if (!(c.level() instanceof ServerLevel level) || !c.getTags().contains("hc5_ready") || !c.getTags().contains("hc4_tempestad") || c.getTags().contains("hc4_blast")) return;
        hc52$boltRing(level, c.position(), 12, 4);
        hc51$sound(level, c.position());
    }

    @Unique
    private void hc52$charge(Creeper creeper) {
        AttributeInstance speed = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        AttributeModifier charge = speed.getModifier(hc52$SPEED_CHARGE);
        double bonus = charge == null ? 0 : charge.amount();
        if (bonus >= hc52$MAX_SPEED_BONUS) return;

        speed.addOrReplacePermanentModifier(new AttributeModifier(hc52$SPEED_CHARGE,
            Math.min(bonus + hc52$SPEED_PER_CHARGE, hc52$MAX_SPEED_BONUS), AttributeModifier.Operation.ADD_VALUE));
    }

    @Unique
    private void hc52$boltRing(ServerLevel level, Vec3 center, int count, double radius) {
        for (int i = 0; i < count; i++) {
            double angle = i * Math.TAU / count;
            hc52$visualBolt(level, center.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius));
        }
    }

    @Unique
    private boolean hc52$visualBolt(ServerLevel level, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return false;
        bolt.moveTo(pos.x, pos.y, pos.z);
        bolt.setVisualOnly(true);
        bolt.addTag("hc5_cosmetic_bolt");
        if (!level.addFreshEntity(bolt)) return false;
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,pos.x,pos.y+1.5,pos.z,24,.4,1.3,.4,.04);
        level.sendParticles(ParticleTypes.FLASH,pos.x,pos.y+1.5,pos.z,1,0,0,0,0);
        return true;
    }
    @Unique private void hc51$sound(ServerLevel level, Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.TRIDENT_THUNDER, SoundSource.HOSTILE, 2f, 1.3f);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2f, .8f);
    }
}
