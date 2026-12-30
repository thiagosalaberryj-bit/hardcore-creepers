package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.Flashbang;
import com.mojang.blaze3d.systems.RenderSystem;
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
    private static float playingVolume;

    private FlashbangClient() {}

    public static boolean blinded() {
        var p = Minecraft.getInstance().player;
        return p != null && p.isAlive() && !p.isSpectator() && p.hasEffect(Flashbang.FLASHED);
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        var player = Minecraft.getInstance().player;
        var flashed = player == null ? null : player.getEffect(Flashbang.FLASHED);
        if (flashed == null) return;

        float remaining = flashed.getDuration() - delta.getGameTimeDeltaPartialTick(false);
        boolean dark = BlastPreferences.darkFlash();
        int alpha = Math.round(255 * Mth.clamp(remaining / FADE_TICKS, 0, 1));
        graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(),
            (alpha << 24) | (dark ? 0x101218 : 0xFFFFFF));
        graphics.flush();
        // Composite the filtered vanilla edge buffer above the whiteout, without the world or HUD.
        if (blinded()) {
            Minecraft.getInstance().levelRenderer.doEntityOutline();
            RenderSystem.enableDepthTest();
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        boolean flashed = player != null && player.hasEffect(Flashbang.FLASHED);
        float volume = flashed ? .7F * BlastPreferences.ringingVolume() : 0;
        if (ringing != null && (volume != playingVolume || ringingPlayer != player)) {
            minecraft.getSoundManager().stop(ringing);
            ringing = null;
            ringingPlayer = null;
        }
        if (volume > 0 && ringing == null) {
            ringing = new SimpleSoundInstance(Flashbang.RINGING.value().getLocation(), SoundSource.PLAYERS,
                volume, 1.0F, RandomSource.create(), true, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
            playingVolume = volume;
            ringingPlayer = player;
            minecraft.getSoundManager().play(ringing);
        }
    }
}
