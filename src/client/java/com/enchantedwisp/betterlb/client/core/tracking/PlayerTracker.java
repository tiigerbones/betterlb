package com.enchantedwisp.betterlb.client.core.tracking;

import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class PlayerTracker {
    public record Marker(UUID id, PlayerInfo info, String name, double relativeYaw, double distanceSquared, double deltaY) {
        public int color() {
            float hue = (id.hashCode() & 0xFFFF) / 65535F;
            return 0xFF000000 | Mth.hsvToRgb(hue, 0.6F, 0.95F);
        }

        public String label() {
            if (!Double.isFinite(distanceSquared)) return name;
            return name + " (" + Math.round(Math.sqrt(distanceSquared)) + "m)";
        }
    }

    private PlayerTracker() {}

    public static List<Marker> collect(Minecraft client, BetterLocatorBarClientConfig config, float partialTick, float yaw) {
        if (!config.showPlayers || client.level == null || client.player == null) return List.of();

        Vec3 viewer = client.player.getPosition(partialTick);
        var connection = client.player.connection;
        Entity camera = client.getCameraEntity();
        boolean respectStealth = BetterLocatorBarServerConfig.effective().respectStealth;
        double rangeSquared = config.playerRange == 0 ? Double.POSITIVE_INFINITY : (double) config.playerRange * config.playerRange;
        double halfFov = config.fieldOfView / 2.0;
        List<Marker> markers = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        seen.add(client.player.getUUID());
        if (camera != null) seen.add(camera.getUUID());

        for (Player player : client.level.players()) {
            // Reserve loaded players before filtering so a waypoint cannot bypass stealth or range.
            if (!seen.add(player.getUUID()) || !player.isAlive()) continue;
            if (respectStealth && (player.isCrouching() || player.isInvisible() || player.isSpectator())) continue;

            Vec3 target = player.getPosition(partialTick);
            double distanceSquared = target.distanceToSqr(viewer);
            if (distanceSquared > rangeSquared) continue;

            // Minecraft yaw increases from south toward west. Wrap across the north seam.
            double dx = target.x - viewer.x;
            double dz = target.z - viewer.z;
            double relativeYaw = dx == 0 && dz == 0 ? 0 : Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - yaw);
            if (Math.abs(relativeYaw) > halfFov) continue;
            UUID id = player.getUUID();
            PlayerInfo info = config.playerHeads ? connection.getPlayerInfo(id) : null;
            markers.add(new Marker(id, info, player.getName().getString(), relativeYaw, distanceSquared, target.y - viewer.y));
        }

        if (camera != null) {
            var mainCamera = client.gameRenderer.mainCamera();
            connection.getWaypointManager().forEachWaypoint(camera, waypoint -> {
                UUID id = waypoint.id().left().orElse(null);
                if (id == null || !seen.add(id)) return;
                PlayerInfo info = connection.getPlayerInfo(id);
                if (info == null || (respectStealth && info.getGameMode() == GameType.SPECTATOR)) return;

                // Vanilla reports infinity for direction-only waypoints. Only unlimited range accepts them.
                double distanceSquared = waypoint.distanceSquared(camera);
                if (distanceSquared > rangeSquared) return;
                double relativeYaw = waypoint.yawAngleToCamera(camera.level(), mainCamera, entity -> partialTick);
                if (!Double.isFinite(relativeYaw) || Math.abs(relativeYaw) > halfFov) return;
                // Distant waypoints do not reliably provide a player's elevation.
                markers.add(new Marker(id, info, info.getProfile().name(), relativeYaw, distanceSquared, Double.NaN));
            });
        }
        markers.sort(Comparator.comparingDouble(Marker::distanceSquared).reversed());
        return markers;
    }
}
