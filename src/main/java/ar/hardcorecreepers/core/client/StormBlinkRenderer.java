package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.StormFuseSync;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class StormBlinkRenderer {
    private StormBlinkRenderer() {}

    @SubscribeEvent
    public static void fuseWarning(RenderNameTagEvent event) {
        if (!(event.getEntity() instanceof StormFuseSync.View view)) return;
        int left = view.hc5$remaining();
        if (left == 0 || (left > 10 && !view.hc5$testFuse())) return;
        var label = event.getContent().copy();
        if (view.hc5$testFuse()) {
            int tenths = Math.ceilDiv(left, 2);
            label.append(Component.translatable("hc5core.ai.fuse", tenths / 10, tenths % 10)
                .withStyle(left <= 10 ? ChatFormatting.RED : ChatFormatting.AQUA));
        }
        if (left <= 10) {
            label.append(Component.literal("  !!!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        }
        event.setContent(label);
    }

    // Vanilla still draws the electrical armor layer on an invisible charged creeper.
    @SubscribeEvent
    public static void hideAura(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof Creeper c && c.isPowered() && c.isInvisible()
            && c.getTeam() != null && c.getTeam().getName().equals("hc4_tempestad")) {
            event.setCanceled(true);
        }
    }
}
