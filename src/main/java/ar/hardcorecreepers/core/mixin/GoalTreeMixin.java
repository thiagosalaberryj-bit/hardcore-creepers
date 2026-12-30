package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.GoalTree;
import java.util.Collection;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PlayerAdvancements.class)
abstract class GoalTreeMixin {
    @Shadow private ServerPlayer player;
    @Shadow @Final private Set<AdvancementHolder> visible;

    @ModifyArg(method="flushDirty", index=1, at=@At(value="INVOKE",
        target="Lnet/minecraft/network/protocol/game/ClientboundUpdateAdvancementsPacket;<init>(ZLjava/util/Collection;Ljava/util/Set;Ljava/util/Map;)V"))
    private Collection<AdvancementHolder> hc5$layout(Collection<AdvancementHolder> added) {
        return GoalTree.display(player, visible, added);
    }
}
