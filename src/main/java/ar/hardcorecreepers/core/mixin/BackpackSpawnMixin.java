package ar.hardcorecreepers.core.mixin;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Both immediate and deferred spawns pass here before loot, upgrades or effects are applied. */
@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedbackpacks.common.EntityBackpackAdditionHandler", remap = false)
abstract class BackpackSpawnMixin {
    @Inject(method = "addBackpack(Lnet/minecraft/world/entity/monster/Monster;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;)V",
        at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void hc5$skipCreeperBackpack(Monster mob, LevelAccessor level, RandomSource random, CallbackInfo ci) {
        if (mob instanceof Creeper) ci.cancel();
    }
}
