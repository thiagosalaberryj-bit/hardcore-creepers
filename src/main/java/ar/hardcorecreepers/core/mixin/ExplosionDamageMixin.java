package ar.hardcorecreepers.core.mixin;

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
            || !c.getTags().contains("hc5_ready") || !c.getTags().contains("hc4_special")) return;
        var tags = c.getTags();
        float floor = tags.contains("hc4_acechador") ? .25f : tags.contains("hc4_emboscador") ? .40f :
            tags.contains("hc4_demoledor") ? .80f : tags.contains("hc4_cazador") ? .50f :
            tags.contains("hc4_kamikaze") ? .65f : tags.contains("hc4_fantasma") ? .90f :
            tags.contains("hc4_corruptor") ? .50f : tags.contains("hc4_tempestad") ? .80f : 0f;
        if (floor <= 0) return;
        double reach = explosion.radius() * 2.0;
        if (reach <= 0) return;
        double distance = victim.position().distanceTo(explosion.center());
        if (distance > reach) return;
        double impact = (1 - distance / reach) * floor;
        float minimum = (float)(int)((impact * impact + impact) * 0.5 * 7.0 * reach + 1.0);
        cir.setReturnValue(Math.max(cir.getReturnValueF(), minimum));
    }
}
