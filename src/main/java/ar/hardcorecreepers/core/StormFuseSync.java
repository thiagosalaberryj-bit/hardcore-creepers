package ar.hardcorecreepers.core;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Vanilla syncs the direction, but not the server's fuse length or current progress. */
public record StormFuseSync(int entityId, int limit, int progress, boolean lab) implements CustomPacketPayload {
    private static final Type<StormFuseSync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("hc5core", "storm_fuse"));

    public interface View {
        void hc5$syncFuse(int length, int progress, boolean lab);
        int hc5$remaining();
        boolean hc5$testFuse();
        StormFuseSync hc5$currentFuse();
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StormFuseSync::entityId,
            ByteBufCodecs.VAR_INT, StormFuseSync::limit,
            ByteBufCodecs.VAR_INT, StormFuseSync::progress,
            ByteBufCodecs.BOOL, StormFuseSync::lab, StormFuseSync::new),
            (msg, ctx) -> {
                if (ctx.player().level().getEntity(msg.entityId) instanceof View view) {
                    view.hc5$syncFuse(msg.limit, msg.progress, msg.lab);
                }
            });
    }

    public static void start(Creeper c, StormFuseSync state) {
        PacketDistributor.sendToPlayersTrackingEntity(c, state);
    }

    static void tracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof View view) {
            var state = view.hc5$currentFuse();
            if (state != null) PacketDistributor.sendToPlayer(player, state);
        }
    }

    @Override
    public Type<StormFuseSync> type() { return TYPE; }
}
