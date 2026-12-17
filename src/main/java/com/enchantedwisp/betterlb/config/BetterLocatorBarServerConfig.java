package com.enchantedwisp.betterlb.config;

import com.google.gson.JsonParseException;
//? if <1.20.5 {
/*import net.minecraft.util.Mth;
*///?}

import static com.enchantedwisp.betterlb.BetterLocatorBarCommon.LOGGER;

public final class BetterLocatorBarServerConfig implements ConfigIO.Settings {
    @Comment("Hide invisible, sneaking and spectating players from the bar. Default: true")
    public boolean respectStealth = true;
    @Comment("Require a compass or recovery compass to show the bar. Default: false")
    public boolean requireCompass = false;
    @Comment("Keep compasses on death. Saved for compatibility until retention is implemented. Default: false")
    public boolean keepCompassOnDeath = false;
    @Comment("Allow players to track other players on the bar. Default: true")
    public boolean allowPlayerTracking = true;
    //? if >=1.21.11 {
    @Comment("Maximum player tracking distance in blocks (0-1024). 0 means unlimited. Default: 0")
    //?} else {
    /*@Comment("Maximum player tracking distance in blocks (0-1024). Clients can only track loaded players. 0 means no server cap. Default: 0")
    *///?}
    public int maxPlayerRange = 0;

    // Publish the config and its wire representation together for LAN hosts.
    private record LocalConfig(BetterLocatorBarServerConfig config, String json) {
        LocalConfig(BetterLocatorBarServerConfig config) {
            this(config, ConfigIO.toJson(config));
        }
    }

    private static volatile LocalConfig local;
    private static BetterLocatorBarServerConfig synced;
    private static boolean syncUnavailable;
    private static int syncedRevision;

    @Override
    public void sanitize() {
        int fixed = Math.clamp(maxPlayerRange, 0, 1024);
        if (fixed != maxPlayerRange) {
            LOGGER.warn("Correcting maxPlayerRange: {} to {} (allowed 0-1024)", maxPlayerRange, fixed);
            maxPlayerRange = fixed;
        }
    }

    public static void load() {
        local = new LocalConfig(ConfigIO.load(ConfigIO.file("server"), BetterLocatorBarServerConfig::new));
    }

    public static BetterLocatorBarServerConfig local() {
        if (local == null) load();
        return local.config();
    }

    public static String json() {
        if (local == null) load();
        return local.json();
    }

    public static boolean save(BetterLocatorBarServerConfig edited) {
        if (!ConfigIO.save(ConfigIO.file("server"), edited)) return false;
        local = new LocalConfig(ConfigIO.copy(edited, BetterLocatorBarServerConfig.class));
        return true;
    }

    // Client session only. Never persist a config received from a server.
    public static boolean receive(String json) {
        try {
            synced = ConfigIO.fromJson(json, BetterLocatorBarServerConfig.class);
            syncUnavailable = false;
            syncedRevision++;
            return true;
        } catch (JsonParseException e) {
            LOGGER.warn("Ignoring unreadable server config", e);
            markSyncUnavailable();
            return false;
        }
    }

    public static void markSyncUnavailable() {
        if (synced != null || syncUnavailable) return;
        syncUnavailable = true;
        syncedRevision++;
    }

    public static boolean syncUnavailable() {
        return syncUnavailable;
    }

    public static void clearSynced() {
        if (synced == null && !syncUnavailable) return;
        synced = null;
        syncUnavailable = false;
        syncedRevision++;
    }

    public static BetterLocatorBarServerConfig synced() {
        return synced;
    }

    public static int syncedRevision() {
        return syncedRevision;
    }

    public static BetterLocatorBarServerConfig effective() {
        return synced != null ? synced : local();
    }

    public static boolean locksPlayers() {
        return synced != null && !synced.allowPlayerTracking;
    }

    public static int syncedMaxPlayerRange() {
        return synced == null ? 0 : synced.maxPlayerRange;
    }

    public void apply(BetterLocatorBarClientConfig client) {
        if (!allowPlayerTracking) client.showPlayers = false;
        if (maxPlayerRange > 0 && (client.playerRange == 0 || client.playerRange > maxPlayerRange)) {
            client.playerRange = maxPlayerRange;
        }
    }
}
