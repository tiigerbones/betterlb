package com.enchantedwisp.betterlb.client.core.tracking;

import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class EntityTracker {
    private static final int TAMED_COLOR = 0xFF55DD77;
    private static final int HOSTILE_COLOR = 0xFFE04040;
    private static final int PASSIVE_COLOR = 0xFFE8D24A;

    public record Marker(int color, PlayerInfo info, String name, double relativeYaw, double distanceSquared, double deltaY) {
        public String label() {
            if (!Double.isFinite(distanceSquared)) return name;
            return name + " (" + Math.round(Math.sqrt(distanceSquared)) + "m)";
        }
    }

    private EntityTracker() {}

    private static int playerColor(UUID id) {
        float hue = (id.hashCode() & 0xFFFF) / 65535F;
        return 0xFF000000 | Mth.hsvToRgb(hue, 0.6F, 0.95F);
    }

    public static List<Marker> collect(Minecraft client, BetterLocatorBarClientConfig config, float partialTick, float yaw) {
        if (client.level == null || client.player == null) return List.of();
        boolean trackMobs = config.showTamed || config.showHostile || config.showPassive;
        if (!config.showPlayers && !trackMobs) return List.of();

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

        Iterable<? extends Entity> entities = trackMobs ? client.level.entitiesForRendering() : client.level.players();
        for (Entity entity : entities) {
            if (entity == client.player || entity == camera) continue;
            double limit;
            int color;
            if (entity instanceof Player player) {
                // Reserve loaded players before filtering so a waypoint cannot bypass stealth or range.
                if (!config.showPlayers || !seen.add(player.getUUID()) || !player.isAlive()) continue;
                if (respectStealth && (player.isCrouching() || player.isInvisible() || player.isSpectator())) continue;
                limit = rangeSquared;
                color = playerColor(player.getUUID());
            } else if (entity instanceof Mob mob && mob.isAlive()) {
                // Only a confirmed owner counts. A hidden pet must not fall through to passive tracking.
                var owner = mob instanceof OwnableEntity ownable ? ownable.getOwnerReference() : null;
                if (owner != null && owner.matches(client.player)) {
                    if (!config.showTamed) continue;
                    limit = config.tamedRange * config.tamedRange;
                    color = TAMED_COLOR;
                } else if (mob instanceof Enemy) {
                    if (!config.showHostile) continue;
                    limit = config.hostileRange * config.hostileRange;
                    color = HOSTILE_COLOR;
                } else {
                    if (!config.showPassive) continue;
                    limit = config.passiveRange * config.passiveRange;
                    color = PASSIVE_COLOR;
                }
            } else {
                continue;
            }

            Vec3 target = entity.getPosition(partialTick);
            double distanceSquared = target.distanceToSqr(viewer);
            if (distanceSquared > limit) continue;

            // Minecraft yaw increases from south toward west. Wrap across the north seam.
            double dx = target.x - viewer.x;
            double dz = target.z - viewer.z;
            double relativeYaw = dx == 0 && dz == 0 ? 0 : Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - yaw);
            if (Math.abs(relativeYaw) > halfFov) continue;
            PlayerInfo info = entity instanceof Player && config.playerHeads ? connection.getPlayerInfo(entity.getUUID()) : null;
            markers.add(new Marker(color, info, entity.getName().getString(), relativeYaw, distanceSquared, target.y - viewer.y));
        }

        if (config.showPlayers && camera != null) {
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
                markers.add(new Marker(playerColor(id), info, info.getProfile().name(), relativeYaw, distanceSquared, Double.NaN));
            });
        }
        markers.sort(Comparator.comparingDouble(Marker::distanceSquared).reversed());
        return markers;
    }
}
