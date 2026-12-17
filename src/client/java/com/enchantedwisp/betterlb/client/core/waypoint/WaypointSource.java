package com.enchantedwisp.betterlb.client.core.waypoint;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.client.compat.XaeroCompat;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.platform.BetterLocatorBarPlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

import java.util.List;

public final class WaypointSource {
    private static final boolean INSTALLED = BetterLocatorBarPlatform.isModLoaded("xaerominimap")
        || BetterLocatorBarPlatform.isModLoaded("xaerominimapfair");
    private static ClientLevel level;
    private static XaeroCompat.Snapshot snapshot;
    private static int ticks;
    private static boolean incompatible;
    private static boolean failed;

    private WaypointSource() {}

    public static boolean usesXaero(BetterLocatorBarClientConfig config) {
        return !config.preferOwnWaypoints && INSTALLED && !incompatible;
    }

    public static void clear() {
        level = null;
        snapshot = null;
        ticks = 0;
        failed = false;
    }

    public static void tick(Minecraft client, BetterLocatorBarClientConfig config) {
        if (client.level == null || !config.waypointsEnabled || !usesXaero(config)) {
            if (level != null) clear();
        } else {
            // Recheck edits and disabled flags once per second. Back off after a failed read.
            boolean force = level != client.level || --ticks <= 0;
            if (force || !failed) refresh(client.level, force);
        }
    }

    public static boolean openManager(Minecraft client, BetterLocatorBarClientConfig config) {
        if (client.player == null || client.level == null) return false;
        if (usesXaero(config)) refresh(client.level, true);
        return usesXaero(config) ? !failed : WaypointStore.open(client);
    }

    private static void refresh(ClientLevel current, boolean force) {
        level = current;
        try {
            var next = XaeroCompat.read(current, force ? null : snapshot);
            if (force || next != snapshot) ticks = 20;
            snapshot = next;
            failed = false;
        } catch (LinkageError error) {
            incompatible = true;
            clear();
            BetterLocatorBarCommon.LOGGER.warn("Incompatible Xaero's Minimap API, using local waypoints", error);
        } catch (RuntimeException error) {
            // A world or set may be changing. Retry without switching to editable local data.
            snapshot = null;
            ticks = 20;
            if (!failed) BetterLocatorBarCommon.LOGGER.warn("Could not read Xaero waypoints", error);
            failed = true;
        }
    }

    public static List<Waypoint> all(Minecraft client, BetterLocatorBarClientConfig config) {
        if (!usesXaero(config)) return WaypointStore.all(client);
        return level == client.level && snapshot != null ? snapshot.points() : List.of();
    }
}
