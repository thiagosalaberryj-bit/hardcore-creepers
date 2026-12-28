package ar.hardcorecreepers.core;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A short lease lets overlapping fields share the effect without clearing each other. */
public final class GForce {
    private GForce() {}
    static final DeferredRegister<MobEffect> EFFECTS=DeferredRegister.create(Registries.MOB_EFFECT,"hc5core");
    public static final Holder<MobEffect> EFFECT=EFFECTS.register("g_force",
        () -> new MobEffect(MobEffectCategory.HARMFUL,0xA776F4) {});

    static void apply(LivingEntity e) {
        var current=e.getEffect(EFFECT);
        if (current==null || current.getDuration()<=3)
            e.addEffect(new MobEffectInstance(EFFECT,8,0,false,false,true));
    }

    // A shorter lease expires on entry to a well's core without removing a
    // simultaneous Singularity fuse's stronger restriction.
    static void rim(LivingEntity e) {
        var current=e.getEffect(EFFECT);
        if (current==null || current.getDuration()<=1)
            e.addEffect(new MobEffectInstance(EFFECT,3,0,false,false,true));
    }
}
