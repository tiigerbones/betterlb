package com.enchantedwisp.betterlb.client;

//? if fabric {
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.ServerConfigPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class BetterLocatorBarFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BetterLocatorBarClient.init();
        ClientPlayNetworking.registerGlobalReceiver(ServerConfigPayload.TYPE,
            (payload, context) -> BetterLocatorBarClient.onServerConfig(payload));
        // Fabric sends our join config before recipes and the first world chunks.
        // A clientbound-only channel cannot be detected via ClientPlayNetworking.canSend.
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> BetterLocatorBarServerConfig.markSyncUnavailable());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> BetterLocatorBarServerConfig.clearSynced());
        ClientTickEvents.END_CLIENT_TICK.register(BetterLocatorBarClient::tick);
    }
}
//?}
