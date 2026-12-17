package com.enchantedwisp.betterlb.config;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.platform.BetterLocatorBarPlatform;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.function.Supplier;

import static com.enchantedwisp.betterlb.BetterLocatorBarCommon.LOGGER;

/** Commented JSON settings shared by both loaders. */
public final class ConfigIO {
    public interface Settings {
        void sanitize();
    }

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private ConfigIO() {}

    public static Path file(String side) {
        return BetterLocatorBarPlatform.configDir().resolve(BetterLocatorBarCommon.MOD_ID + "-" + side + ".json5");
    }

    public static <T extends Settings> T load(Path file, Supplier<T> defaults) {
        T settings = defaults.get();
        if (Files.notExists(file)) {
            save(file, settings);
            return settings;
        }

        try {
            JsonObject values = read(file);
            for (Field field : settings.getClass().getFields()) {
                if (!field.isAnnotationPresent(Comment.class) || !values.has(field.getName())) continue;
                JsonElement value = values.get(field.getName());
                try {
                    if (field.getType() == Set.class) {
                        if (!value.isJsonArray()) throw new JsonParseException("Expected a list");
                        for (JsonElement item : value.getAsJsonArray()) {
                            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                                throw new JsonParseException("Expected a list of strings");
                            }
                        }
                    } else if (!value.isJsonPrimitive()
                        || (field.getType() == boolean.class && !value.getAsJsonPrimitive().isBoolean())) {
                        throw new JsonParseException("Wrong value type");
                    }
                    Object parsed = GSON.fromJson(value, field.getGenericType());
                    if (parsed == null) throw new JsonParseException("Unknown option");
                    field.set(settings, parsed);
                } catch (JsonParseException | IllegalArgumentException e) {
                    LOGGER.warn("Using default for {} in {}", field.getName(), file.getFileName());
                }
            }
        } catch (IOException | JsonParseException | IllegalAccessException e) {
            LOGGER.error("Could not load {}. Leaving the file untouched and using defaults.", file, e);
            settings = defaults.get();
        }
        settings.sanitize();
        return settings;
    }

    private static JsonObject read(Path file) throws IOException {
        JsonElement root = JsonParser.parseString(Files.readString(file));
        if (!root.isJsonObject()) throw new JsonParseException("Expected a settings object");
        return root.getAsJsonObject();
    }

    public static boolean save(Path file, Settings settings) {
        settings.sanitize();
        try {
            JsonObject previous = new JsonObject();
            if (Files.exists(file)) {
                try {
                    previous = read(file);
                } catch (JsonParseException e) {
                    Path backup = Files.createTempFile(file.getParent(), file.getFileName() + ".", ".bak");
                    Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
                    LOGGER.warn("Backed up unreadable settings to {}", backup);
                }
            }

            writeAtomically(file, format(settings, previous));
            return true;
        } catch (IOException | IllegalAccessException e) {
            LOGGER.error("Could not save {}", file, e);
            return false;
        }
    }

    public static void writeAtomically(Path file, String contents) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), file.getFileName() + ".", ".tmp");
        try {
            Files.writeString(temp, contents);
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static String format(Settings settings, JsonObject previous) throws IllegalAccessException {
        StringBuilder out = new StringBuilder("{\n");
        for (Field field : settings.getClass().getFields()) {
            Comment comment = field.getAnnotation(Comment.class);
            if (comment == null) continue;
            previous.remove(field.getName());
            out.append("\t/* ").append(comment.value().replace("*/", "* /")).append(" */\n");
            out.append('\t').append(GSON.toJson(field.getName())).append(": ")
                .append(GSON.toJson(field.get(settings))).append(",\n");
        }
        // Retain keys from other versions even when this build doesn't use them.
        for (var entry : previous.entrySet()) {
            out.append('\t').append(GSON.toJson(entry.getKey())).append(": ")
                .append(GSON.toJson(entry.getValue())).append(",\n");
        }
        if (out.length() > 2) out.setLength(out.length() - 2);
        return out.append("\n}\n").toString();
    }

    public static String toJson(Settings settings) {
        return GSON.toJson(settings);
    }

    public static <T extends Settings> T fromJson(String json, Class<T> type) {
        T settings = GSON.fromJson(json, type);
        if (settings == null) throw new JsonParseException("Missing config");
        settings.sanitize();
        return settings;
    }

    public static <T extends Settings> T copy(T settings, Class<T> type) {
        return GSON.fromJson(toJson(settings), type);
    }
}
