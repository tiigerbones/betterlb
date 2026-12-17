package com.enchantedwisp.betterlb.client;

//? if forge {
/*import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.BetterLocatorBarNetworking;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

public final class BetterLocatorBarForgeClient {
    private BetterLocatorBarForgeClient() {}

    public static void registerNetworking() {
        BetterLocatorBarNetworking.setClientHandler((connection, payload) -> {
            // Ignore queued packets from a world the client has already left.
            var current = Minecraft.getInstance().getConnection();
            if (current != null && current.getConnection() == connection && connection.isConnected()) {
                BetterLocatorBarClient.onServerConfig(payload);
            }
        });
        MinecraftForge.EVENT_BUS.addListener(BetterLocatorBarForgeClient::onLogin);
        MinecraftForge.EVENT_BUS.addListener(BetterLocatorBarForgeClient::onLogout);
    }

    private static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (!BetterLocatorBarNetworking.supportsSync(event.getConnection())) {
            BetterLocatorBarServerConfig.markSyncUnavailable();
        }
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        BetterLocatorBarClient.disconnect();
    }
}
*///?}
