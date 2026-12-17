package com.enchantedwisp.betterlb.client.core.waypoint.icon;

//? if <1.21.11 {
/*import com.enchantedwisp.betterlb.client.core.bar.LegacyHud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapDecoration;

import java.util.HashMap;
import java.util.Map;

// Keep the same saved icon IDs as newer versions while drawing from the 1.20.1 map sheet.
public final class LegacyMapIcons {
    private static final Identifier SHEET = Identifier.withDefaultNamespace("textures/map/map_icons.png");
    private static final Map<Byte, Identifier> TARGETS = new HashMap<>();
    private static final Map<Identifier, Integer> CELLS = new HashMap<>();
    private static final Map<Identifier, Integer> ACTIVE_CELLS = new HashMap<>();

    static {
        for (MapDecoration.Type type : MapDecoration.Type.values()) {
            String name = switch (type) {
                case PLAYER -> "player";
                case FRAME -> "frame";
                case RED_MARKER -> "red_marker";
                case BLUE_MARKER -> "blue_marker";
                case TARGET_X -> "target_x";
                case TARGET_POINT -> "target_point";
                case PLAYER_OFF_MAP -> "player_off_map";
                case PLAYER_OFF_LIMITS -> "player_off_limits";
                case MANSION -> "woodland_mansion";
                case MONUMENT -> "ocean_monument";
                case BANNER_WHITE -> "white_banner";
                case BANNER_ORANGE -> "orange_banner";
                case BANNER_MAGENTA -> "magenta_banner";
                case BANNER_LIGHT_BLUE -> "light_blue_banner";
                case BANNER_YELLOW -> "yellow_banner";
                case BANNER_LIME -> "lime_banner";
                case BANNER_PINK -> "pink_banner";
                case BANNER_GRAY -> "gray_banner";
                case BANNER_LIGHT_GRAY -> "light_gray_banner";
                case BANNER_CYAN -> "cyan_banner";
                case BANNER_PURPLE -> "purple_banner";
                case BANNER_BLUE -> "blue_banner";
                case BANNER_BROWN -> "brown_banner";
                case BANNER_GREEN -> "green_banner";
                case BANNER_RED -> "red_banner";
                case BANNER_BLACK -> "black_banner";
                case RED_X -> "red_x";
                default -> null;
            };
            if (name == null) continue;
            Identifier sprite = Identifier.withDefaultNamespace(name);
            CELLS.put(sprite, Byte.toUnsignedInt(type.getIcon()));
            switch (type) {
                case PLAYER, FRAME, PLAYER_OFF_MAP, PLAYER_OFF_LIMITS -> { }
                default -> TARGETS.put(type.getIcon(), sprite);
            }
        }
    }

    private LegacyMapIcons() {}

    public static Identifier target(byte icon) {
        return TARGETS.get(icon);
    }

    static void addToPicker(Map<String, Identifier> sprites, String prefix) {
        // Individual decoration PNGs supplied by a pack take priority over the sheet.
        ACTIVE_CELLS.clear();
        CELLS.forEach((sprite, cell) -> {
            if (sprites.putIfAbsent(prefix + sprite, sprite) == null) ACTIVE_CELLS.put(sprite, cell);
        });
    }

    static boolean draw(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int size) {
        Integer cell = ACTIVE_CELLS.get(sprite);
        if (cell == null) return false;
        LegacyHud.blitCell(graphics, SHEET, x, y, size, size, cell, 16, 16, 0xFFFFFFFF);
        return true;
    }
}
*///?}
