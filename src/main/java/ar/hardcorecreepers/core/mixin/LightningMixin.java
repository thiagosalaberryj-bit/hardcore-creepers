package ar.hardcorecreepers.core.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightningBolt.class)
abstract class LightningMixin {
    @Unique private int hc5$age;
    // Cosmetic bolts must not affect mobs, fire, rods or copper. Client rendering remains vanilla.
    @Inject(method="tick", at=@At("HEAD"), cancellable=true)
    private void hc5$onlyVisual(CallbackInfo ci) {
        LightningBolt bolt = (LightningBolt)(Object)this;
        if (bolt.level() instanceof ServerLevel && bolt.getTags().contains("hc5_cosmetic_bolt")) {
            if (++hc5$age >= 8) bolt.discard();
            ci.cancel();
        }
    }
}
