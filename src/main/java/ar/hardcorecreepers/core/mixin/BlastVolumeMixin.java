package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.CreeperBlast;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Explosion.class)
abstract class BlastVolumeMixin {
    @ModifyArg(method = "finalizeExplosion", index = 5, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
    private float hc5$blastVolume(float original) {
        if (((Explosion) (Object) this).getSmallExplosionParticles() instanceof CreeperBlast blast) {
            return original * BlastPreferences.of(blast.variant()).volume();
        }
        return original;
    }

    @ModifyArg(method = "finalizeExplosion", index = 6, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
    private float hc5$blastPitch(float original) {
        if (((Explosion) (Object) this).getSmallExplosionParticles() instanceof CreeperBlast blast) {
            if (blast.variant() == CreeperBlast.Variant.SINGULARIDAD) return 1f;
            if (blast.variant() == CreeperBlast.Variant.DEMOLEDOR) return original * .72f;
            if (blast.variant() == CreeperBlast.Variant.CORRUPTOR) return original * .64f;
        }
        return original;
    }
}
