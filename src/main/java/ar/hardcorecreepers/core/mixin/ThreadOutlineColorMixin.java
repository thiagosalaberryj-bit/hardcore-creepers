package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.ThreatOutline;
import ar.hardcorecreepers.core.client.FlashbangClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
abstract class ThreadOutlineColorMixin {
    @WrapOperation(method="renderLevel", at=@At(value="INVOKE", target="Lnet/minecraft/world/entity/Entity;getTeamColor()I"))
    private int hc5$threadColor(Entity entity, Operation<Integer> original) {
        if (entity instanceof ThreatOutline threat && FlashbangClient.blinded()) {
            boolean dark = BlastPreferences.darkFlash();
            if (threat.hc5$outlineTarget()==ThreatOutline.GHOST) return dark ? 0x81ECFF : 0x37D6FF;
            return dark ? 0xFFFFFF : 0x000000;
        }
        return original.call(entity);
    }
}
