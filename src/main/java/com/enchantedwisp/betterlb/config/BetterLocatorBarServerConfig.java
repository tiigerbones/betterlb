package com.enchantedwisp.betterlb.config;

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
    @Comment("Maximum player tracking distance in blocks (0-1024). 0 means unlimited. Default: 0")
    public int maxPlayerRange = 0;

    private static BetterLocatorBarServerConfig local;

    @Override
    public void sanitize() {
        int fixed = Math.clamp(maxPlayerRange, 0, 1024);
        if (fixed != maxPlayerRange) {
            LOGGER.warn("Correcting maxPlayerRange: {} to {} (allowed 0-1024)", maxPlayerRange, fixed);
            maxPlayerRange = fixed;
        }
    }

    public static void load() {
        local = ConfigIO.load(ConfigIO.file("server"), BetterLocatorBarServerConfig::new);
    }

    public static BetterLocatorBarServerConfig local() {
        if (local == null) load();
        return local;
    }

    public static boolean save(BetterLocatorBarServerConfig edited) {
        if (!ConfigIO.save(ConfigIO.file("server"), edited)) return false;
        local = ConfigIO.copy(edited, BetterLocatorBarServerConfig.class);
        return true;
    }
}
