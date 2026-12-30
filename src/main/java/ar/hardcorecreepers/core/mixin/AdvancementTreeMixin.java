package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Core;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Filter screen callbacks only, including Better Advancements. Keep the tree and criteria intact. */
@Mixin(AdvancementTree.class)
abstract class AdvancementTreeMixin {
    @WrapWithCondition(method = {"setListener", "tryInsert"}, require = 2,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/AdvancementTree$Listener;onAddAdvancementTask(Lnet/minecraft/advancements/AdvancementNode;)V"))
    private boolean hc5$showTask(AdvancementTree.Listener listener, AdvancementNode node) {
        if (!(listener instanceof ClientAdvancements.Listener && listener instanceof Screen)) return true;
        var id = node.holder().id();
        if (Core.visibleAdvancement(id)) return true;
        // A signed edition remains on display even if the server retires every event.
        if (!id.getPath().equals("events/chronicler")) return false;
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return false;
        var state = ((ClientProgressAccessor) connection.getAdvancements()).hc5$progress().get(node.holder());
        return state != null && state.isDone();
    }
}
