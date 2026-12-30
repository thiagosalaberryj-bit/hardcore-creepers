package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Stride;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
abstract class StrideAutoJumpMixin {
    @ModifyReturnValue(method="canAutoJump", at=@At("RETURN"))
    private boolean hc5$walkInstead(boolean original) {
        return original && Stride.active((LocalPlayer)(Object)this) == 0;
    }
}
