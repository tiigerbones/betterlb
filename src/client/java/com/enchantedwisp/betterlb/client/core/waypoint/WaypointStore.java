package com.enchantedwisp.betterlb.client.core.waypoint;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.config.ConfigIO;
import com.enchantedwisp.betterlb.platform.BetterLocatorBarPlatform;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public final class WaypointStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final int[] PALETTE = {
        0xFFFF5555, 0xFF55FF55, 0xFF5599FF, 0xFFFFFF55, 0xFFFF55FF, 0xFF55FFFF, 0xFFFFAA00, 0xFFFFFFFF
    };

    private static ClientPacketListener connection;
    private static Path file;
    private static List<Waypoint> entries = List.of();
    private static Waypoint latestDeath;

    private WaypointStore() {}

    public static void clear() {
        connection = null;
        file = null;
        entries = List.of();
        latestDeath = null;
    }

    public static List<Waypoint> all(Minecraft client) {
        return connection == client.getConnection() ? entries : List.of();
    }

    public static boolean open(Minecraft client) {
        var current = client.getConnection();
        if (connection == current) return file != null;
        clear();
        if (current == null) return false;
        Path path = pathFor(client);
        if (path == null) return false;
        connection = current;
        try {
            if (!Files.notExists(path)) {
                Waypoint[] saved = GSON.fromJson(Files.readString(path), Waypoint[].class);
                if (saved == null) throw new JsonParseException("Expected a waypoint array");
                for (var point : saved) {
                    if (point == null || point.dimension == null || point.name == null) {
                        throw new JsonParseException("Invalid waypoint entry");
                    }
                }
                setEntries(List.of(saved));
            }
            file = path;
            return true;
        } catch (IOException | JsonParseException e) {
            // Keep writes disabled for this session rather than replacing unreadable data.
            BetterLocatorBarCommon.LOGGER.error("Could not read waypoints from {}", path, e);
            return false;
        }
    }

    private static Path pathFor(Minecraft client) {
        String prefix;
        String name;
        var server = client.getSingleplayerServer();
        if (server != null) {
            Path folder = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
            if (folder == null) return null;
            prefix = "sp_";
            name = folder.toString();
        } else {
            var data = client.getCurrentServer();
            if (data == null || data.ip == null || data.ip.isBlank()) return null;
            prefix = "mp_";
            name = data.ip;
        }
        Path directory = BetterLocatorBarPlatform.configDir().resolve(BetterLocatorBarCommon.MOD_ID).resolve("waypoints");
        String safe = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        // Keep names distinct when replacing special characters or shortening long paths.
        if (!safe.equals(name) || safe.length() > 120) {
            var id = UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
            safe = safe.substring(0, Math.min(80, safe.length())) + "~" + id;
        }
        return directory.resolve(prefix + safe + ".json");
    }

    private static void setEntries(List<Waypoint> points) {
        entries = points;
        latestDeath = null;
        for (Waypoint point : entries) {
            if (point.death) latestDeath = point;
        }
    }

    public static boolean recordDeath(String dimension, BlockPos pos) {
        String latest = Component.translatable("waypoint.betterlb.latest_death").getString();
        var updated = new ArrayList<Waypoint>(entries.size() + 1);
        for (Waypoint point : entries) {
            if (point.death) {
                point = point.copy();
                point.death = false;
                if (latest.equals(point.name)) {
                    point.name = Component.translatable("waypoint.betterlb.old_death").getString();
                }
            }
            updated.add(point);
        }
        Waypoint point = new Waypoint();
        point.name = latest;
        point.dimension = dimension;
        point.x = pos.getX();
        point.y = pos.getY();
        point.z = pos.getZ();
        point.color = 0xFFFF5555;
        point.icon = Waypoint.SKULL;
        point.death = true;
        updated.add(point);
        return save(updated);
    }

    public static Waypoint latestDeath() {
        return latestDeath;
    }

    public static Waypoint add(String dimension, BlockPos pos) {
        Waypoint point = create(dimension, pos);
        return commit(null, point) ? point : null;
    }

    public static Waypoint create(String dimension, BlockPos pos) {
        var point = new Waypoint();
        var names = new HashSet<String>();
        for (var entry : entries) names.add(entry.name);
        int number = 1;
        while (names.contains("Waypoint " + number)) number++;
        point.name = "Waypoint " + number;
        point.dimension = dimension;
        point.x = pos.getX();
        point.y = pos.getY();
        point.z = pos.getZ();
        point.color = PALETTE[(number - 1) % PALETTE.length];
        return point;
    }

    /** Replace an existing entry in place, or append a new draft when original is null. */
    public static boolean commit(Waypoint original, Waypoint draft) {
        var updated = new ArrayList<>(entries);
        if (original == null) {
            updated.add(draft);
        } else {
            int index = updated.indexOf(original);
            if (index < 0) return false;
            updated.set(index, draft);
        }
        return save(updated);
    }

    public static boolean remove(Waypoint point) {
        var updated = new ArrayList<>(entries);
        return updated.remove(point) && save(updated);
    }

    private static boolean save(List<Waypoint> updated) {
        if (file == null) return false;
        try {
            ConfigIO.writeAtomically(file, GSON.toJson(updated));
            setEntries(List.copyOf(updated));
            return true;
        } catch (IOException e) {
            BetterLocatorBarCommon.LOGGER.error("Could not save waypoints to {}", file, e);
            return false;
        }
    }
}
