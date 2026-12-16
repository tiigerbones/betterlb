package com.enchantedwisp.betterlb.client.core.tracking;

import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class PlayerTracker {
    public record Marker(UUID id, double relativeYaw, double distanceSquared) {
        public int color() {
            float hue = (id.hashCode() & 0xFFFF) / 65535F;
            return 0xFF000000 | Mth.hsvToRgb(hue, 0.6F, 0.95F);
        }
    }

    private PlayerTracker() {}

    public static List<Marker> nearby(Minecraft client, BetterLocatorBarClientConfig config, float partialTick, float yaw) {
        if (!config.showPlayers || client.level == null || client.player == null) return List.of();

        Vec3 viewer = client.player.getPosition(partialTick);
        boolean respectStealth = BetterLocatorBarServerConfig.effective().respectStealth;
        double rangeSquared = (double) config.playerRange * config.playerRange;
        List<Marker> markers = new ArrayList<>();
        for (Player player : client.level.players()) {
            if (player == client.player || player == client.getCameraEntity() || !player.isAlive()) continue;
            if (respectStealth && (player.isCrouching() || player.isInvisible() || player.isSpectator())) continue;

            Vec3 target = player.getPosition(partialTick);
            double distanceSquared = target.distanceToSqr(viewer);
            if (rangeSquared > 0 && distanceSquared > rangeSquared) continue;

            // Minecraft yaw increases from south toward west. Wrap across the north seam.
            double dx = target.x - viewer.x;
            double dz = target.z - viewer.z;
            double relativeYaw = dx == 0 && dz == 0 ? 0 : Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - yaw);
            if (Math.abs(relativeYaw) > config.fieldOfView / 2.0) continue;
            markers.add(new Marker(player.getUUID(), relativeYaw, distanceSquared));
        }
        markers.sort(Comparator.comparingDouble(Marker::distanceSquared).reversed());
        return markers;
    }
}
