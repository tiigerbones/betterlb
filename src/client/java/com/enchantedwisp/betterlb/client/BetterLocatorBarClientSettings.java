package com.enchantedwisp.betterlb.client;

import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.config.ConfigIO;

public final class BetterLocatorBarClientSettings {
    private static BetterLocatorBarClientConfig config;
    private static String savedJson;
    private static BetterLocatorBarClientConfig effective;
    private static BetterLocatorBarServerConfig appliedServer;

    private BetterLocatorBarClientSettings() {}

    public static void register() {
        config = ConfigIO.load(ConfigIO.file("client"), BetterLocatorBarClientConfig::new);
        savedJson = ConfigIO.toJson(config);
        effective = null;
    }

    public static BetterLocatorBarClientConfig get() {
        if (config == null) register();
        return config;
    }

    public static boolean hasChanges() {
        return !ConfigIO.toJson(get()).equals(savedJson);
    }

    /** Gameplay reads this copy so server limits never change the player's saved preferences. */
    public static BetterLocatorBarClientConfig effective() {
        if (config == null) register();
        // Both local saves and remote syncs replace the server config instance.
        BetterLocatorBarServerConfig server = BetterLocatorBarServerConfig.effective();
        if (effective == null || appliedServer != server) {
            // The open screen can hold unsaved edits when a server reload arrives.
            effective = ConfigIO.fromJson(savedJson, BetterLocatorBarClientConfig.class);
            server.apply(effective);
            appliedServer = server;
        }
        return effective;
    }

    public static boolean save() {
        get().sanitize();
        if (!hasChanges()) return true;
        if (!ConfigIO.save(ConfigIO.file("client"), config)) return false;
        savedJson = ConfigIO.toJson(config);
        effective = null;
        return true;
    }
}
