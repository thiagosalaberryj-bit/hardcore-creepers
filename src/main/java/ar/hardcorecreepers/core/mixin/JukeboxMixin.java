package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Collectibles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JukeboxBlockEntity.class)
abstract class JukeboxMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private static void hc5$ending(Level level, BlockPos pos, BlockState state, JukeboxBlockEntity box, CallbackInfo ci) {
        if (!(level instanceof ServerLevel server)) return;
        var player = box.getSongPlayer();
        var song = player.getSong();
        if (song == null || player.getTicksSinceSongStarted() != song.lengthInTicks() - 40L) return;
        if (song != level.registryAccess().registryOrThrow(Registries.JUKEBOX_SONG).get(Collectibles.SONG)) return;
        // Use the listener's creeper sound and the vanilla fuse pitch, mixed with the record.
        server.playSound(null, pos, SoundEvents.CREEPER_PRIMED, SoundSource.RECORDS, 1.0F, .5F);
    }
}
