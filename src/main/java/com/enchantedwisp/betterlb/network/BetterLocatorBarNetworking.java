package com.enchantedwisp.betterlb.network;

import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.platform.BetterLocatorBarPlatform;
import net.minecraft.server.level.ServerPlayer;
//? if fabric && >=1.20.5 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} else if fabric {
/*import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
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
    *///?} else if forge {
    /*private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        ServerConfigPayload.CHANNEL_ID, () -> PROTOCOL,
        NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

    private static BiConsumer<Connection, ServerConfigPayload> clientHandler;

    public static void setClientHandler(BiConsumer<Connection, ServerConfigPayload> handler) {
        clientHandler = handler;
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
