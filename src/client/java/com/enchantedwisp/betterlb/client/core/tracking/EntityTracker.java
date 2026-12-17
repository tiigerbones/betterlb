package com.enchantedwisp.betterlb.client.core.tracking;

import com.enchantedwisp.betterlb.client.core.waypoint.Waypoint;
import com.enchantedwisp.betterlb.client.core.waypoint.WaypointSource;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.HeadEquipment;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.MobHeads;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
//? if >=1.21.11 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*import com.enchantedwisp.betterlb.client.core.waypoint.icon.LegacyMapIcons;
import com.enchantedwisp.betterlb.client.BetterLocatorBarClient;
import net.minecraft.nbt.Tag;
*///?}
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
//? if >=1.21.11 {
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
//?} else {
/*import net.minecraft.world.entity.animal.horse.Horse;
*///?}
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
//? if >=1.21.11 {
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
//?}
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
    private static final float MIN_HEAD_ALPHA = 0.3F;

    public record Marker(int color, PlayerInfo info, String name, double relativeYaw, double distanceSquared,
                         double deltaY, Waypoint waypoint, Identifier portrait, boolean outlined, int alpha,
                         Identifier mapSprite, HeadEquipment equipment) {
        public String label() {
            if (!Double.isFinite(distanceSquared)) return name;
            return name + " (" + Math.round(Math.sqrt(distanceSquared)) + "m)";
        }
    }

    private EntityTracker() {}

    private static int headAlpha(double distanceSquared, double rangeSquared) {
        if (rangeSquared <= 0) return 255;
        float t = (float) Math.sqrt(distanceSquared / rangeSquared);
        float eased = t * t * (3F - 2F * t);
        return Math.round(255 * (1F - (1F - MIN_HEAD_ALPHA) * eased));
    }

    private static int playerColor(UUID id) {
        float hue = (id.hashCode() & 0xFFFF) / 65535F;
        return 0xFF000000 | Mth.hsvToRgb(hue, 0.6F, 0.95F);
    }

    public static List<Marker> collect(Minecraft client, BetterLocatorBarClientConfig config, float partialTick, float yaw) {
        if (client.level == null || client.player == null) return List.of();
        boolean trackMobs = config.showTamed || config.showHostile || config.showPassive;
        Vec3 viewer = client.player.getPosition(partialTick);
        List<Marker> markers = new ArrayList<>();
        if (config.waypointsEnabled) {
            collectWaypoints(client, config, viewer, yaw, markers);
            collectHeldMaps(client, config, viewer, yaw, markers);
        }
        if (config.showPlayers || trackMobs) collectEntities(client, config, partialTick, yaw, viewer, trackMobs, markers);
        markers.sort(Comparator.comparingDouble(Marker::distanceSquared).reversed());
        return markers;
    }

    private static double relativeYaw(Vec3 viewer, double x, double z, float yaw) {
        double dx = x - viewer.x;
        double dz = z - viewer.z;
        return dx == 0 && dz == 0 ? 0 : Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - yaw);
    }

    private record MapTarget(double x, double z, Identifier sprite) {}

    // Only item decorations carry world coordinates. The rendered map also includes moving player icons.
    private static void collectHeldMaps(Minecraft client, BetterLocatorBarClientConfig config, Vec3 viewer,
                                        float yaw, List<Marker> markers) {
        ItemStack main = client.player.getMainHandItem();
        ItemStack off = client.player.getOffhandItem();
        if (!(main.getItem() instanceof MapItem) && !(off.getItem() instanceof MapItem)) return;

        Set<MapTarget> seen = new HashSet<>();
        double limit = waypointRangeSquared(config);
        for (ItemStack stack : List.of(main, off)) {
            if (!(stack.getItem() instanceof MapItem)) continue;
            //? if >=1.21.11 {
            var decorations = stack.getOrDefault(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY).decorations();
            //?} else {
            /*var tag = stack.getTag();
            if (tag == null || !tag.contains("Decorations", Tag.TAG_LIST)) continue;
            var decorations = tag.getList("Decorations", Tag.TAG_COMPOUND);
            *///?}
            if (decorations.isEmpty()) continue;
            var data = MapItem.getSavedData(stack, client.level);
            if (data != null && !data.dimension.equals(client.level.dimension())) continue;
            //? if >=1.21.11 {
            for (var entry : decorations.values()) {
                var type = entry.type();
                if (type.equals(MapDecorationTypes.PLAYER) || type.equals(MapDecorationTypes.FRAME)
                        || type.equals(MapDecorationTypes.PLAYER_OFF_MAP) || type.equals(MapDecorationTypes.PLAYER_OFF_LIMITS)) continue;
                double x = entry.x() + 0.5;
                double z = entry.z() + 0.5;
                Identifier sprite = type.value().assetId();
            //?} else {
            /*for (int i = 0; i < decorations.size(); i++) {
                var entry = decorations.getCompound(i);
                if (!entry.contains("type", Tag.TAG_BYTE) || !entry.contains("x", Tag.TAG_ANY_NUMERIC)
                        || !entry.contains("z", Tag.TAG_ANY_NUMERIC)) continue;
                Identifier sprite = LegacyMapIcons.target(entry.getByte("type"));
                if (sprite == null) continue;
                double x = entry.getDouble("x") + 0.5;
                double z = entry.getDouble("z") + 0.5;
            *///?}
                double distanceSquared = viewer.distanceToSqr(x, viewer.y, z);
                if (!Double.isFinite(distanceSquared) || distanceSquared > limit) continue;
                double angle = relativeYaw(viewer, x, z, yaw);
                if (Math.abs(angle) > config.fieldOfView / 2.0) continue;
                if (!seen.add(new MapTarget(x, z, sprite))) continue;
                markers.add(new Marker(0xFFFFFFFF, null, stack.getHoverName().getString(), angle, distanceSquared,
                    Double.NaN, null, null, false, 255, sprite, null));
            }
        }
    }

    private static double waypointRangeSquared(BetterLocatorBarClientConfig config) {
        return config.waypointRange == 0 ? Double.POSITIVE_INFINITY : (double) config.waypointRange * config.waypointRange;
    }

    private static void collectWaypoints(Minecraft client, BetterLocatorBarClientConfig config, Vec3 viewer,
                                         float yaw, List<Marker> markers) {
        String dimension = client.level.dimension().identifier().toString();
        double limit = waypointRangeSquared(config);
        for (var point : WaypointSource.all(client, config)) {
            if (!point.enabled || !dimension.equals(point.dimension)) continue;
            double x = point.x + 0.5;
            double z = point.z + 0.5;
            double distanceSquared = viewer.distanceToSqr(x, point.hasY ? point.y : viewer.y, z);
            if (distanceSquared > limit) continue;
            double angle = relativeYaw(viewer, x, z, yaw);
            if (Math.abs(angle) > config.fieldOfView / 2.0) continue;
            markers.add(new Marker(0xFF000000 | point.color, null, point.name, angle, distanceSquared,
                point.hasY ? point.y - viewer.y : Double.NaN, point, null, true, 255, null, null));
        }
    }

    public static Waypoint targetedWaypoint(Minecraft client, BetterLocatorBarClientConfig config) {
        List<Marker> visible = new ArrayList<>();
        collectWaypoints(client, config, client.player.position(), client.player.getYRot(), visible);
        return visible.stream().min(Comparator.comparingDouble((Marker marker) -> Math.abs(marker.relativeYaw()))
            .thenComparingDouble(Marker::distanceSquared)).map(Marker::waypoint).orElse(null);
    }

    private static boolean ownedBy(Mob mob, Player player) {
        if (!(mob instanceof OwnableEntity ownable)) return false;
        //? if >=1.21.11 {
        var owner = ownable.getOwnerReference();
        return owner != null && owner.matches(player);
        //?} else {
        /*// A tame flag alone cannot tell us who owns a horse.
        return player.getUUID().equals(ownable.getOwnerUUID());
        *///?}
    }

    private static void collectEntities(Minecraft client, BetterLocatorBarClientConfig config, float partialTick,
                                        float yaw, Vec3 viewer, boolean trackMobs, List<Marker> markers) {
        var connection = client.player.connection;
        Entity camera = client.getCameraEntity();
        boolean respectStealth = BetterLocatorBarServerConfig.effective().respectStealth;
        double rangeSquared = config.playerRange == 0 ? Double.POSITIVE_INFINITY : (double) config.playerRange * config.playerRange;
        double halfFov = config.fieldOfView / 2.0;
        Set<UUID> seen = new HashSet<>();
        seen.add(client.player.getUUID());
        if (camera != null) seen.add(camera.getUUID());

        Iterable<? extends Entity> entities = trackMobs ? client.level.entitiesForRendering() : client.level.players();
        for (Entity entity : entities) {
            if (entity == client.player || entity == camera) continue;
            double limit;
            int color;
            boolean mobHead = false;
            boolean pet = false;
            boolean outlined;
            if (entity instanceof Player player) {
                // Reserve loaded players before filtering so a waypoint cannot bypass stealth or range.
                if (!config.showPlayers || !seen.add(player.getUUID()) || !player.isAlive()) continue;
                if (respectStealth && (player.isCrouching() || player.isInvisible() || player.isSpectator())) continue;
                limit = rangeSquared;
                color = playerColor(player.getUUID());
                outlined = config.playerHeadOutlines;
            } else if (entity instanceof Mob mob && mob.isAlive()) {
                // Only a confirmed owner counts. A hidden pet must not fall through to passive tracking.
                if (ownedBy(mob, client.player)) {
                    if (!config.showTamed) continue;
                    limit = config.tamedRange * config.tamedRange;
                    color = TAMED_COLOR;
                    mobHead = config.tamedHeads;
                    pet = true;
                    outlined = config.tamedHeadOutlines;
                } else if (mob instanceof Enemy) {
                    if (!config.showHostile || !config.hostileFilterMode.allows(mob.getType(), config.hostileMobList)) continue;
                    limit = config.hostileRange * config.hostileRange;
                    color = HOSTILE_COLOR;
                    mobHead = config.hostileHeads;
                    outlined = config.hostileHeadOutlines;
                } else {
                    if (!config.showPassive || !config.passiveFilterMode.allows(mob.getType(), config.passiveMobList)) continue;
                    limit = config.passiveRange * config.passiveRange;
                    color = PASSIVE_COLOR;
                    mobHead = config.passiveHeads;
                    outlined = config.passiveHeadOutlines;
                }
            } else {
                continue;
            }

            Vec3 target = entity.getPosition(partialTick);
            double distanceSquared = target.distanceToSqr(viewer);
            if (distanceSquared > limit) continue;

            double relativeYaw = relativeYaw(viewer, target.x, target.z, yaw);
            if (Math.abs(relativeYaw) > halfFov) continue;
            PlayerInfo info = entity instanceof Player && config.playerHeads ? connection.getPlayerInfo(entity.getUUID()) : null;
            Identifier portrait = mobHead && entity instanceof Mob mob ? MobHeads.iconFor(mob) : null;
            int alpha = portrait != null && config.headsFadeWithDistance ? headAlpha(distanceSquared, limit) : 255;
            HeadEquipment equipment = null;
            if (info != null && config.playerHelmets && entity instanceof Player player) {
                equipment = HeadEquipment.helmet(player);
            } else if (portrait != null && entity instanceof Mob mob) {
                // Visible mounts can have equipment without a synced owner.
                //? if >=1.21.11 {
                boolean armor = config.petArmor && (pet || mob instanceof AbstractHorse || mob instanceof HappyGhast);
                //?} else {
                /*boolean armor = config.petArmor && mob instanceof Horse;
                *///?}
                boolean collar = config.petCollars && pet;
                if (armor || collar) equipment = HeadEquipment.pet(mob, collar, armor);
            }
            markers.add(new Marker(color, info, entity.getName().getString(), relativeYaw, distanceSquared,
                target.y - viewer.y, null, portrait, outlined, alpha, null, equipment));
        }

        //? if >=1.21.11 {
        if (config.showPlayers && camera != null) {
            //? if >=26.1 {
            var mainCamera = client.gameRenderer.mainCamera();
            //?} else {
            /*var mainCamera = client.gameRenderer.getMainCamera();
            *///?}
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
                markers.add(new Marker(playerColor(id), info, info.getProfile().name(), relativeYaw, distanceSquared,
                    Double.NaN, null, null, config.playerHeadOutlines, 255, null, null));
            });
        }
        //?} else {
        /*if (!config.showPlayers) return;
        for (var remote : BetterLocatorBarClient.playerMarkers(client.level)) {
            UUID id = remote.id();
            // A loaded player always wins, even when filtered out by stealth or range.
            if (!seen.add(id)) continue;
            PlayerInfo info = connection.getPlayerInfo(id);
            if (info == null || (respectStealth && info.getGameMode() == GameType.SPECTATOR)) continue;
            double distanceSquared = (double) remote.distance() * remote.distance();
            if (distanceSquared > rangeSquared) continue;
            double angle = Mth.wrapDegrees(remote.bearing() / 100.0 - yaw);
            if (Math.abs(angle) > halfFov) continue;
            markers.add(new Marker(playerColor(id), info, info.getProfile().name(), angle, distanceSquared,
                remote.elevation() * 4.0, null, null, config.playerHeadOutlines, 255, null, null));
        }
        *///?}
    }
}
