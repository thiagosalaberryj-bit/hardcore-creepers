package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.HunterAlertClient;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Sent only to the player the hunter actually spotted. */
record HunterAlert(int entityId) implements CustomPacketPayload {
    private static final Type<HunterAlert> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("hc5core", "hunter_alert"));

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE,
            StreamCodec.composite(ByteBufCodecs.VAR_INT, HunterAlert::entityId, HunterAlert::new),
            (message, context) -> HunterAlertClient.show(message.entityId()));
    }

    static void send(ServerPlayer player, int entityId) {
        PacketDistributor.sendToPlayer(player, new HunterAlert(entityId));
    }

    @Override
    public Type<HunterAlert> type() {
        return TYPE;
    }
}
