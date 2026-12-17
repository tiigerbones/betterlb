package com.enchantedwisp.betterlb.client.core.waypoint.icon;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.MobHeads.Model;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.MobHeads.PlannedLayer;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.server.packs.resources.ResourceManager;
//?} else {
/*import net.minecraft.client.renderer.texture.DynamicTexture;
*///?}
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Client-only, in-memory portraits. The source PNGs are needed only while composing one appearance. */
final class MobPortraits {
    private static final List<Identifier> REGISTERED = new ArrayList<>();

    private record SourceLayer(PlannedLayer plan, NativeImage image) {}

    private MobPortraits() {}

    static void releaseAll() {
        var manager = Minecraft.getInstance().getTextureManager();
        for (Identifier id : REGISTERED) manager.release(id);
        REGISTERED.clear();
    }

    static Identifier bake(Model model, List<PlannedLayer> layers) {
        if (layers.isEmpty() || model.canvasWidth() <= 0 || model.canvasHeight() <= 0) return null;
        Map<Identifier, NativeImage> sources = new HashMap<>();
        try {
            // 48 is divisible by every HUD and picker size (6, 8, 12, 16).
            // Leave extra samples for HD packs without allocating full-size entity textures per icon.
            int size = 48;
            SourceLayer[] inputs = new SourceLayer[layers.size()];
            for (int i = 0; i < inputs.length; i++) {
                PlannedLayer layer = layers.get(i);
                Identifier path = layer.texture().texture();
                NativeImage source = sources.get(path);
                if (source == null) {
                    try (InputStream stream = Minecraft.getInstance().getResourceManager().getResourceOrThrow(path).open()) {
                        source = NativeImage.read(stream);
                        sources.put(path, source);
                    }
                }
                inputs[i] = new SourceLayer(layer, source);
                double density = Math.max(layer.texture().textureWidth() / (double) model.textureWidth(),
                    layer.texture().textureHeight() / (double) model.textureHeight());
                size = Math.max(size, 48 * (int) Math.ceil(Math.min(3, density)));
            }

            int[] pixels = new int[size * size];
            double angle = Math.toRadians(model.rotation());
            double cos = Math.cos(angle), sin = Math.sin(angle);
            double width = model.canvasWidth(), height = model.canvasHeight();
            double scale = size / Math.max(width * Math.abs(cos) + height * Math.abs(sin),
                width * Math.abs(sin) + height * Math.abs(cos));

            // Inverse-map the destination pixel centre once, then reuse that point for all layers.
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    double dx = x + 0.5 - size / 2.0, dy = y + 0.5 - size / 2.0;
                    double cx = (dx * cos + dy * sin) / scale + width / 2;
                    double cy = (dy * cos - dx * sin) / scale + height / 2;
                    int color = 0;
                    for (SourceLayer input : inputs) {
                        PlannedLayer part = input.plan();
                        double fx = part.sampler().fractionX(cx, cy);
                        double fy = part.sampler().fractionY(cx, cy);
                        if (!(fx >= 0 && fx < 1 && fy >= 0 && fy < 1)) continue;
                        NativeImage source = input.image();
                        // Mirrored plans already start at the right edge and have a negative width.
                        int u = (int) Math.floor(part.u() + fx * part.uWidth());
                        int v = (int) Math.floor(part.v() + fy * part.vHeight());
                        if (u < 0 || u >= source.getWidth() || v < 0 || v >= source.getHeight()) continue;
                        //? if >=1.21.11 {
                        int sample = source.getPixel(u, v);
                        //?} else {
                        /*int sample = swapRedBlue(source.getPixelRGBA(u, v));
                        *///?}
                        color = over(tint(sample, part.tint()), color);
                    }
                    pixels[y * size + x] = color;
                }
            }
            for (int pixel : pixels) if ((pixel >>> 24) != 0) return register(size, pixels);
            return null;
        } catch (IOException | RuntimeException e) {
            BetterLocatorBarCommon.LOGGER.warn("Could not bake portrait for {}", layers.get(0).texture().texture(), e);
            return null;
        } finally {
            sources.values().forEach(NativeImage::close);
        }
    }

    private static Identifier register(int size, int[] pixels) {
        Identifier id = Identifier.tryParse(BetterLocatorBarCommon.MOD_ID + ":generated/mob_portraits/" + REGISTERED.size());
        var manager = Minecraft.getInstance().getTextureManager();
        //? if >=26.4 {
        // The texture manager can prepare a provider again on reload. Give it a fresh owned image each time.
        manager.registerProvider(id, new TextureProvider2d() {
            @Override
            public TextureContents prepareState(ResourceManager resources, Identifier location) {
                return new TextureContents(image(size, pixels), null);
            }
        });
        //?} else {
        /*NativeImage image = image(size, pixels);
        try {
            //? if >=1.21.11 {
            manager.register(id, new DynamicTexture(id::toString, image));
            //?} else {
            /^manager.register(id, new DynamicTexture(image));
            ^///?}
        } catch (RuntimeException e) {
            image.close();
            throw e;
        }
        *///?}
        REGISTERED.add(id);
        return id;
    }

    private static NativeImage image(int size, int[] pixels) {
        NativeImage result = new NativeImage(size, size, false);
        for (int i = 0; i < pixels.length; i++) {
            //? if >=1.21.11 {
            result.setPixel(i % size, i / size, pixels[i]);
            //?} else {
            /*result.setPixelRGBA(i % size, i / size, swapRedBlue(pixels[i]));
            *///?}
        }
        return result;
    }

    //? if <1.21.11 {
    /*// Legacy NativeImage packs ABGR. Keep all tinting and compositing in ARGB.
    private static int swapRedBlue(int color) {
        return (color & 0xFF00FF00) | ((color & 0xFF) << 16) | ((color >>> 16) & 0xFF);
    }
    *///?}

    private static int tint(int color, int tint) {
        if (tint == -1) return color;
        int a = (color >>> 24) * (tint >>> 24) / 255;
        int r = ((color >>> 16) & 255) * ((tint >>> 16) & 255) / 255;
        int g = ((color >>> 8) & 255) * ((tint >>> 8) & 255) / 255;
        int b = (color & 255) * (tint & 255) / 255;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Straight-alpha source-over. */
    private static int over(int src, int dst) {
        int sa = src >>> 24, da = dst >>> 24;
        if (sa == 0) return dst;
        if (sa == 255 || da == 0) return src;
        int sw = sa * 255, dw = da * (255 - sa), total = sw + dw;
        int r = (((src >>> 16) & 255) * sw + ((dst >>> 16) & 255) * dw) / total;
        int g = (((src >>> 8) & 255) * sw + ((dst >>> 8) & 255) * dw) / total;
        int b = ((src & 255) * sw + (dst & 255) * dw) / total;
        return (((total + 127) / 255) << 24) | (r << 16) | (g << 8) | b;
    }
}
