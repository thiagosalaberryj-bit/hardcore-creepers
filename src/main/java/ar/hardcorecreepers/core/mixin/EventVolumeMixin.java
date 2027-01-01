package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.client.EventMusic;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.Map;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
abstract class EventVolumeMixin {
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Inject(method = "play", at = @At("RETURN"))
    private void hc5$bindMusic(SoundInstance sound, CallbackInfo ci) {
        if (sound instanceof EventMusic music) music.bind(instanceToChannel.get(sound));
    }

    // Scale the final gain, not the source's audible radius. Include updates to active loops.
    @ModifyExpressionValue(method = {"play", "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundEngine;calculateVolume(FLnet/minecraft/sounds/SoundSource;)F"))
    private float hc5$eventGain(float gain, SoundInstance sound) {
        var id = sound.getLocation();
        // AmbientSounds can use MASTER instead of AMBIENT. Never lower the entire category.
        if (id.getNamespace().equals("ambientsounds") && sound instanceof TickableSoundInstance)
            return gain * EventMusic.biomeAmbienceGain();
        if (!id.getNamespace().equals("hc5core")) return gain;
        float volume = gain * BlastPreferences.EVENTS.soundGain(id.getPath());
        return switch (id.getPath()) {
            case "storm.distant", "storm.roll" -> volume * EventMusic.stormEffects(false);
            case "storm.tempest", "storm.ground", "storm.static", "storm.tension", "storm.strike" ->
                volume * EventMusic.stormEffects(true);
            default -> volume;
        };
    }
}
