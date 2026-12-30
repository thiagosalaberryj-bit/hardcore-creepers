package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Collectibles;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Painting.class)
abstract class FamilyPaintingMixin {
    // Preserve the exclusive variant when moving the artwork.
    @Inject(method="dropItem", at=@At("HEAD"), cancellable=true)
    private void hc5$familyPortrait(Entity breaker, CallbackInfo ci) {
        var painting = (Painting)(Object)this;
        var artwork = Collectibles.artwork(painting);
        if (artwork.isEmpty()) return;
        ci.cancel();
        if (!painting.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) return;
        painting.playSound(net.minecraft.sounds.SoundEvents.PAINTING_BREAK, 1, 1);
        if (!(breaker instanceof Player player && player.hasInfiniteMaterials()))
            painting.spawnAtLocation(artwork);
    }
}
