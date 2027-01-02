package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.WindVisuals;
import java.util.WeakHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The client reports button edges. Only a server-observed ground jump arms a second impulse. */
public final class Wind {
    public static final int WEATHER = 0, TWISTER = 1, GALE = 3, FOREST = 4, MIST = 5, TRAIL = 6;
    public static final int TWISTER_TICKS = 80;
    private static final ResourceKey<Enchantment> POWER = ResourceKey.create(Registries.ENCHANTMENT,
        ResourceLocation.parse("hc5core:vendaval"));
    private static final WeakHashMap<ServerPlayer, Jump> jumps = new WeakHashMap<>();

    private record Signal(int kind, int value, double x, double y, double z) implements CustomPacketPayload {
        static final Type<Signal> TYPE = new Type<>(ResourceLocation.parse("hc5core:wind"));
        @Override public Type<Signal> type() { return TYPE; }
    }

    private record Key(boolean pressed, float forward, float left) implements CustomPacketPayload {
        static final Type<Key> TYPE = new Type<>(ResourceLocation.parse("hc5core:gale_key"));
        @Override public Type<Key> type() { return TYPE; }
    }

    static void register(IEventBus mod, IEventBus game) {
        mod.addListener(Wind::network);
        Seismic.register(game);
        game.addListener(Wind::jump);
        game.addListener(Wind::land);
        game.addListener(Wind::tick);
        // A pearl can leave the player airborne, but the original jump and its fall allowance are over.
        game.addListener(EventPriority.LOWEST, (EntityTeleportEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) jumps.remove(p);
        });
        game.addListener(SoulThread::tick);
        game.addListener(EventPriority.LOWEST, SoulThread::teleport);
        game.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) jumps.remove(p);
        });
    }

    private static void network(RegisterPayloadHandlersEvent event) {
        var net = event.registrar("1");
        SoulThread.network(net);
        net.playToClient(Signal.TYPE, StreamCodec.composite(ByteBufCodecs.VAR_INT, Signal::kind,
            ByteBufCodecs.VAR_INT, Signal::value, ByteBufCodecs.DOUBLE, Signal::x, ByteBufCodecs.DOUBLE, Signal::y,
            ByteBufCodecs.DOUBLE, Signal::z, Signal::new), (s, ctx) -> WindVisuals.receive(s.kind, s.value, new Vec3(s.x, s.y, s.z)));
        net.playToServer(Key.TYPE, StreamCodec.composite(ByteBufCodecs.BOOL, Key::pressed,
            ByteBufCodecs.FLOAT, Key::forward, ByteBufCodecs.FLOAT, Key::left, Key::new), (k, ctx) -> {
                if (ctx.player() instanceof ServerPlayer player) input(player, k);
            });
    }

    public static void key(boolean pressed, float forward, float left) {
        PacketDistributor.sendToServer(new Key(pressed, forward, left));
    }

    static void weather(ServerPlayer p, int seconds) {
        PacketDistributor.sendToPlayer(p, new Signal(WEATHER, seconds, 0, 0, 0));
    }

    static void forest(ServerPlayer p, int seconds) {
        PacketDistributor.sendToPlayer(p, new Signal(FOREST, seconds, 0, 0, 0));
    }

    public static final int VISITORS = 7, VEIL = 8;
    public static final int DEPTHS = 9, BLACKOUT = 10, THREAD = 12;
    public static final int SUPERCELL = 13, ARC = 14, RESIDUAL = 15, SURGE = 16, STATIC_CHARGE = 17, HORIZON = 18,
        GRAVITY_WELL = 19, ORBIT = 20, REGIONAL_SCORE = 21, LIFT = 22, WELL_PATH = 23, WELL_BLINK = 24,
        COLLAPSE_ZONE = 25, COLLAPSE_FIELD = 26, COLLAPSE_SKY = 27, SEISMIC = 28, SHOCK = 29;
    // COLLAPSE_FIELD values: positive radius bits, zero to clear, -1 for a lightning patch.
    public static final int BOLT_PATCH = -1;

    // Reuse the weather IDs so adding another enum value cannot reorder the protocol.
    static void regionalScore(ServerPlayer p, WorldEvent event, int offset, long serial) {
        int track=switch(event) {
            case SAND -> WEATHER;
            case FOREST -> FOREST;
            case MIST -> MIST;
            case VISITORS -> VISITORS;
            case DEPTHS -> DEPTHS;
            default -> throw new IllegalArgumentException(event.id());
        };
        signal(p,REGIONAL_SCORE,track,new Vec3(offset,serial,0));
    }

    static void signal(ServerPlayer p, int kind, int value, Vec3 pos) {
        PacketDistributor.sendToPlayer(p, new Signal(kind, value, pos.x, pos.y, pos.z));
    }

    static void visitors(ServerPlayer p, int seconds) {
        PacketDistributor.sendToPlayer(p, new Signal(VISITORS, seconds, 0, 0, 0));
    }

    static void veil(ServerPlayer p, int level, float health) {
        PacketDistributor.sendToPlayer(p, new Signal(VEIL, level, health, 0, 0));
    }

    static void mist(ServerPlayer p, int seconds) {
        PacketDistributor.sendToPlayer(p, new Signal(MIST, seconds, 0, 0, 0));
    }

    static void trail(ServerPlayer p, int cooldown) {
        PacketDistributor.sendToPlayer(p, new Signal(TRAIL, cooldown, 0, 0, 0));
    }

    static void effect(ServerLevel level, Vec3 pos, int kind) {
        effect(level,pos,kind,0);
    }

    static void effect(ServerLevel level, Vec3 pos, int kind, int owner) {
        var puff = new Signal(kind, owner, pos.x, pos.y, pos.z);
        for (var p : level.players()) if (p.distanceToSqr(pos) < 80*80) PacketDistributor.sendToPlayer(p, puff);
    }

    public static int rank(Player p) {
        var boots = p.getItemBySlot(EquipmentSlot.FEET);
        if (boots.isEmpty() || !boots.isEnchanted()) return 0;
        var power = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(POWER);
        return Math.min(3, boots.getTagEnchantments().getLevel(power));
    }

    private static boolean eligible(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.isInWaterOrBubble() && !p.isInLava()
            && !p.isFallFlying() && !p.onClimbable() && !p.getAbilities().flying && !p.isSwimming();
    }

    private static final class Jump {
        final ItemStack boots;
        final ServerLevel level;
        final int rank, start;
        final double ground;
        double peak;
        boolean released, launched, grounded;
        Jump(ServerPlayer p, int rank) {
            boots = p.getItemBySlot(EquipmentSlot.FEET);
            level = p.serverLevel();
            start = p.tickCount;
            peak = ground = p.getY();
            this.rank = rank;
        }

        boolean valid(ServerPlayer p) {
            return eligible(p) && p.serverLevel() == level && p.getItemBySlot(EquipmentSlot.FEET) == boots
                && rank(p) == rank && p.tickCount - start <= (launched ? 200 : 40);
        }

        void launch(ServerPlayer p, Vec3 move) {
            launched = true;
            // One impulse, then ordinary drag and gravity. Neutral input never inherits look direction.
            Vec3 direction = move.lengthSqr() < .01 ? Vec3.ZERO
                : move.normalize().yRot(-p.getYRot() * (float)Math.PI / 180);
            double along = Math.max(0, p.getKnownMovement().dot(direction));
            // Preserve walking momentum. Only build up the long dash at running speed.
            double run = p.isSprinting() ? Math.clamp((along - .18) / .105, 0, 1) : 0;
            double speed = p.isShiftKeyDown() ? Math.min(.065, along)
                : Math.min(.22, along) * (1-run) + (.50 + .12 * (rank - 1)) * run;
            double up = rank == 1 ? .545 : rank == 2 ? .618 : .685;
            p.setDeltaMovement(direction.scale(speed).add(0, up, 0));
            p.connection.send(new ClientboundSetEntityMotionPacket(p));
        }
    }

    static boolean afterGale(ServerPlayer p) {
        var jump = jumps.get(p);
        return jump != null && jump.launched && !jump.grounded && !p.onGround() && jump.valid(p);
    }

    private static void jump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.onGround() || !eligible(p)) return;
        if (p.hasEffect(GForce.EFFECT)) return;
        if (p.serverLevel()==p.server.overworld() && WorldEvents.get(p.server).horizon.wells.escape(p)) return;
        int rank = rank(p);
        if (rank > 0) jumps.put(p, new Jump(p, rank));
    }

    private static void input(ServerPlayer p, Key key) {
        var jump = jumps.get(p);
        if (p.hasEffect(GForce.EFFECT) || jump == null || jump.launched || !jump.valid(p)) return;
        if (!key.pressed) {
            jump.released = true;
            return;
        }
        if (!jump.released || p.onGround() || !Float.isFinite(key.forward)
            || !Float.isFinite(key.left) || Math.abs(key.forward)>1 || Math.abs(key.left)>1) return;
        jump.launch(p, new Vec3(key.left,0,key.forward));
        effect(p.serverLevel(), p.position(), GALE, p.getId());
        p.level().playSound(null, p.blockPosition(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, .65f, 1.22f);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BREEZE_WHIRL, SoundSource.PLAYERS, .85f, 1.55f);
    }

    static float lift(ServerPlayer p) {
        var jump = jumps.get(p);
        if (jump == null || !jump.launched || !jump.valid(p)) return 0;
        return (float)Math.min(jump.peak - jump.ground, 3.2 + .5*(jump.rank-1));
    }

    private static void land(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        float lift = lift(p);
        jumps.remove(p);
        if (Seismic.land(p, event, lift)) event.setDistance(0);
        else if (lift > 0) event.setDistance(Math.max(0, event.getDistance() - lift));
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var jump = jumps.get(p);
        if (jump == null) return;
        // Collision can precede the final landing packet by several server ticks.
        // Keep the lift until LivingFallEvent consumes it or the fall is reset.
        if (!jump.valid(p) || (jump.grounded && p.fallDistance<=0)
            || (!jump.launched && p.onGround() && p.tickCount > jump.start)) {
            jumps.remove(p);
            return;
        }
        jump.grounded |= jump.launched && p.onGround();
        jump.peak = Math.max(jump.peak, p.getY());
    }
}
