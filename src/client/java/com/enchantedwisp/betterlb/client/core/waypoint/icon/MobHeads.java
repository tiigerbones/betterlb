package com.enchantedwisp.betterlb.client.core.waypoint.icon;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.api.icon.LayerTransform;
import com.enchantedwisp.betterlb.client.core.tracking.MobVariants;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.io.DataInputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

/** The waypoint picker uses base portraits. Live markers also follow age and variant changes. */
public final class MobHeads {
    private static final Identifier DEFINITIONS = Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "waypoint_heads.json");
    private static final String MOD_FILE = BetterLocatorBarCommon.MOD_ID + "/mob_icons.json";
    private static final Map<String, Portraits> PORTRAITS = new HashMap<>();
    private static final Map<String, String> NAMES = new LinkedHashMap<>();
    private static final Map<EntityType<?>, Optional<Portraits>> ENTITY_ICONS = new IdentityHashMap<>();
    private static final Map<Identifier, Optional<Resolved>> TEXTURES = new HashMap<>();

    private record Layer(float u, float v, int width, int height, float x, float y, boolean mirror,
                         List<Identifier> texture, int tint, LayerTransform display) {}

    record Model(int textureWidth, int textureHeight, float canvasWidth, float canvasHeight, float rotation,
                 List<Layer> layers) {}

    private record Layout(List<Identifier> textures, int[] textureSize, int[] textureAspect, Model model) {}
    private record Look(Identifier icon, List<Layout> layouts) {
        static final Look EMPTY = new Look(null, List.of());
    }
    private record Variant(Look adult, Look baby) {}
    private record Head(String id, String nameKey, Variant base, Map<String, Variant> variants) {}
    private record AgePortraits(Identifier adult, Identifier baby) {}
    private record Portraits(AgePortraits base, Map<String, AgePortraits> variants) {}
    private record BakeKey(Model model, Resolved texture) {}
    record Resolved(Identifier texture, int textureWidth, int textureHeight) {}
    record PlannedLayer(Resolved texture, float u, float v, int uWidth, int vHeight,
                        LayerTransform.Sampler sampler, int tint) {}

    private MobHeads() {}

    static void reload() {
        MobPortraits.releaseAll();
        PORTRAITS.clear();
        NAMES.clear();
        ENTITY_ICONS.clear();
        TEXTURES.clear();
        Map<BakeKey, Optional<Identifier>> baked = new HashMap<>();
        var resources = Minecraft.getInstance().getResourceManager();
        Map<String, Model> models = new HashMap<>();
        for (Head head : load(resources, models).values()) {
            try {
                Look adult = head.base().adult();
                Look baby = head.base().baby();
                AgePortraits base = new AgePortraits(resolve(baked, adult), resolve(baked, baby, adult));
                Map<String, AgePortraits> variants = new HashMap<>();
                head.variants().forEach((key, variant) -> variants.put(key, new AgePortraits(
                    resolve(baked, variant.adult(), adult),
                    resolve(baked, variant.baby(), variant.adult(), baby, adult))));
                String icon = "mob:" + head.id();
                PORTRAITS.put(icon, new Portraits(base, variants));
                if (base.adult() != null) NAMES.put(icon, head.nameKey());
            } catch (RuntimeException e) {
                BetterLocatorBarCommon.LOGGER.warn("Skipping mob portrait {}", head.id(), e);
            }
        }
        HeadEquipment.reload(resources, models);
        TEXTURES.clear();
    }

    public static Identifier iconFor(Mob mob) {
        Portraits portraits = ENTITY_ICONS.computeIfAbsent(mob.getType(), entity -> {
            Identifier key = EntityType.getKey(entity);
            String icon = "mob:" + ("minecraft".equals(key.getNamespace()) ? key.getPath() : key.toString());
            return Optional.ofNullable(PORTRAITS.get(icon));
        }).orElse(null);
        if (portraits == null) return null;
        String variant = portraits.variants().isEmpty() ? null : MobVariants.variant(mob);
        AgePortraits ages = variant == null ? portraits.base() : portraits.variants().getOrDefault(variant, portraits.base());
        return mob.isBaby() ? ages.baby() : ages.adult();
    }

    public static List<String> available() {
        return List.copyOf(NAMES.keySet());
    }

    static String nameKey(String icon) {
        return NAMES.get(icon);
    }

    public static Identifier textureFor(String icon) {
        Portraits portraits = PORTRAITS.get(icon);
        return portraits == null ? null : portraits.base().adult();
    }

    private static Identifier resolve(Map<BakeKey, Optional<Identifier>> baked, Look... looks) {
        // A pack's hand-drawn replacement takes priority over any generated portrait.
        for (Look look : looks) {
            if (look.icon() != null && texture(look.icon()) != null) return look.icon();
        }
        for (Look look : looks) {
            Identifier portrait = build(baked, look);
            if (portrait != null) return portrait;
        }
        return null;
    }

    private static Identifier build(Map<BakeKey, Optional<Identifier>> baked, Look look) {
        for (Layout layout : look.layouts()) {
            for (Identifier candidate : layout.textures()) {
                Resolved texture = texture(candidate);
                if (texture == null) continue;
                int[] wanted = layout.textureSize();
                if (wanted != null && (wanted[0] != texture.textureWidth() || wanted[1] != texture.textureHeight())) continue;
                int[] aspect = layout.textureAspect();
                if (aspect != null && (long) texture.textureWidth() * aspect[1] != (long) texture.textureHeight() * aspect[0]) continue;
                Identifier portrait = baked.computeIfAbsent(new BakeKey(layout.model(), texture),
                    key -> Optional.ofNullable(bake(key.model(), key.texture()))).orElse(null);
                if (portrait != null) return portrait;
            }
        }
        return null;
    }

    private static Identifier bake(Model model, Resolved base) {
        List<PlannedLayer> layers = new ArrayList<>();
        for (Layer layer : model.layers()) {
            Resolved texture = layer.texture() == null ? base : firstTexture(layer.texture());
            if (texture == null) continue;
            // Scale the texture rectangle for higher-resolution resource packs.
            float sx = texture.textureWidth() / (float) model.textureWidth();
            float sy = texture.textureHeight() / (float) model.textureHeight();
            float u = layer.u() * sx, v = layer.v() * sy;
            int uWidth = Math.max(1, Math.round(layer.width() * sx)), vHeight = Math.max(1, Math.round(layer.height() * sy));
            if (layer.mirror()) {
                u += uWidth;
                uWidth = -uWidth;
            }
            layers.add(new PlannedLayer(texture, u, v, uWidth, vHeight,
                layer.display().at(layer.x(), layer.y()), layer.display().shaded(layer.tint())));
        }
        return MobPortraits.bake(model, layers);
    }

    private static Resolved firstTexture(List<Identifier> candidates) {
        for (Identifier candidate : candidates) {
            Resolved texture = texture(candidate);
            if (texture != null) return texture;
        }
        return null;
    }

    private static Resolved texture(Identifier id) {
        return TEXTURES.computeIfAbsent(id, key -> {
            Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(key);
            if (resource.isEmpty()) return Optional.empty();
            int[] size = pngSize(resource.get());
            return size == null ? Optional.empty() : Optional.of(new Resolved(key, size[0], size[1]));
        }).orElse(null);
    }

    static Identifier bakeEquipment(Model model, Identifier id) {
        Resolved source = texture(id);
        return source == null ? null : bake(model, source);
    }

    private static Map<String, Head> load(ResourceManager resources, Map<String, Model> models) {
        Map<String, Head> result = new LinkedHashMap<>();
        // mods' own files first (by namespace, for a stable order), then every pack's waypoint_heads.json,
        // lowest priority first, so a resource pack can still override any single entry
        for (String namespace : new TreeSet<>(resources.getNamespaces())) {
            Identifier file = Identifier.tryParse(namespace + ":" + MOD_FILE);
            if (file != null) readStack(resources, file, models, result);
        }
        if (resources.getResourceStack(DEFINITIONS).isEmpty()) BetterLocatorBarCommon.LOGGER.warn("Missing {}", DEFINITIONS);
        readStack(resources, DEFINITIONS, models, result);
        return result;
    }

    private static void readStack(ResourceManager resources, Identifier file, Map<String, Model> models, Map<String, Head> result) {
        for (Resource resource : resources.getResourceStack(file)) {
            try (Reader reader = resource.openAsReader()) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                // models named in this file; names from files read earlier stay usable
                if (root.has("models")) {
                    for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("models").entrySet()) {
                        try {
                            models.put(entry.getKey(), parseModel(entry.getValue().getAsJsonObject()));
                        } catch (Exception e) {
                            BetterLocatorBarCommon.LOGGER.warn("Skipping broken model {} in {}: {}", entry.getKey(), file, e.getMessage());
                        }
                    }
                }
                if (!root.has("heads")) continue;
                for (JsonElement element : root.getAsJsonArray("heads")) {
                    try {
                        JsonObject json = element.getAsJsonObject();
                        Head head = parse(json, models, result.get(json.get("id").getAsString()));
                        result.put(head.id(), head);
                    } catch (Exception e) {
                        BetterLocatorBarCommon.LOGGER.warn("Skipping a broken entry in {}: {}", file, e.getMessage());
                    }
                }
            } catch (Exception e) {
                BetterLocatorBarCommon.LOGGER.error("Could not read {}", file, e);
            }
        }
    }

    private static Head parse(JsonObject json, Map<String, Model> models, Head previous) {
        String id = json.get("id").getAsString();
        String name = previous == null ? defaultName(id) : previous.nameKey();
        if (json.has("name")) name = json.get("name").getAsString();
        Variant base = parseVariant(json, models, previous == null ? null : previous.base());
        Map<String, Variant> variants = new HashMap<>();
        if (previous != null) variants.putAll(previous.variants());
        if (json.has("variants")) {
            for (var entry : json.getAsJsonObject("variants").entrySet()) {
                String key = entry.getKey();
                try {
                    variants.put(key, parseVariant(entry.getValue(), models, variants.get(key)));
                } catch (RuntimeException e) {
                    BetterLocatorBarCommon.LOGGER.warn("Skipping broken variant {} for {}: {}", key, id, e.getMessage());
                }
            }
        }
        return new Head(id, name, base, variants);
    }

    private static Variant parseVariant(JsonElement element, Map<String, Model> models, Variant previous) {
        JsonElement baby = element.isJsonObject() ? element.getAsJsonObject().get("baby") : null;
        return new Variant(parseLook(element, models, previous == null ? Look.EMPTY : previous.adult()),
            parseLook(baby, models, previous == null ? Look.EMPTY : previous.baby()));
    }

    private static Look parseLook(JsonElement element, Map<String, Model> models, Look previous) {
        if (element == null) return previous;
        if (element.isJsonPrimitive()) return new Look(Identifier.tryParse(element.getAsString()), previous.layouts());
        JsonObject json = element.getAsJsonObject();
        Identifier icon = json.has("icon") ? Identifier.tryParse(json.get("icon").getAsString()) : previous.icon();
        if (!json.has("layouts") && !json.has("layers")) return new Look(icon, previous.layouts());
        List<Layout> layouts = new ArrayList<>();
        if (json.has("layouts")) {
            for (JsonElement layout : json.getAsJsonArray("layouts")) {
                JsonObject object = layout.getAsJsonObject();
                layouts.add(new Layout(identifiers(object.get("textures")), size(object.get("texture_size")),
                    size(object.get("texture_aspect")), model(object.get("model"), models)));
            }
        }
        if (json.has("layers")) {
            // shorthand: one layout, its textures and model written straight into the look
            layouts.add(new Layout(identifiers(json.get("textures")), size(json.get("texture_size")),
                size(json.get("texture_aspect")), parseModel(json)));
        }
        return new Look(icon, layouts);
    }

    private static Model model(JsonElement element, Map<String, Model> models) {
        if (element.isJsonObject()) return parseModel(element.getAsJsonObject());
        Model model = models.get(element.getAsString());
        if (model == null) throw new IllegalArgumentException("unknown model " + element.getAsString());
        return model;
    }

    /** "size" (the texture size the uvs are for, default 64x64), optional "canvas" and "rotation", and "layers". */
    private static Model parseModel(JsonObject json) {
        int[] size = json.has("size") ? size(json.get("size")) : new int[] {64, 64};
        List<Layer> layers = new ArrayList<>();
        float width = 0, height = 0;
        for (JsonElement element : json.getAsJsonArray("layers")) {
            JsonObject layer = element.getAsJsonObject();
            JsonArray uv = layer.getAsJsonArray("uv");
            JsonArray at = layer.has("at") ? layer.getAsJsonArray("at") : null;
            float x = at == null ? 0 : at.get(0).getAsFloat(), y = at == null ? 0 : at.get(1).getAsFloat();
            int w = uv.get(2).getAsInt(), h = uv.get(3).getAsInt();
            JsonArray dimensions = layer.getAsJsonArray("display_size");
            LayerTransform display = new LayerTransform(
                dimensions == null ? w : dimensions.get(0).getAsFloat(),
                dimensions == null ? h : dimensions.get(1).getAsFloat(),
                layer.has("rotation") ? layer.get("rotation").getAsFloat() : 0,
                layer.has("shade") ? layer.get("shade").getAsFloat() : 1);
            List<Identifier> texture = layer.has("texture") ? identifiers(layer.get("texture")) : null;
            layers.add(new Layer(uv.get(0).getAsFloat(), uv.get(1).getAsFloat(), w, h, x, y,
                layer.has("mirror") && layer.get("mirror").getAsBoolean(), texture, tint(layer.get("tint")), display));
            width = Math.max(width, x + display.width() - display.insetX());
            height = Math.max(height, y + display.height() - display.insetY());
        }
        if (layers.isEmpty()) throw new IllegalArgumentException("model without layers");
        if (json.has("canvas")) {
            JsonArray canvas = json.getAsJsonArray("canvas");
            width = canvas.get(0).getAsFloat();
            height = canvas.get(1).getAsFloat();
        }
        float rotation = json.has("rotation") ? json.get("rotation").getAsFloat() : 0F;
        if (size[0] <= 0 || size[1] <= 0 || !(width > 0 && height > 0)) throw new IllegalArgumentException("Invalid model size");
        return new Model(size[0], size[1], width, height, rotation, layers);
    }

    /** "RRGGBB" or "AARRGGBB" hex string, or a number; white (no tint) when absent. */
    private static int tint(JsonElement element) {
        if (element == null) return 0xFFFFFFFF;
        if (element.getAsJsonPrimitive().isNumber()) return 0xFF000000 | element.getAsInt();
        String hex = element.getAsString().replace("#", "");
        int value = (int) Long.parseLong(hex, 16);
        return hex.length() > 6 ? value : 0xFF000000 | value;
    }

    private static int[] size(JsonElement element) {
        if (element == null) return null;
        JsonArray array = element.getAsJsonArray();
        return new int[] {array.get(0).getAsInt(), array.get(1).getAsInt()};
    }

    private static List<Identifier> identifiers(JsonElement element) {
        List<Identifier> result = new ArrayList<>();
        if (element == null) return result;
        if (element.isJsonPrimitive()) {
            Identifier parsed = Identifier.tryParse(element.getAsString());
            if (parsed != null) result.add(parsed);
            return result;
        }
        for (JsonElement item : element.getAsJsonArray()) {
            Identifier parsed = Identifier.tryParse(item.getAsString());
            if (parsed != null) result.add(parsed);
        }
        return result;
    }

    /** entity.minecraft.zombie for "zombie", entity.mymod.fox for "mymod:fox". */
    private static String defaultName(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? "entity.minecraft." + id : "entity." + id.substring(0, colon) + "." + id.substring(colon + 1);
    }

    private static int[] pngSize(Resource resource) {
        try (DataInputStream in = new DataInputStream(resource.open())) {
            if (in.readLong() != 0x89504E470D0A1A0AL) return null; // PNG signature
            if (in.readInt() != 13 || in.readInt() != 0x49484452) return null; // IHDR
            int width = in.readInt(), height = in.readInt();
            return width > 0 && height > 0 ? new int[] {width, height} : null;
        } catch (Exception e) {
            return null;
        }
    }
}
