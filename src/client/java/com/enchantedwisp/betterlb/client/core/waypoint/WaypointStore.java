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

    private record Storage(Path source, Path destination) {}

    private WaypointStore() {}

    public static void clear() {
        connection = null;
        file = null;
        entries = List.of();
    }

    public static List<Waypoint> all(Minecraft client) {
        return connection == client.getConnection() ? entries : List.of();
    }

    public static boolean open(Minecraft client) {
        var current = client.getConnection();
        if (connection == current) return file != null;
        clear();
        if (current == null) return false;
        Storage storage = storageFor(client);
        if (storage == null) return false;
        Path path = storage.source();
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
                entries = List.of(saved);
            }
            file = storage.destination();
            return true;
        } catch (IOException | JsonParseException e) {
            // Keep writes disabled for this session rather than replacing unreadable data.
            BetterLocatorBarCommon.LOGGER.error("Could not read waypoints from {}", path, e);
            return false;
        }
    }

    private static Storage storageFor(Minecraft client) {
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
        // Legacy names replaced spaces, ports and other special characters with underscores.
        Path directory = BetterLocatorBarPlatform.configDir().resolve("better-lb").resolve("waypoints");
        String safe = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path legacy = directory.resolve(prefix + safe + ".json");
        if (!safe.contains("_") && safe.length() <= 120) return new Storage(legacy, legacy);
        var id = UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
        Path distinct = directory.resolve(prefix + safe.substring(0, Math.min(80, safe.length())) + "~" + id + ".json");
        // An ambiguous legacy file is an import source only. Never write edits back to a shared name.
        Path source = Files.notExists(distinct) && Files.exists(legacy) ? legacy : distinct;
        return new Storage(source, distinct);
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
            entries = List.copyOf(updated);
            return true;
        } catch (IOException e) {
            BetterLocatorBarCommon.LOGGER.error("Could not save waypoints to {}", file, e);
            return false;
        }
    }
}
