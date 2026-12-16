package com.enchantedwisp.betterlb.client;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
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
}
