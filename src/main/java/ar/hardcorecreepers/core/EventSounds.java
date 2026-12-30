package ar.hardcorecreepers.core;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/** Dedicated ids let clients mix event cues without affecting vanilla doors, mobs or blocks. */
final class EventSounds {
    private EventSounds() {}

    static final SoundEvent BREEZE_WHIRL = cue("sand.wind");
    static final SoundEvent AZALEA_LEAVES_BREAK = cue("forest.leaves");
    static final SoundEvent FOX_AGGRO = cue("forest.attack");
    static final SoundEvent GLASS_HIT = cue("visitors.glass");
    static final SoundEvent WOODEN_DOOR_CLOSE = cue("visitors.door");
    static final SoundEvent SOUL_ESCAPE = cue("visitors.cross");

    private static SoundEvent cue(String name) {
        return SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:event." + name));
    }
}
