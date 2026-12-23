package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.GasMist;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.joml.Vector3f;

/** The datapack identifies the gas. Its smoke and debuffs share one expanding front. */
public record CorruptorGas(int entity, int age, int duration, int open, int tunnel) implements CustomPacketPayload {
    private static final WeakHashMap<AreaEffectCloud, CloudSpread> fields = new WeakHashMap<>();
    private static final String LEAK = "hc5core_leak";
    private static final WeakHashMap<ServerPlayer, Integer> gasWither = new WeakHashMap<>();
    private static final WeakHashMap<ServerPlayer, Integer> contaminated = new WeakHashMap<>();
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "hc5core");
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "hc5core");
    public static final Holder<SoundEvent> HISS = SOUNDS.register("corruptor.hiss", SoundEvent::createVariableRangeEvent);
    public static final Holder<MobEffect> SCENT = EFFECTS.register("scent",
        () -> new MobEffect(MobEffectCategory.HARMFUL, 0x822ea5) {
            @Override public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance instance) {
                // Milk still works on ordinary cloud debuffs. Water washes away the scent.
            }
        });

    static void registerContent(IEventBus bus) {
        EFFECTS.register(bus);
        SOUNDS.register(bus);
    }

    private static final Type<CorruptorGas> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("hc5core", "gas"));
    private static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(.8f, .24f, 1), .88f);
    public static final int PERIOD = 5;
    private static final int SPREAD_TICKS = 14;

    public static float spread(float age) {
        float left = 1 - Math.clamp(age / SPREAD_TICKS, 0f, 1f);
        return 1 - left * left;
    }

    @Override public Type<CorruptorGas> type() { return TYPE; }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CorruptorGas::entity, ByteBufCodecs.VAR_INT, CorruptorGas::age,
            ByteBufCodecs.VAR_INT, CorruptorGas::duration, ByteBufCodecs.VAR_INT, CorruptorGas::open,
            ByteBufCodecs.VAR_INT, CorruptorGas::tunnel, CorruptorGas::new),
            (msg, ctx) -> {
                if (ctx.player().level().getEntity(msg.entity) instanceof AreaEffectCloud cloud)
                    GasMist.pulse(cloud, msg.age, msg.duration, new CloudSpread.Range(msg.open, msg.tunnel));
            });
    }

    static boolean contains(AreaEffectCloud cloud, ServerPlayer player) {
        if (cloud.level() != player.level() || !cloud.isAlive() || !cloud.getTags().contains("hc4_cloud")) return false;
        int age = cloud.tickCount - cloud.getWaitTime();
        CloudSpread field = fields.get(cloud);
        return field != null && age >= 0 && age < cloud.getDuration()
            && field.depth(player.position(), spread(age)) > 0;
    }

    static boolean contains(ServerPlayer player) {
        // A bend can put the player well beyond the cloud entity's own bounding box.
        for (var cloud : fields.keySet()) if (contains(cloud, player)) return true;
        return false;
    }

    static void tick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (player.isInWater()) {
                if (player.hasEffect(SCENT)) player.removeEffect(SCENT);
                contaminated.remove(player);
                gasWither.remove(player);
            } else if (!player.hasEffect(MobEffects.WITHER)) gasWither.remove(player);
        }
        if (!(event.getEntity() instanceof AreaEffectCloud cloud) || !(cloud.level() instanceof ServerLevel level)
            || !cloud.isAlive() || !cloud.getTags().contains("hc4_cloud")) return;
        int age = cloud.tickCount - cloud.getWaitTime();
        if (age < 0 || age >= cloud.getDuration()) return;
        boolean spreading = age <= SPREAD_TICKS;
        if (!spreading && age % PERIOD != 0) return;
        var config = level.getServer().getCommandStorage().get(VariantProfiles.STORAGE)
            .getCompound("abilities").getCompound("corruptor");
        boolean leak = cloud.getTags().contains(LEAK);
        var field = fields.computeIfAbsent(cloud, c -> new CloudSpread(level, c.blockPosition(),
            leak ? new CloudSpread.Range(2,2) : new CloudSpread.Range(config.getInt("range"), config.getInt("tunnelRange"))));
        if (age == 1 || age % PERIOD == 0)
            PacketDistributor.sendToPlayersTrackingEntity(cloud, new CorruptorGas(cloud.getId(), age,
                cloud.getDuration(), field.range().open(), field.range().tunnel()));
        float front = spread(age);
        boolean pulse = spreading || age % 20 == 0;
        for (var p : level.players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator() || field.depth(p.position(), front) <= 0) continue;
            var scent = p.getEffect(SCENT);
            if (!p.isInWater() && (scent==null || !leak && !scent.isInfiniteDuration()))
                p.addEffect(new MobEffectInstance(SCENT, leak ? 160 : MobEffectInstance.INFINITE_DURATION, 0, false, false, true), cloud);
            if (pulse && p.gameMode.getGameModeForPlayer() == GameType.SURVIVAL)
                affect(p, cloud, config, spreading);
        }
        if (!pulse) return;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, field.bounds(),
            m -> m.isAlive() && !(m instanceof Enemy) && m.getType().getCategory().isFriendly()
                && m.getTarget() == null && field.depth(m.position(), front) > 0)) {
            affect(mob, cloud, config, spreading);
        }
    }

    private static void affect(LivingEntity target, AreaEffectCloud cloud, CompoundTag config, boolean spreading) {
        if (cloud.getTags().contains(LEAK)) {
            if (config.getBoolean("wither") && !target.hasEffect(MobEffects.WITHER))
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 45, 0, false, false), cloud);
            return;
        }
        apply(target, cloud, config, spreading, "weakness", MobEffects.WEAKNESS);
        apply(target, cloud, config, spreading, "hunger", MobEffects.HUNGER);
        apply(target, cloud, config, spreading, "nausea", MobEffects.CONFUSION);
        apply(target, cloud, config, spreading, "wither", MobEffects.WITHER);
    }

    private static void apply(LivingEntity target, AreaEffectCloud cloud, CompoundTag config, boolean spreading,
                              String key, Holder<MobEffect> effect) {
        if (!config.getBoolean(key)) return;
        int ticks = config.getInt(key + "Seconds") * 20, amplifier = config.getInt(key + "Amplifier");
        // Catch new arrivals every tick without resetting the wither timer every tick.
        var current = target.getEffect(effect);
        if (spreading && current != null && current.getAmplifier() >= amplifier
            && current.getDuration() >= ticks - SPREAD_TICKS) return;
        target.addEffect(new MobEffectInstance(effect, ticks, amplifier, false, false), cloud);
    }

    static void effect(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !e.getEffectInstance().is(MobEffects.WITHER)) return;
        if (e.getEffectSource() instanceof AreaEffectCloud cloud && cloud.getTags().contains("hc4_cloud")
            && WorldEvents.localAt(p.serverLevel(),p.blockPosition())==WorldEvent.MIST)
            gasWither.put(p,p.tickCount+e.getEffectInstance().getDuration());
        else gasWither.remove(p);
    }

    static void damaged(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getNewDamage()>0
            && e.getSource().is(net.minecraft.world.damagesource.DamageTypes.WITHER)
            && !p.isInWater() && gasWither.getOrDefault(p,-1)>=p.tickCount
            && WorldEvents.localAt(p.serverLevel(),p.blockPosition())==WorldEvent.MIST) {
            if (!contaminated.containsKey(p) || contaminated.get(p)<p.tickCount)
                p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("hc5core.events.scentTip"));
            contaminated.put(p,p.tickCount+120);
        }
    }

    static boolean prey(Mob hunter, net.minecraft.world.entity.player.Player player) {
        return player instanceof ServerPlayer p && contaminated.getOrDefault(p,-1)>=p.tickCount
            && !p.isInWater() && hunter.getTags().contains("hc4_cazador") && hunter.level()==p.level()
            && WorldEvents.localAt(p.serverLevel(),p.blockPosition())==WorldEvent.MIST
            && WorldEvents.localAt(p.serverLevel(),hunter.blockPosition())==WorldEvent.MIST;
    }

    public static void fuse(ServerLevel level, Creeper c, int swell) {
        if (swell>0 && swell%20==1 && WorldEvents.localAt(level,c.blockPosition())==WorldEvent.MIST
            && c.getPersistentData().getLong("hc5core:leakUntil")<=level.getGameTime()) {
            var cloud=new AreaEffectCloud(level,c.getX(),c.getY(),c.getZ());
            cloud.addTag("hc4_cloud");
            cloud.addTag(LEAK);
            cloud.setWaitTime(0);
            cloud.setRadius(2);
            cloud.setDuration(36);
            if (level.addFreshEntity(cloud)) c.getPersistentData().putLong("hc5core:leakUntil",level.getGameTime()+18);
        }
        if (swell % 12 == 0) c.playSound(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, .55f, .55f);
        if (swell % 3 != 0) return;
        double angle = swell * 1.4;
        for (int i = 0; i < 4; i++) {
            double a = angle + (i % 2 == 0 ? .15 : -.15);
            level.sendParticles(VIOLET, c.getX() + Math.cos(a) * .33, c.getY() + .56 + i * .14,
                c.getZ() + Math.sin(a) * .33, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.BUBBLE_POP, c.getX(), c.getEyeY(), c.getZ(), 2, .25, .16, .25, .04);
    }
}
