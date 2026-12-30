package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Core;
import ar.hardcorecreepers.core.GlobalCombat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExplosionDamageCalculator.class)
abstract class ExplosionDamageMixin {
    // Modify the raw damage of the original explosion, never create another hit.
    // The variant multiplier is applied once in LivingDamageEvent.Pre after armor.
    @Inject(method="getEntityDamageAmount", at=@At("RETURN"), cancellable=true)
    private void hc5$floor(Explosion explosion, Entity victim, CallbackInfoReturnable<Float> cir) {
        if (!(victim instanceof Player) || !(explosion.getDirectSourceEntity() instanceof Creeper c)
            || !c.getTags().contains("hc5_ready") || c.level().isClientSide()) return;
        float floor = Core.coverPenetration(c);
        double reach = explosion.radius() * 2.0;
        if (reach <= 0) return;
        double distance = victim.position().distanceTo(explosion.center());
        if (distance > reach) return;
        double impact = (1 - distance / reach) * floor;
        float minimum = (float)(int)((impact * impact + impact) * 0.5 * 7.0 * reach + 1.0);
        float raw = floor > 0 ? Math.max(cir.getReturnValueF(), minimum) : cir.getReturnValueF();
        // The Collapse calculator applies its own curve after this shared cover floor.
        cir.setReturnValue(GlobalCombat.collapse(c) ? raw :
            Core.playerBlast(c, explosion.radius(), distance, raw, 0));
    }
}
