package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.ProfileScreen;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Selections return via the permission-checked server command. */
record ProfileMenu(String selected) implements CustomPacketPayload {
    private static final Type<ProfileMenu> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("hc5core", "profile"));

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE,
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ProfileMenu::selected, ProfileMenu::new),
            (message, context) -> ProfileScreen.request(message.selected()));
    }

    static void open(ServerPlayer player, Balance balance) {
        PacketDistributor.sendToPlayer(player, new ProfileMenu(balance.id()));
    }

    @Override
    public Type<ProfileMenu> type() { return TYPE; }
}
