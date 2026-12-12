package ar.hardcorecreepers.core.client;

import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class StormBlinkRenderer {
    private StormBlinkRenderer() {}

    // Vanilla still draws the electrical armor layer on an invisible charged creeper.
    @SubscribeEvent
    public static void hideAura(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof Creeper c && c.isPowered() && c.isInvisible()
            && c.getTeam() != null && c.getTeam().getName().equals("hc4_tempestad")) {
            event.setCanceled(true);
        }
    }
}
