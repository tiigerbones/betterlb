package com.enchantedwisp.betterlb.client;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.client.core.tracking.EntityTracker;
import com.enchantedwisp.betterlb.client.core.waypoint.Waypoint;
import com.enchantedwisp.betterlb.client.core.waypoint.WaypointSource;
import com.enchantedwisp.betterlb.client.core.waypoint.WaypointStore;
import com.enchantedwisp.betterlb.client.core.waypoint.screen.WaypointManagerScreen;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.ServerConfigPayload;
//? if <1.21.11 {
/*import com.enchantedwisp.betterlb.network.PlayerMarkersPayload;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.Connection;
import java.util.List;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class BetterLocatorBarClient {
    private static boolean hasCompass;
    private static LocalPlayer deadPlayer;
    private static Waypoint failedRemoval;

    //? if <1.21.11 {
    /*private static ClientLevel markerLevel;
    private static List<PlayerMarkersPayload.Entry> playerMarkers = List.of();
    private static int markerTicks;
    // Even an empty snapshot confirms support for the rest of this connection.
    private static int markerWaitTicks = 40;

    public static boolean missingServerTracking() {
        Minecraft client = Minecraft.getInstance();
        return markerWaitTicks == 0 && client.level != null && client.getConnection() != null
            && client.getSingleplayerServer() == null && !BetterLocatorBarServerConfig.locksPlayers();
    }

    public static void onPlayerMarkers(Connection connection, PlayerMarkersPayload payload) {
        Minecraft client = Minecraft.getInstance();
        var current = client.getConnection();
        if (current == null || current.getConnection() != connection || !connection.isConnected()
                || client.level == null || !client.level.dimension().identifier().equals(payload.dimension())) return;
        markerLevel = client.level;
        markerWaitTicks = -1;
        playerMarkers = payload.entries();
        markerTicks = 40;
    }

    public static List<PlayerMarkersPayload.Entry> playerMarkers(ClientLevel level) {
        return level == markerLevel ? playerMarkers : List.of();
    }

    private static void clearPlayerMarkers() {
        markerLevel = null;
        playerMarkers = List.of();
        markerTicks = 0;
    }
    *///?}

    private BetterLocatorBarClient() {}

    public static void init() {
        BetterLocatorBarCommon.LOGGER.info("Initializing Better Locator Bar client");
        BetterLocatorBarClientSettings.register();
    }

    public static void disconnect() {
        //? if <1.21.11 {
        /*clearPlayerMarkers();
        markerWaitTicks = 40;
        *///?}
        deadPlayer = null;
        failedRemoval = null;
        WaypointStore.clear();
        WaypointSource.clear();
        BetterLocatorBarServerConfig.clearSynced();
        hasCompass = false;
    }

    public static void onDeath(Minecraft client) {
        var player = client.player;
        if (player == null || client.level == null || player == deadPlayer) return;
        deadPlayer = player;
        var config = BetterLocatorBarClientSettings.effective();
        if (!config.deathWaypoint || WaypointSource.usesXaero(config)) return;
        if (!WaypointStore.open(client)) {
            client.gui.hud.setOverlayMessage(Component.translatable("message.betterlb.waypoints_unavailable"), false);
        } else if (!WaypointStore.recordDeath(client.level.dimension().identifier().toString(), player.blockPosition())) {
            client.gui.hud.setOverlayMessage(Component.translatable("message.betterlb.waypoint_save_failed"), false);
        }
    }

    private static void checkArrival(Minecraft client) {
        var player = client.player;
        var point = WaypointStore.latestDeath();
        if (point == null || !point.enabled || player == deadPlayer || !player.isAlive() || player.isSpectator()) return;
        if (!point.dimension.equals(client.level.dimension().identifier().toString())
                || player.position().distanceToSqr(point.x + 0.5, point.y + 0.5, point.z + 0.5) > 9.0) {
            failedRemoval = null;
            return;
        }
        // Retry a failed write on the next arrival, never every tick.
        if (point != failedRemoval && !WaypointStore.remove(point)) {
            failedRemoval = point;
            client.gui.hud.setOverlayMessage(Component.translatable("message.betterlb.waypoint_save_failed"), false);
        }
    }

    public static void tick(Minecraft client) {
        //? if <1.21.11 {
        /*if (markerLevel != null && (markerLevel != client.level || --markerTicks <= 0)) clearPlayerMarkers();
        if (markerWaitTicks > 0 && client.level != null && client.player != null) markerWaitTicks--;
        *///?}
        if (client.player != deadPlayer) deadPlayer = null;
        if (client.player == null || client.level == null) {
            hasCompass = false;
            WaypointSource.clear();
            return;
        }
        hasCompass = BetterLocatorBarServerConfig.effective().requireCompass
            && BetterLocatorBarCommon.carriesCompass(client.player.getInventory());
        while (Keybinds.TOGGLE.consumeClick()) {
            BetterLocatorBarClientConfig config = BetterLocatorBarClientSettings.get();
            config.enabled = !config.enabled;
            String message = config.enabled ? "message.betterlb.enabled" : "message.betterlb.disabled";
            if (!BetterLocatorBarClientSettings.save()) {
                config.enabled = !config.enabled;
                message = "message.betterlb.save_failed";
            }
            client.gui.hud.setOverlayMessage(Component.translatable(message), false);
        }
        while (Keybinds.CYCLE_MODE.consumeClick()) {
            BetterLocatorBarClientConfig config = BetterLocatorBarClientSettings.get();
            var previous = config.barAnchor;
            var positions = BetterLocatorBarClientConfig.Anchor.values();
            var next = positions[(config.barAnchor.ordinal() + 1) % positions.length];
            config.barAnchor = next;
            if (BetterLocatorBarClientSettings.save()) {
                client.gui.hud.setOverlayMessage(Component.translatable("message.betterlb.placement",
                    Component.translatable("placement.betterlb." + next.name().toLowerCase(Locale.ROOT))), false);
            } else {
                config.barAnchor = previous;
                client.gui.hud.setOverlayMessage(Component.translatable("message.betterlb.save_failed"), false);
            }
        }
        var config = BetterLocatorBarClientSettings.effective();
        WaypointSource.tick(client, config);
        boolean loaded = config.waypointsEnabled && !WaypointSource.usesXaero(config) && WaypointStore.open(client);
        if (loaded && config.removeDeathWaypointOnArrival) checkArrival(client);
        while (Keybinds.ADD_WAYPOINT.consumeClick()) {
            client.gui.hud.setOverlayMessage(editWaypoint(client, config, loaded, true), false);
        }
        while (Keybinds.REMOVE_WAYPOINT.consumeClick()) {
            client.gui.hud.setOverlayMessage(editWaypoint(client, config, loaded, false), false);
        }
        while (Keybinds.WAYPOINT_MANAGER.consumeClick()) {
            if (client.gui.screen() == null) client.gui.setScreen(new WaypointManagerScreen(null));
        }
    }

    private static Component editWaypoint(Minecraft client, BetterLocatorBarClientConfig config, boolean loaded, boolean add) {
        if (!config.waypointsEnabled) return Component.translatable("message.betterlb.waypoints_disabled");
        if (WaypointSource.usesXaero(config)) return Component.translatable("message.betterlb.waypoints_xaero");
        if (!loaded) return Component.translatable("message.betterlb.waypoints_unavailable");
        if (add) {
            var point = WaypointStore.add(client.level.dimension().identifier().toString(), client.player.blockPosition());
            if (point != null) return Component.translatable("message.betterlb.waypoint_added", point.name, point.x, point.y, point.z);
        } else {
            var point = EntityTracker.targetedWaypoint(client, config);
            if (point == null) return Component.translatable("message.betterlb.waypoint_none");
            if (WaypointStore.remove(point)) return Component.translatable("message.betterlb.waypoint_removed", point.name);
        }
        return Component.translatable("message.betterlb.waypoint_save_failed");
    }

    public static boolean canShowBar() {
        return hasCompass || !BetterLocatorBarServerConfig.effective().requireCompass;
    }

    public static void onServerConfig(ServerConfigPayload payload) {
        if (!BetterLocatorBarServerConfig.receive(payload.json())) return;
        //? if <1.21.11 {
        /*clearPlayerMarkers();
        *///?}
        BetterLocatorBarClientConfig client = BetterLocatorBarClientSettings.effective();
        BetterLocatorBarCommon.LOGGER.info("Server config synced (cap {}, player range {})",
            BetterLocatorBarServerConfig.effective().maxPlayerRange, client.showPlayers ? client.playerRange : "off");
    }
}
