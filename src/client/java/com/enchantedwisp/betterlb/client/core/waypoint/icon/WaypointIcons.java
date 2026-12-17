package com.enchantedwisp.betterlb.client.core.waypoint.icon;

import com.enchantedwisp.betterlb.client.core.bar.GuiTransform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//? if >=1.21.11 {
import net.minecraft.data.AtlasIds;
import net.minecraft.world.entity.player.PlayerSkin;
//?} else {
/*import com.enchantedwisp.betterlb.client.core.bar.LegacyHud;
*///?}
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=1.21.11 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class WaypointIcons {
    public static final String PLAYER = "player:";
    private static final String MAP = "map:";
    private static final String FOLDER = "textures/gui/waypoint_icons";
    private static final String MAP_FOLDER = "textures/map/decorations";
    private static Map<String, Identifier> textures;
    private static Map<String, Identifier> mapSprites;
    private static int revision;

    private WaypointIcons() {}

    public static void reload() {
        textures = null;
        mapSprites = null;
        MobHeads.reload();
        revision++;
    }

    public static int revision() {
        return revision;
    }

    private static Map<String, Identifier> textures() {
        if (textures == null) {
            var found = new TreeMap<String, Identifier>();
            var resources = Minecraft.getInstance().getResourceManager();
            for (var id : resources.listResources(FOLDER, path -> path.getPath().endsWith(".png")).keySet()) {
                String path = id.getPath();
                String name = path.substring(FOLDER.length() + 1, path.length() - 4);
                if (!name.isEmpty()) found.put("icon:" + id.getNamespace() + ":" + name, id);
            }
            textures = found;
        }
        return textures;
    }

    public static List<String> available() {
        return List.copyOf(textures().keySet());
    }

    private static Map<String, Identifier> mapSprites() {
        if (mapSprites == null) {
            var found = new TreeMap<String, Identifier>();
            var resources = Minecraft.getInstance().getResourceManager();
            for (var id : resources.listResources(MAP_FOLDER, path -> path.getPath().endsWith(".png")).keySet()) {
                String path = id.getPath();
                String name = path.substring(MAP_FOLDER.length() + 1, path.length() - 4);
                if (name.isEmpty()) continue;
                Identifier sprite = id.withPath(name);
                found.put(MAP + sprite, sprite);
            }
            //? if <1.21.11 {
            /*LegacyMapIcons.addToPicker(found, MAP);
            *///?}
            mapSprites = found;
        }
        return mapSprites;
    }

    public static List<String> availableMaps() {
        return List.copyOf(mapSprites().keySet());
    }

    public static boolean isMap(String icon) {
        return icon != null && icon.startsWith(MAP);
    }

    public static Identifier mapSprite(String icon) {
        return isMap(icon) ? mapSprites().get(icon) : null;
    }

    public static boolean isPlayer(String icon) {
        return icon != null && icon.startsWith(PLAYER) && icon.length() > PLAYER.length();
    }

    //? if >=1.21.11 {
    public static PlayerSkin playerSkin(String icon) {
    //?} else {
    /*public static Identifier playerSkin(String icon) {
    *///?}
        if (!isPlayer(icon)) return null;
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            String name = icon.substring(PLAYER.length());
            for (var info : connection.getOnlinePlayers()) {
                if (name.equalsIgnoreCase(info.getProfile().name())) return info.getSkin();
            }
        }
        return DefaultPlayerSkin.getDefaultSkin();
    }

    public static Component label(String icon) {
        if (icon == null || icon.isEmpty()) return Component.translatable("waypoint_icon.betterlb.dot");
        if (isPlayer(icon)) return Component.translatable("waypoint_icon.betterlb.player", icon.substring(PLAYER.length()));
        if (isMap(icon)) {
            Identifier sprite = mapSprite(icon);
            if (sprite == null) return Component.translatable("screen.betterlb.icons.missing", icon);
            String name = sprite.getPath().replace('_', ' ').replace('/', ' ');
            String fallback = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            return Component.translatableWithFallback("waypoint_icon." + sprite.getNamespace() + ".map." + sprite.getPath(), fallback);
        }
        String mobName = MobHeads.nameKey(icon);
        if (mobName != null) return Component.translatableWithFallback(mobName, icon.substring("mob:".length()));
        var id = textures().get(icon);
        if (id == null) return Component.translatable("screen.betterlb.icons.missing", icon);
        String path = id.getPath();
        String name = path.substring(FOLDER.length() + 1, path.length() - 4);
        String fallback = Character.toUpperCase(name.charAt(0)) + name.substring(1).replace('_', ' ');
        return Component.translatableWithFallback("waypoint_icon." + id.getNamespace() + "." + name, fallback);
    }

    public static void drawSymbol(GuiGraphicsExtractor graphics, String symbol, int color, int x, int y, int size) {
        var font = Minecraft.getInstance().font;
        int width = font.width(symbol);
        float scale = (float) size / Math.max(font.lineHeight, width + 1);
        graphics.fill(x, y, x + size, y + size, 0xAA000000 | (color & 0xFFFFFF));
        graphics.pose().pushMatrix();
        try {
            GuiTransform.apply(graphics, x + (size - (width - 1) * scale) / 2F,
                y + (size - (font.lineHeight - 2) * scale) / 2F, scale, scale);
            graphics.text(font, symbol, 0, 0, 0xFFFFFFFF, false);
        } finally {
            graphics.pose().popMatrix();
        }
    }

    public static void drawPreview(GuiGraphicsExtractor graphics, String icon, int color, int x, int y) {
        var skin = playerSkin(icon);
        if (skin != null) {
            PlayerFaceExtractor.extractRenderState(graphics, skin, x, y, 16);
        } else if (!drawTexture(graphics, icon, x, y, 16)) {
            graphics.fill(x + 3, y + 4, x + 12, y + 13, 0xFF000000 | color);
        }
    }

    public static boolean drawTexture(GuiGraphicsExtractor graphics, String icon, int x, int y, int size) {
        if (icon == null || icon.isEmpty()) return false;
        if (isMap(icon)) {
            Identifier sprite = mapSprite(icon);
            if (sprite == null) return false;
            drawMapSprite(graphics, sprite, x, y, size);
            return true;
        }
        var texture = icon.startsWith("mob:") ? MobHeads.textureFor(icon) : textures().get(icon);
        if (texture == null) return false;
        drawImage(graphics, texture, x, y, size, 255);
        return true;
    }

    public static void drawMapSprite(GuiGraphicsExtractor graphics, Identifier id, int x, int y, int size) {
        //? if >=1.21.11 {
        var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.MAP_DECORATIONS);
        var sprite = atlas.getSprite(id);
        //? if >=26.4 {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, size, size);
        //?} else {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, size, size);
        *///?}
        //?} else {
        /*mapSprites();
        if (!LegacyMapIcons.draw(graphics, id, x, y, size)) {
            drawImage(graphics, id.withPath(MAP_FOLDER + "/" + id.getPath() + ".png"), x, y, size, 255);
        }
        *///?}
    }

    public static void drawImage(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int size, int alpha) {
        drawTinted(graphics, texture, x, y, size, (alpha << 24) | 0x00FFFFFF);
    }

    static void drawTinted(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int size, int tint) {
        //? if >=26.4 {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, size, size, 16, 16, 16, 16, tint);
        //?} else if >=1.21.11 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, size, size, 16, 16, 16, 16, tint);
        *///?} else {
        /*LegacyHud.blit(graphics, texture, x, y, size, size, 0, 1, tint);
        *///?}
    }
}
