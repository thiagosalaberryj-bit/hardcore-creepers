package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.CreeperPlayerTargetGoal;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SwellGoal.class)
abstract class SwellGoalMixin {
    @Shadow @Final private Creeper creeper;

    // SwellGoal stops navigation before checking sight. Keep walking around a nearby wall.
    @ModifyReturnValue(method = "canUse", at = @At("RETURN"))
    private boolean hc5$keepTrackingBehindCover(boolean canSwell) {
        if (!canSwell || creeper.getSwellDir() > 0 || creeper.isIgnited()
            || !(creeper.getTarget() instanceof Player player)
            || !CreeperPlayerTargetGoal.tracksBehindCover(creeper)) return canSwell;
        return creeper.getSensing().hasLineOfSight(player);
    }
}
