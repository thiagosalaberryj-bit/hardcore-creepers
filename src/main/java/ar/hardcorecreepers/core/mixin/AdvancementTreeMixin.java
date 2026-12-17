package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Core;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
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
        return !(listener instanceof ClientAdvancements.Listener && listener instanceof Screen)
            || Core.visibleAdvancement(node.holder().id());
    }
}
