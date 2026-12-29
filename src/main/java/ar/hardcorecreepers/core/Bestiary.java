package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import ar.hardcorecreepers.core.client.BestiaryScreen;
import ar.hardcorecreepers.core.client.BestiaryToast;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Bestiary extends Item {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("hc5core");
    public static final DeferredItem<Bestiary> BOOK =
        ITEMS.registerItem("bestiary", Bestiary::new, new Properties().stacksTo(1));
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "hc5core");
    static final java.util.function.Supplier<CreativeModeTab> TAB = TABS.register("bestiary", () ->
        CreativeModeTab.builder().title(Component.translatable("itemGroup.hc5core"))
            .icon(BOOK::toStack)
            .displayItems((parameters, output) -> {
                output.accept(BOOK.get());
                output.accept(Collectibles.DISC.get());
                output.accept(Collectibles.THUNDER_DISC.get());
                output.accept(Collectibles.painting());
                output.accept(Diploma.ITEM.get());
                output.accept(Diploma.CERTIFICATE.get());
                Trophies.display(output);
            }).build());
    private static final String JOURNAL = "hc5core:bestiary";
    private static final String CLOUD = "hc5core:corruptor_wither";
    private static final WeakHashMap<ServerPlayer, Integer> lastSent = new WeakHashMap<>();
    private static VariantProfiles profiles;

    private Bestiary(Properties properties) { super(properties); }

    static void register(IEventBus modBus, VariantProfiles settings) {
        profiles = settings;
        ITEMS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(Bestiary::creative);
        modBus.addListener(Bestiary::network);
        var bus = NeoForge.EVENT_BUS;
        BestiaryGoals.register(bus, settings);
        bus.addListener(EventBook::anvil);
        bus.addListener(Bestiary::watch);
        bus.addListener(EventPriority.LOWEST, Bestiary::death);
        bus.addListener(Bestiary::effect);
    }

    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(BOOK.get());
    }

    private record Pages(CompoundTag data) implements CustomPacketPayload {
        static final Type<Pages> TYPE = new Type<>(ResourceLocation.parse("hc5core:bestiary"));
        @Override public Type<Pages> type() { return TYPE; }
    }

    private record Notice(String kind, String id) implements CustomPacketPayload {
        static final Type<Notice> TYPE = new Type<>(ResourceLocation.parse("hc5core:book_notice"));
        @Override public Type<Notice> type() { return TYPE; }
    }

    static void notice(ServerPlayer player, String kind, String id) {
        PacketDistributor.sendToPlayer(player, new Notice(kind, id));
    }

    private record Refresh() implements CustomPacketPayload {
        static final Type<Refresh> TYPE = new Type<>(ResourceLocation.parse("hc5core:refresh_book"));
        @Override public Type<Refresh> type() { return TYPE; }
    }

    private record SealViewed() implements CustomPacketPayload {
        static final Type<SealViewed> TYPE = new Type<>(ResourceLocation.parse("hc5core:seal_viewed"));
        @Override public Type<SealViewed> type() { return TYPE; }
    }

    public static void sealViewed() { PacketDistributor.sendToServer(new SealViewed()); }

    // Negative goal ids request just the collectible, never the original payout.
    private record Claim(int id) implements CustomPacketPayload {
        static final Type<Claim> TYPE = new Type<>(ResourceLocation.parse("hc5core:claim_goal"));
        @Override public Type<Claim> type() { return TYPE; }
    }

    private record EventAction(int event, int slot, int revision, int rank) implements CustomPacketPayload {
        static final Type<EventAction> TYPE = new Type<>(ResourceLocation.parse("hc5core:event_action"));
        @Override public Type<EventAction> type() { return TYPE; }
    }

    public static void eventAction(WorldEvent event, int slot, int revision, int rank) {
        PacketDistributor.sendToServer(new EventAction(event.packetId(), slot, revision, rank));
    }

    private static void network(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("4");
        registrar.playToServer(EventAction.TYPE, StreamCodec.composite(
            ByteBufCodecs.VAR_INT, EventAction::event, ByteBufCodecs.VAR_INT, EventAction::slot,
            ByteBufCodecs.VAR_INT, EventAction::revision, ByteBufCodecs.VAR_INT, EventAction::rank, EventAction::new),
            (request, ctx) -> {
                if (!(ctx.player() instanceof ServerPlayer player) || !player.isHolding(BOOK.get())) return;
                int tick = player.server.getTickCount();
                if (tick - lastClaim.getOrDefault(player, -10) < 3) return;
                lastClaim.put(player, tick);
                boolean ok = EventBook.submit(player, profiles, request.event(), request.slot(), request.revision(), request.rank());
                var data = snapshot(player);
                data.putBoolean("eventFailed", !ok);
                PacketDistributor.sendToPlayer(player, new Pages(data));
            });
        registrar.playToServer(Claim.TYPE, ByteBufCodecs.VAR_INT.map(Claim::new, Claim::id), (request, ctx) -> {
            if (!(ctx.player() instanceof ServerPlayer player) || !player.isHolding(BOOK.get())
                || request.id() == 0 || request.id() < -GoalSettings.COUNT && request.id() != -57
                || request.id() > GoalSettings.COUNT && EventGoal.find(request.id()) == null) return;
            int tick = player.server.getTickCount();
            if (tick - lastClaim.getOrDefault(player, -10) < 3) return;
            lastClaim.put(player, tick);
            boolean paid = request.id() < 0 ? BestiaryGoals.replace(player, -request.id())
                : BestiaryGoals.claim(player, request.id(), false);
            var data = snapshot(player);
            if (!paid) data.putInt("failed", request.id());
            PacketDistributor.sendToPlayer(player, new Pages(data));
        });
        registrar.playToClient(Notice.TYPE, StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Notice::kind, ByteBufCodecs.STRING_UTF8, Notice::id, Notice::new),
            (message, ctx) -> BestiaryToast.show(message.kind(), message.id()));
        registrar.playToClient(Pages.TYPE, ByteBufCodecs.COMPOUND_TAG.map(Pages::new, Pages::data),
            (packet, ctx) -> BestiaryScreen.receive(packet.data()));
        registrar.playToServer(Refresh.TYPE, StreamCodec.unit(new Refresh()), (packet, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player && player.isHolding(BOOK.get())) send(player, false);
        });
        registrar.playToServer(SealViewed.TYPE, StreamCodec.unit(new SealViewed()), (packet, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) Chronicler.viewed(player);
        });
    }

    public static void refresh() { PacketDistributor.sendToServer(new Refresh()); }
    private static final WeakHashMap<ServerPlayer, Integer> lastClaim = new WeakHashMap<>();
    public static void claim(int id) { PacketDistributor.sendToServer(new Claim(id)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer reader) {
            SecretGoals.open(reader);
            send(reader, true);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    private static void send(ServerPlayer player, boolean open) {
        int tick = player.server.getTickCount();
        if (tick - lastSent.getOrDefault(player, -20) < (open ? 3 : 20)) return;
        lastSent.put(player, tick);
        var data = snapshot(player);
        data.putBoolean("open", open);
        PacketDistributor.sendToPlayer(player, new Pages(data));
    }

    static CompoundTag snapshot(ServerPlayer player) {
        var data = BestiaryPages.create(player, profiles, journal(player));
        data.put("goals", BestiaryGoals.snapshot(player));
        data.put("events", EventBook.snapshot(player, profiles, Core.read(player.server.getScoreboard(), "#calendar_day", 1)));
        return data;
    }

    private static CompoundTag child(CompoundTag parent, String key) {
        if (!parent.contains(key, CompoundTag.TAG_COMPOUND)) parent.put(key, new CompoundTag());
        return parent.getCompound(key);
    }

    // NeoForge copies PlayerPersisted on respawn. No player data lives on the book.
    static CompoundTag journal(ServerPlayer player) {
        return child(child(player.getPersistentData(), Player.PERSISTED_NBT_TAG), JOURNAL);
    }

    private static boolean managed(Creeper mob) {
        var tags = mob.getTags();
        return tags.contains("hc5_ready") && tags.contains("hc4_managed") && !tags.contains("hc4_blast");
    }

    private static void watch(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()
            || (player.tickCount + player.getId()) % 10 != 0) return;
        var eye = player.getEyePosition();
        var look = player.getLookAngle();
        for (var mob : player.serverLevel().getEntitiesOfClass(Creeper.class, player.getBoundingBox().inflate(32))) {
            if (!managed(mob) || !mob.isAlive() || mob.isInvisibleTo(player) || player.distanceToSqr(mob) > 1024) continue;
            var direction = mob.getBoundingBox().getCenter().subtract(eye).normalize();
            if (look.dot(direction) >= 0.7 && player.hasLineOfSight(mob)) {
                record(player, Variant.of(mob.getTags()), mob, false, false);
            }
        }
    }

    // Distinguish Tempestad from natural lightning without making it a melee hit.
    private static final class StormHit extends EventImpact {
        StormHit(Creeper storm,float minimum) { super(storm.damageSources().lightningBolt(),minimum); }
    }

    public static void stormHit(ServerPlayer victim, Creeper storm, boolean newCharge) {
        // A bolt must neither erase the blast's damage nor be absorbed by its hurt cooldown.
        int cooldown = victim.invulnerableTime;
        try {
            victim.invulnerableTime = 0;
            // Reserve the stronger hit for a real pursuit charge, never the repeated fuse pulses.
            boolean hit;
            if (EternalStorm.active(storm)) {
                var state=WorldEvents.get(victim.server);
                var bolt=new StormHit(storm,StormRules.strikeFloor(state.natural.stormPhase()));
                hit=state.storm.strike(victim,bolt,newCharge ? 10f : 6.9f);
            } else {
                hit=victim.hurt(new StormHit(storm,0),GlobalCombat.collapse(storm) ? GlobalCombat.creeperDamage(6f) : 6f);
            }
            if (hit && newCharge) SurvivalChallenges.struck(victim, storm);
        } finally {
            victim.invulnerableTime = cooldown;
        }
    }

    private static void effect(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getEffectInstance().is(MobEffects.WITHER)) return;
        var old = event.getOldEffectInstance();
        var next = event.getEffectInstance();
        if (old != null && (old.getAmplifier() > next.getAmplifier()
            || old.getAmplifier() == next.getAmplifier() && old.getDuration() >= next.getDuration())) return;
        if (event.getEffectSource() instanceof AreaEffectCloud cloud && cloud.getTags().contains("hc4_cloud")) {
            player.getPersistentData().putInt(CLOUD, next.getAmplifier());
        } else player.getPersistentData().remove(CLOUD);
    }

    static boolean creeperDamage(ServerPlayer player, DamageSource source) {
        return source.getEntity() instanceof Creeper || source instanceof StormHit || corruptorDamage(player, source);
    }

    private static boolean corruptorDamage(ServerPlayer victim, DamageSource source) {
        var effect = victim.getEffect(MobEffects.WITHER);
        return source.is(DamageTypes.WITHER) && victim.getPersistentData().contains(CLOUD)
            && effect != null && effect.getAmplifier() == victim.getPersistentData().getInt(CLOUD);
    }

    private static void death(LivingDeathEvent event) {
        var source = event.getSource();
        if (event.getEntity() instanceof Creeper mob && managed(mob) && source.getEntity() instanceof ServerPlayer player) {
            BestiaryGoals.kill(player, mob, source);
            record(player, Variant.of(mob.getTags()), mob, true, false);
        } else if (event.getEntity() instanceof ServerPlayer victim) {
            if (source.getEntity() instanceof Creeper mob && managed(mob)) {
                record(victim, Variant.of(mob.getTags()), mob, false, true);
            } else if (source instanceof StormHit) {
                record(victim, Variant.TEMPESTAD, null, false, true);
            } else if (corruptorDamage(victim, source)) {
                record(victim, Variant.CORRUPTOR, null, false, true);
            }
        }
    }

    static int stage(CompoundTag entry) {
        int kills = entry.getInt("kills");
        return kills >= profiles.studyKills.get() ? 3 : kills > 0 ? 2 : entry.contains("first") ? 1 : 0;
    }

    private static void record(ServerPlayer player, Variant variant, Creeper mob, boolean kill, boolean death) {
        if (!profiles.enabled(variant.getSerializedName())) return;
        BestiaryGoals.encounter(player, variant, mob, kill, death);
        String id = variant.getSerializedName();
        var entry = child(journal(player), id);
        int before = stage(entry);
        long now = player.server.overworld().getGameTime();
        if (before == 0) entry.putLong("first", now);
        // A continuous sighting is one encounter, including its kill or death event.
        if (!entry.contains("encounters") || now - entry.getLong("last") >= 600) {
            entry.putLong("encounters", entry.getLong("encounters") + 1);
        }
        entry.putLong("last", now);
        if (kill) {
            entry.putInt("kills", entry.getInt("kills") + 1);
            Trophies.Scores.get(player.server).update(player, variant, false);
        }
        if (death) entry.putInt("deaths", entry.getInt("deaths") + 1);
        int after = stage(entry);
        if (after == before || !profiles.notifications.get()) return;
        notice(player, "stage." + after, id);
        if (after == 3) {
            for (Variant other : Variant.values()) {
                if (profiles.enabled(other.getSerializedName()) && stage(journal(player).getCompound(other.getSerializedName())) != 3) return;
            }
            notice(player, "complete", "");
        }
    }
}
