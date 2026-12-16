package com.enchantedwisp.betterlb.api.icon;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class MobIconLook {
    private String icon;
    private final List<String> textures = new ArrayList<>();
    private int textureWidth = 64, textureHeight = 64;
    private float offsetX, offsetY, offsetZ;
    private View view = View.FRONT;
    private float rotation;
    private final List<Face> faces = new ArrayList<>();

    private enum View { FRONT, SIDE, LEFT_SIDE, TOP }

    private record Face(float x, float y, float z, int width, int height, float u, float v, boolean mirror,
                List<String> texture, Integer tint, int order, LayerTransform display) {
        Face(float x, float y, float z, int width, int height, float u, float v, boolean mirror,
             List<String> texture, Integer tint, int order) {
            this(x, y, z, width, height, u, v, mirror, texture, tint, order, new LayerTransform(width, height, 0, 1));
        }
    }

    /** Sets a hand-drawn PNG ("mymod:textures/gui/mob_icons/fox.png"), used instead of the built view when present. */
    public MobIconLook icon(String icon) {
        this.icon = icon;
        return this;
    }

    /** Sets the entity textures to build from ("mymod:textures/entity/fox.png"); the first one that exists is used. */
    public MobIconLook textures(String... textures) {
        this.textures.clear();
        this.textures.addAll(Arrays.asList(textures));
        return this;
    }

    /** Sets the texture size declared by the model ({@code LayerDefinition.create(mesh, width, height)}). Default 64x64. */
    public MobIconLook size(int width, int height) {
        this.textureWidth = width;
        this.textureHeight = height;
        return this;
    }

    /**
     * Draws the cubes added after this call from the side: each cube's west face, with the front of the head facing
     * right. Suits long or tilted heads (snouts, beaks). The {@code cube(...)} arguments stay the same.
     */
    public MobIconLook sideView() {
        this.view = View.SIDE;
        return this;
    }

    /** Like {@link #sideView()}, but draws each cube's east face, with the front of the head facing left. */
    public MobIconLook leftSideView() {
        this.view = View.LEFT_SIDE;
        return this;
    }

    /**
     * Draws the cubes added after this call from above: each cube's top face, with the front of the head at the
     * bottom. Suits heads that hang down or are wider than tall (hoglins).
     */
    public MobIconLook topView() {
        this.view = View.TOP;
        return this;
    }

    /** Turns the finished icon clockwise by {@code degrees}, for example to tilt a side view nose-down. */
    public MobIconLook rotate(float degrees) {
        this.rotation = degrees;
        return this;
    }

    /** Sets the {@code PartPose} offset for the cubes added next. Offsets are absolute: include the parent parts' offsets. */
    public MobIconLook offset(float x, float y, float z) {
        this.offsetX = x;
        this.offsetY = y;
        this.offsetZ = z;
        return this;
    }

    /** Adds a cube, as {@code texOffs(u, v).addBox(x, y, z, width, height, depth)}. */
    public MobIconLook cube(int u, int v, float x, float y, float z, int width, int height, int depth) {
        return addCube(u, v, x, y, z, width, height, depth, false, null, null);
    }

    /** Adds a mirrored cube, as {@code texOffs(u, v).mirror().addBox(x, y, z, width, height, depth)}. */
    public MobIconLook mirroredCube(int u, int v, float x, float y, float z, int width, int height, int depth) {
        return addCube(u, v, x, y, z, width, height, depth, true, null, null);
    }

    /**
     * Adds a cube read from another texture, such as an eye, glow or fur layer. It is drawn over earlier cubes at
     * the same depth.
     *
     * @param texture the overlay texture
     * @param tint    an {@code 0xRRGGBB} colour multiplied into the texture, or null
     */
    public MobIconLook overlayCube(String texture, Integer tint, int u, int v, float x, float y, float z,
                                   int width, int height, int depth) {
        return addCube(u, v, x, y, z, width, height, depth, false, List.of(texture), tint);
    }

    /**
     * Adds a flat texture rectangle at canvas position (x, y), in front of everything added so far. For details a
     * cube cannot describe.
     */
    public MobIconLook layer(float u, float v, int width, int height, float x, float y) {
        float nearest = faces.stream().map(Face::z).min(Float::compare).orElse(0F);
        faces.add(new Face(x, y, nearest - 1, width, height, u, v, false, null, null, faces.size()));
        return this;
    }

    /** Resize the last cube face or flat layer from its top left, rotate around its centre and shade RGB (0..1). */
    public MobIconLook styleLastLayer(float width, float height, float degrees, float shade) {
        if (faces.isEmpty()) throw new IllegalStateException("Add a cube or layer before styling it");
        int index = faces.size() - 1;
        Face f = faces.get(index);
        faces.set(index, new Face(f.x(), f.y(), f.z(), f.width(), f.height(), f.u(), f.v(), f.mirror(),
            f.texture(), f.tint(), f.order(), new LayerTransform(width, height, degrees, shade)));
        return this;
    }

    private MobIconLook addCube(int u, int v, float x, float y, float z, int width, int height, int depth,
                                boolean mirror, List<String> texture, Integer tint) {
        switch (view) {
            case SIDE -> {
                // the west face, (u, v + depth) on the texture; seen from -x its right edge is the front (smallest z),
                // so screen x runs from the back of the cube to its front, and depth is the distance along x
                faces.add(new Face(-(offsetZ + z + depth), offsetY + y, offsetX + x, depth, height, u, v + depth, mirror,
                    texture, tint, faces.size()));
                return this;
            }
            case LEFT_SIDE -> {
                // the east face, (u + depth + width, v + depth); seen from +x its left edge is the front
                faces.add(new Face(offsetZ + z, offsetY + y, -(offsetX + x + width), depth, height, u + depth + width,
                    v + depth, mirror, texture, tint, faces.size()));
                return this;
            }
            case TOP -> {
                // the top face, (u + depth, v); its bottom edge is the front, and the highest face is the nearest
                faces.add(new Face(offsetX + x, -(offsetZ + z + depth), offsetY + y, width, depth, u + depth, v, mirror,
                    texture, tint, faces.size()));
                return this;
            }
            default -> {
            }
        }
        // the north face of a box-UV cube starts at (u + depth, v + depth) on the texture
        faces.add(new Face(offsetX + x, offsetY + y, offsetZ + z, width, height, u + depth, v + depth, mirror,
            texture, tint, faces.size()));
        return this;
    }

    /** Copies the texture size and cubes of another look, and its textures when none are set. */
    public MobIconLook copyShape(MobIconLook other) {
        textureWidth = other.textureWidth;
        textureHeight = other.textureHeight;
        offsetX = other.offsetX;
        offsetY = other.offsetY;
        offsetZ = other.offsetZ;
        view = other.view;
        rotation = other.rotation;
        faces.clear();
        faces.addAll(other.faces);
        if (textures.isEmpty()) textures.addAll(other.textures);
        return this;
    }

    private boolean hasLayers() {
        return !faces.isEmpty() && !textures.isEmpty();
    }

    private List<Face> drawOrder() {
        List<Face> sorted = new ArrayList<>(faces);
        sorted.sort(Comparator.comparingDouble((Face f) -> -f.z()).thenComparingInt(Face::order));
        return sorted;
    }

    private float minX() {
        return (float) faces.stream().mapToDouble(f -> f.x() + f.display().insetX()).min().orElse(0);
    }

    private float minY() {
        return (float) faces.stream().mapToDouble(f -> f.y() + f.display().insetY()).min().orElse(0);
    }

    private float canvasWidth() {
        return (float) faces.stream().mapToDouble(f -> f.x() + f.display().width() - f.display().insetX()).max().orElse(0) - minX();
    }

    private float canvasHeight() {
        return (float) faces.stream().mapToDouble(f -> f.y() + f.display().height() - f.display().insetY()).max().orElse(0) - minY();
    }

    /** The look as Better Locator Bar reads it: icon, textures, size, canvas and layers. */
    JsonObject toJson() {
        JsonObject json = new JsonObject();
        if (icon != null) json.addProperty("icon", icon);
        if (!faces.isEmpty() && textures.isEmpty()) throw new IllegalStateException("Missing portrait texture");
        if (!hasLayers()) return json;
        json.add("textures", strings(textures));
        json.add("size", pair(textureWidth, textureHeight));
        json.add("canvas", pair(canvasWidth(), canvasHeight()));
        if (rotation != 0F) json.addProperty("rotation", rotation);
        float minX = minX(), minY = minY();
        JsonArray layers = new JsonArray();
        for (Face face : drawOrder()) {
            JsonObject layer = new JsonObject();
            JsonArray uv = new JsonArray();
            uv.add(face.u());
            uv.add(face.v());
            uv.add(face.width());
            uv.add(face.height());
            layer.add("uv", uv);
            layer.add("at", pair(face.x() - minX, face.y() - minY));
            LayerTransform display = face.display();
            if (display.width() != face.width() || display.height() != face.height())
                layer.add("display_size", pair(display.width(), display.height()));
            if (display.rotation() != 0) layer.addProperty("rotation", display.rotation());
            if (display.shade() != 1) layer.addProperty("shade", display.shade());
            if (face.mirror()) layer.addProperty("mirror", true);
            if (face.texture() != null) layer.add("texture", strings(face.texture()));
            if (face.tint() != null) layer.addProperty("tint", String.format("%06X", face.tint() & 0xFFFFFF));
            layers.add(layer);
        }
        json.add("layers", layers);
        return json;
    }

    private static JsonArray strings(List<String> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        return array;
    }

    private static JsonArray pair(Number a, Number b) {
        JsonArray array = new JsonArray();
        array.add(a);
        array.add(b);
        return array;
    }
}
