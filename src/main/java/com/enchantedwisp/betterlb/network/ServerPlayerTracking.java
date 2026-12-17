package com.enchantedwisp.betterlb.network;

//? if <1.21.11 {
/*import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public final class ServerPlayerTracking {
    private ServerPlayerTracking() {}

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 10 != 0) return;
        var config = BetterLocatorBarServerConfig.local();
        double limit = config.maxPlayerRange == 0 ? Double.POSITIVE_INFINITY
            : (double) config.maxPlayerRange * config.maxPlayerRange;
        for (var level : server.getAllLevels()) {
            var players = level.players();
            for (var viewer : players) {
                if (viewer.connection == null || !viewer.connection.isAcceptingMessages()
                        || !BetterLocatorBarNetworking.canSendMarkers(viewer)) continue;
                List<PlayerMarkersPayload.Entry> entries = List.of();
                if (config.allowPlayerTracking && viewer.isAlive()
                        && (!config.requireCompass || BetterLocatorBarCommon.carriesCompass(viewer.getInventory()))) {
                    entries = collect(viewer, players, limit, config.respectStealth);
                }
                // Empty snapshots also clear the last visible marker after a leave or config change.
                BetterLocatorBarNetworking.sendMarkers(viewer, new PlayerMarkersPayload(level.dimension().identifier(), entries));
            }
        }
    }

    private static List<PlayerMarkersPayload.Entry> collect(ServerPlayer viewer, List<ServerPlayer> players,
                                                            double limit, boolean respectStealth) {
        var entries = new ArrayList<PlayerMarkersPayload.Entry>();
        for (var target : players) {
            if (target == viewer || target == viewer.getCamera() || !target.isAlive()
                    || target.connection == null || !target.connection.isAcceptingMessages()
                    || !target.broadcastToPlayer(viewer)) continue;
            if (respectStealth && (target.isCrouching() || target.isShiftKeyDown()
                    || target.isInvisible() || target.isSpectator())) continue;
            double distanceSquared = viewer.distanceToSqr(target);
            if (distanceSquared > limit) continue;

            double dx = target.getX() - viewer.getX();
            double dz = target.getZ() - viewer.getZ();
            double dy = target.getY() - viewer.getY();
            double yaw = dx == 0 && dz == 0 ? Mth.wrapDegrees(viewer.getYRot()) : Math.toDegrees(Math.atan2(-dx, dz));
            entries.add(new PlayerMarkersPayload.Entry(target.getUUID(), (short) Math.round(yaw * 100),
                (float) Math.sqrt(distanceSquared), (byte) (dy >= 4 ? 1 : dy <= -4 ? -1 : 0)));
            if (entries.size() == PlayerMarkersPayload.MAX_ENTRIES) break;
        }
        return entries;
    }
}
*///?}
