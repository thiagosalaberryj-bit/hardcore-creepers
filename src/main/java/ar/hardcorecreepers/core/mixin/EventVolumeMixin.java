package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.BlastPreferences;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SoundEngine.class)
abstract class EventVolumeMixin {
    // Scale the final gain, not the source's audible radius. Include updates to active loops.
    @ModifyExpressionValue(method = {"play", "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundEngine;calculateVolume(FLnet/minecraft/sounds/SoundSource;)F"))
    private float hc5$eventGain(float gain, SoundInstance sound) {
        var id = sound.getLocation();
        return id.getNamespace().equals("hc5core") ? gain * BlastPreferences.EVENTS.soundGain(id.getPath()) : gain;
    }
}
