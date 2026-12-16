package com.enchantedwisp.betterlb.client;

import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.ConfigIO;

public final class BetterLocatorBarClientSettings {
    private static BetterLocatorBarClientConfig config;
    private static String savedJson;

    private BetterLocatorBarClientSettings() {}

    public static void register() {
        config = ConfigIO.load(ConfigIO.file("client"), BetterLocatorBarClientConfig::new);
        savedJson = ConfigIO.toJson(config);
    }

    public static BetterLocatorBarClientConfig get() {
        if (config == null) register();
        return config;
    }

    public static boolean hasChanges() {
        return !ConfigIO.toJson(get()).equals(savedJson);
    }

    public static boolean save() {
        get().sanitize();
        if (!hasChanges()) return true;
        if (!ConfigIO.save(ConfigIO.file("client"), config)) return false;
        savedJson = ConfigIO.toJson(config);
        return true;
    }
}
