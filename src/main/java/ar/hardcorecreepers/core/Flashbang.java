package ar.hardcorecreepers.core;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Flashbang {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "hc5core");
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "hc5core");
    public static final Holder<MobEffect> FLASHED = EFFECTS.register("flashed",
        () -> new MobEffect(MobEffectCategory.HARMFUL, 0xFFFFFF) {});
    public static final Holder<SoundEvent> WARNING = SOUNDS.register("flashbang.warning", SoundEvent::createVariableRangeEvent);
    public static final Holder<SoundEvent> RINGING = SOUNDS.register("flashbang.ringing", SoundEvent::createVariableRangeEvent);
    public static final Holder<SoundEvent> EXPLOSION = SOUNDS.register("flashbang.explosion", SoundEvent::createVariableRangeEvent);

    private Flashbang() {}

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
        SOUNDS.register(modBus);
    }

    static void detonate(Level level, Explosion explosion, CombatSettings settings, Balance balance) {
        if (!(level instanceof ServerLevel server) || !settings.flashEnabled()) return;
        var affected = server.getPlayers(player -> player.isAlive() && !player.isSpectator() && !player.isCreative()
            && player.distanceToSqr(explosion.center()) <= settings.range() * settings.range()
            && Explosion.getSeenPercent(explosion.center(), player) > 0);
        var viewers = Depths.burst(server, explosion.center(), affected);
        for (var player : affected) {
            boolean blackout = viewers.contains(player);
            if (blackout && player.hasEffect(FLASHED)) continue;
            if (player.addEffect(new MobEffectInstance(FLASHED, balance.time(settings.duration()), 0, false, false, false))
                && explosion.getDirectSourceEntity() instanceof Creeper source)
                SurvivalChallenges.flashed(player, source, blackout);
        }
    }
}
