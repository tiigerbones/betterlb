package com.enchantedwisp.betterlb.network;

import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.platform.BetterLocatorBarPlatform;
import net.minecraft.server.level.ServerPlayer;
//? if fabric && >=1.20.5 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} else if fabric {
/*import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.TickTask;
*///?} else if forge {
/*import net.minecraft.network.Connection;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
*///?} else if neoforge {
/*import net.neoforged.neoforge.network.registration.PayloadRegistrar;
*///?}

public final class BetterLocatorBarNetworking {
    private BetterLocatorBarNetworking() {}

    //? if fabric && >=1.20.5 {
    public static void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(ServerConfigPayload.TYPE, ServerConfigPayload.CODEC);
    }
    //?} else if fabric {
    /*public static void registerPayloads() {
        ServerTickEvents.END_SERVER_TICK.register(ServerPlayerTracking::tick);
        S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) -> {
            if (!channels.contains(ServerConfigPayload.TYPE.getId())) return;
            // Fabric can announce pending channels inside the addon's constructor.
            // Always queue the canSend check. server.execute can run inline during login.
            server.tell(new TickTask(server.getTickCount(), () -> {
                var player = handler.player;
                if (handler.isAcceptingMessages() && server.getPlayerList().getPlayer(player.getUUID()) == player) {
                    sendServerConfig(player);
                }
            }));
        });
    }

    static boolean canSendMarkers(ServerPlayer viewer) {
        return ServerPlayNetworking.canSend(viewer, PlayerMarkersPayload.TYPE);
    }

    static void sendMarkers(ServerPlayer viewer, PlayerMarkersPayload payload) {
        ServerPlayNetworking.send(viewer, payload);
    }
    *///?} else if forge {
    /*private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        ServerConfigPayload.CHANNEL_ID, () -> PROTOCOL,
        NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

    // Older clients may support config sync without supporting player markers.
    private static final SimpleChannel MARKERS = NetworkRegistry.newSimpleChannel(
        PlayerMarkersPayload.CHANNEL_ID, () -> PROTOCOL,
        NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));
    private static BiConsumer<Connection, ServerConfigPayload> clientHandler;
    private static BiConsumer<Connection, PlayerMarkersPayload> markerHandler;

    public static void setClientHandlers(BiConsumer<Connection, ServerConfigPayload> handler,
                                         BiConsumer<Connection, PlayerMarkersPayload> markers) {
        clientHandler = handler;
        markerHandler = markers;
    }

    static boolean canSendMarkers(ServerPlayer viewer) {
        var connection = viewer.connection.connection;
        return connection.isMemoryConnection() || MARKERS.isRemotePresent(connection);
    }

    static void sendMarkers(ServerPlayer viewer, PlayerMarkersPayload payload) {
        MARKERS.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> viewer), payload);
    }

    public static boolean supportsSync(Connection connection) {
        return connection.isMemoryConnection() || CHANNEL.isRemotePresent(connection);
    }

    public static void registerPayloads() {
        CHANNEL.messageBuilder(ServerConfigPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(ServerConfigPayload::write)
            .decoder(ServerConfigPayload::new)
            .consumerMainThread((payload, context) -> clientHandler.accept(context.get().getNetworkManager(), payload))
            .add();
        MARKERS.messageBuilder(PlayerMarkersPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(PlayerMarkersPayload::write)
            .decoder(PlayerMarkersPayload::new)
            .consumerMainThread((payload, context) -> markerHandler.accept(context.get().getNetworkManager(), payload))
            .add();
    }
    *///?} else if neoforge {
    /*public static void registerPayloads(PayloadRegistrar registrar) {
        registrar.optional().playToClient(ServerConfigPayload.TYPE, ServerConfigPayload.CODEC);
    }
    *///?}

    public static void sendServerConfig(ServerPlayer player) {
        BetterLocatorBarPlatform.send(player, new ServerConfigPayload(BetterLocatorBarServerConfig.json()));
    }
}
