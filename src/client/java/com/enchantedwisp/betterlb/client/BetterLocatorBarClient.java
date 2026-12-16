package com.enchantedwisp.betterlb.client;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.ServerConfigPayload;
import net.minecraft.client.Minecraft;

public final class BetterLocatorBarClient {
    private BetterLocatorBarClient() {}

    public static void init() {
        BetterLocatorBarCommon.LOGGER.info("Initializing Better Locator Bar client");
        BetterLocatorBarClientSettings.register();
    }

    public static void tick(Minecraft client) {
        // Called at the end of each client tick, including while no world is loaded.
    }

    public static void onServerConfig(ServerConfigPayload payload) {
        if (!BetterLocatorBarServerConfig.receive(payload.json())) return;
        BetterLocatorBarClientConfig client = BetterLocatorBarClientSettings.effective();
        BetterLocatorBarCommon.LOGGER.info("Server config synced (cap {}, player range {})",
            BetterLocatorBarServerConfig.effective().maxPlayerRange, client.showPlayers ? client.playerRange : "off");
    }
}
