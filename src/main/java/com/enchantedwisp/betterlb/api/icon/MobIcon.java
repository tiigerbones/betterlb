package com.enchantedwisp.betterlb.api.icon;

import com.google.gson.JsonObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class MobIcon extends MobIconLook {
    private final String id;
    private String name;
    private MobIconLook baby;
    private final Map<String, Variant> variants = new LinkedHashMap<>();

    private record Variant(MobIconLook adult, MobIconLook baby) {}

    MobIcon(String id) {
        this.id = id;
    }

    /** Sets the translation key of the name shown in the icon picker. Defaults to {@code entity.<namespace>.<path>}. */
    public MobIcon name(String translationKey) {
        this.name = translationKey;
        return this;
    }

    @Override
    public MobIcon icon(String icon) {
        super.icon(icon);
        return this;
    }

    @Override
    public MobIcon textures(String... textures) {
        super.textures(textures);
        return this;
    }

    @Override
    public MobIcon size(int width, int height) {
        super.size(width, height);
        return this;
    }

    @Override
    public MobIcon sideView() {
        super.sideView();
        return this;
    }

    @Override
    public MobIcon leftSideView() {
        super.leftSideView();
        return this;
    }

    @Override
    public MobIcon topView() {
        super.topView();
        return this;
    }

    @Override
    public MobIcon rotate(float degrees) {
        super.rotate(degrees);
        return this;
    }

    @Override
    public MobIcon offset(float x, float y, float z) {
        super.offset(x, y, z);
        return this;
    }

    @Override
    public MobIcon cube(int u, int v, float x, float y, float z, int width, int height, int depth) {
        super.cube(u, v, x, y, z, width, height, depth);
        return this;
    }

    @Override
    public MobIcon mirroredCube(int u, int v, float x, float y, float z, int width, int height, int depth) {
        super.mirroredCube(u, v, x, y, z, width, height, depth);
        return this;
    }

    @Override
    public MobIcon overlayCube(String texture, Integer tint, int u, int v, float x, float y, float z,
                               int width, int height, int depth) {
        super.overlayCube(texture, tint, u, v, x, y, z, width, height, depth);
        return this;
    }

    @Override
    public MobIcon layer(float u, float v, int width, int height, float x, float y) {
        super.layer(u, v, width, height, x, y);
        return this;
    }

    @Override
    public MobIcon styleLastLayer(float width, float height, float degrees, float shade) {
        super.styleLastLayer(width, height, degrees, shade);
        return this;
    }

    @Override
    public MobIcon copyShape(MobIconLook other) {
        super.copyShape(other);
        return this;
    }

    /** Configures the look used for babies of this entity. */
    public MobIcon baby(Consumer<MobIconLook> look) {
        if (baby == null) baby = new MobIconLook();
        look.accept(baby);
        return this;
    }

    /**
     * Adds a variant that reuses the adult's cubes on another texture. Must be called after the adult's cubes.
     *
     * @param key     the variant key used by the entity
     * @param texture the variant's entity texture
     */
    public MobIcon variant(String key, String texture) {
        return variant(key, look -> look.textures(texture).copyShape(this));
    }

    /** Adds a variant with its own look. {@link MobIconLook#copyShape} reuses the adult's cubes. */
    public MobIcon variant(String key, Consumer<MobIconLook> look) {
        MobIconLook adult = new MobIconLook();
        look.accept(adult);
        Variant old = variants.get(key);
        variants.put(key, new Variant(adult, old == null ? null : old.baby()));
        return this;
    }

    /** Configures the baby look of a variant. */
    public MobIcon variantBaby(String key, Consumer<MobIconLook> look) {
        MobIconLook babyLook = new MobIconLook();
        look.accept(babyLook);
        Variant old = variants.get(key);
        variants.put(key, new Variant(old == null ? new MobIconLook() : old.adult(), babyLook));
        return this;
    }

    JsonObject toEntryJson() {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        if (name != null) json.addProperty("name", name);
        toJson().entrySet().forEach(e -> json.add(e.getKey(), e.getValue()));
        if (baby != null) json.add("baby", baby.toJson());
        if (!variants.isEmpty()) {
            JsonObject out = new JsonObject();
            variants.forEach((key, variant) -> {
                JsonObject look = variant.adult().toJson();
                if (variant.baby() != null) look.add("baby", variant.baby().toJson());
                out.add(key, look);
            });
            json.add("variants", out);
        }
        return json;
    }
}
