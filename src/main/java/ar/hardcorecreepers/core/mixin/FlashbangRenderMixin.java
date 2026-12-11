package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.client.FlashbangClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameRenderer.class)
abstract class FlashbangRenderMixin {
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;flush()V"))
    private void hc5$renderFlashOnTop(GuiGraphics graphics, DeltaTracker delta, boolean renderLevel) {
        // The world, HUD and open chat have already drawn, and the GUI projection is still active.
        graphics.flush();
        FlashbangClient.render(graphics, delta);
    }
}
