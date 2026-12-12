package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Core;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(MeleeAttackGoal.class)
abstract class MeleeAttackGoalMixin {
    @Shadow @Final protected PathfinderMob mob;

    // This is the delay to start (or resume) pursuit. Leave attack speed and active path updates alone.
    @ModifyConstant(method = "canUse", constant = @Constant(longValue = 20L))
    private long hc5$resumePursuit(long original) {
        if (mob instanceof Creeper c && c.getTarget() instanceof Player p && Core.tacticsEnabled(c)) {
            return c.distanceToSqr(p) <= 24 * 24 && c.getSensing().hasLineOfSight(p) ? 4L : original;
        }
        return original;
    }
}
