package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.PulseIsland;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class IslandDeckMixin {
    @ModifyReturnValue(method="collide",at=@At("RETURN"))
    private Vec3 hc5$islandDeck(Vec3 motion) {
        return (Object)this instanceof LivingEntity p ? PulseIsland.support(p,motion) : motion;
    }
}
