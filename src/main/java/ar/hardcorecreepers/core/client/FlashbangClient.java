package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Flashbang;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class FlashbangClient {
    private static final int FADE_TICKS = 20;
    private static LocalPlayer ringingPlayer;
    private static SoundInstance ringing;

    private FlashbangClient() {}

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        var player = Minecraft.getInstance().player;
        var flashed = player == null ? null : player.getEffect(Flashbang.FLASHED);
        if (flashed == null) return;

        float remaining = flashed.getDuration() - delta.getGameTimeDeltaPartialTick(false);
        int alpha = Math.round(255 * Mth.clamp(remaining / FADE_TICKS, 0, 1));
        graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(),
            (alpha << 24) | 0xFFFFFF);
        graphics.flush();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        boolean flashed = player != null && player.hasEffect(Flashbang.FLASHED);
        if (ringing != null && (!flashed || ringingPlayer != player)) {
            minecraft.getSoundManager().stop(ringing);
            ringing = null;
            ringingPlayer = null;
        }
        if (flashed && ringing == null) {
            ringing = new SimpleSoundInstance(Flashbang.RINGING.value().getLocation(), SoundSource.PLAYERS,
                0.7F, 1.0F, RandomSource.create(), true, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
            ringingPlayer = player;
            minecraft.getSoundManager().play(ringing);
        }
    }
}
