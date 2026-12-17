package com.enchantedwisp.betterlb.client.core.bar;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.client.BetterLocatorBarClient;
import com.enchantedwisp.betterlb.client.BetterLocatorBarClientSettings;
import com.enchantedwisp.betterlb.client.core.tracking.EntityTracker;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.MobHeads;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.WaypointIcons;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=1.21.11 {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.RenderPipelines;
*///?}

import java.util.List;

public final class BarRenderer {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "locator_bar");
    private static final Identifier BACKGROUND = sprite("locator_bar_background");
    private static final Identifier[] DOTS = {
        sprite("locator_bar_dot/default_0"),
        sprite("locator_bar_dot/default_1"),
        sprite("locator_bar_dot/default_2"),
        sprite("locator_bar_dot/default_3")
    };
    private static final Identifier ARROW_UP = sprite("locator_bar_arrow_up");
    private static final Identifier ARROW_DOWN = sprite("locator_bar_arrow_down");
    private static final int DOT_SIZE = 9;
    private static final int ARROW_SPACE = 5;
    private static final int BAR_GAP = 1;
    private static final float LABEL_SCALE = 0.8F;
    private static final double FOCUS_DEGREES = 3.0;
    private static final String[] DIRECTIONS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static final int HEIGHT = BarPlacement.COMPASS_HEIGHT;
    private static final float DIRECTION_SCALE = 0.7F;
    private static final int VANILLA_HEIGHT = BarPlacement.COMPACT_HEIGHT;
    private static final int ACCENT = 0xFFFFD24A;
    private static final float ICON_OUTLINE_OPACITY = 0.5F;

    // Keep the background and the markers above the XP level on the same snapshot.
    private static List<EntityTracker.Marker> hotbarMarkers = List.of();

    private BarRenderer() {}

    private static Identifier sprite(String name) {
        //? if >=1.21.11 {
        return Identifier.withDefaultNamespace("hud/" + name);
        //?} else {
        /*return Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "textures/gui/sprites/hud/" + name + ".png");
        *///?}
    }

    private static int iconSize(BetterLocatorBarClientConfig config) {
        boolean heads = (config.showPlayers && config.playerHeads) || (config.showTamed && config.tamedHeads)
            || (config.showHostile && config.hostileHeads) || (config.showPassive && config.passiveHeads);
        int size = heads ? Math.max(DOT_SIZE, config.headSize.pixels + 2) : DOT_SIZE;
        return config.waypointsEnabled ? Math.max(size, config.waypointIconSize.pixels + 2) : size;
    }

    public static boolean prepareHotbar() {
        hotbarMarkers = List.of();
        Minecraft client = Minecraft.getInstance();
        BetterLocatorBarClientConfig config = BetterLocatorBarClientSettings.effective();
        if (config.barAnchor != BetterLocatorBarClientConfig.Anchor.VANILLA || !config.enabled
                || client.player == null || client.level == null || client.gui.hud.isHidden()
                || !BetterLocatorBarClient.canShowBar()) return false;
        //? if <1.21.11 {
        /*if (client.player.jumpableVehicle() != null) return false;
        *///?}

        float partialTick = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        hotbarMarkers = EntityTracker.collect(client, config, partialTick, client.player.getViewYRot(partialTick));
        return !hotbarMarkers.isEmpty();
    }

    public static void renderHotbarBackground(GuiGraphicsExtractor graphics) {
        if (hotbarMarkers.isEmpty()) return;
        var config = BetterLocatorBarClientSettings.effective();
        var bounds = BarPlacement.of(config).bounds(graphics.guiWidth(), graphics.guiHeight(),
            config.barWidth, markerRadius(config));
        //? if >=1.21.11 {
        drawCompactBackground(graphics, bounds, config);
        //?} else {
        /*try (var state = new LegacyHud(graphics)) {
            drawCompactBackground(graphics, bounds, config);
        }
        *///?}
    }

    public static void renderHotbarMarkers(GuiGraphicsExtractor graphics) {
        if (hotbarMarkers.isEmpty()) return;
        var markers = hotbarMarkers;
        hotbarMarkers = List.of();
        //? if >=1.21.11 {
        drawBar(graphics, BetterLocatorBarClientSettings.effective(), markers, 0.0);
        //?} else {
        /*try (var state = new LegacyHud(graphics)) {
            graphics.pose().pushMatrix();
            try {
                // Cover the level's text and shadow even when depth testing is enabled.
                graphics.pose().translate(0, 0, 2);
                drawBar(graphics, BetterLocatorBarClientSettings.effective(), markers, 0.0);
            } finally {
                graphics.pose().popMatrix();
            }
        }
        *///?}
    }

    private static int markerRadius(BetterLocatorBarClientConfig config) {
        return iconSize(config) / 2 + (config.showElevationArrows ? ARROW_SPACE : 0);
    }

    //? if >=26.4 {
    public static void render(GuiGraphicsExtractor graphics) {
        var delta = Minecraft.getInstance().getDeltaTracker();
    //?} else if >=1.21.11 {
    /*public static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
    *///?} else {
    /*public static void render(GuiGraphicsExtractor graphics, float partialTick) {
    *///?}
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.gui.hud.isHidden()) return;
        BetterLocatorBarClientConfig config = BetterLocatorBarClientSettings.effective();
        if (config.barAnchor == BetterLocatorBarClientConfig.Anchor.VANILLA) {
            //? if <1.21.11 {
            /*// Creative skips renderExperienceBar. Survival and adventure use the XP hook.
            if (client.gameMode != null && client.gameMode.getPlayerMode() == net.minecraft.world.level.GameType.CREATIVE
                    && prepareHotbar()) {
                renderHotbarBackground(graphics);
                renderHotbarMarkers(graphics);
            }
            *///?}
            return;
        }
        if (!config.enabled || !BetterLocatorBarClient.canShowBar()) return;
        //? if >=1.21.11 {
        float partialTick = delta.getGameTimeDeltaPartialTick(true);
        //?}
        float yaw = client.player.getViewYRot(partialTick);
        // Minecraft yaw is zero facing south. Compass bearings start at north.
        double heading = Mth.wrapDegrees((double) yaw) + 180.0;
        var markers = EntityTracker.collect(client, config, partialTick, yaw);
        //? if >=1.21.11 {
        drawBar(graphics, config, markers, heading);
        //?} else {
        /*try (var state = new LegacyHud(graphics)) {
            drawBar(graphics, config, markers, heading);
        }
        *///?}
    }

    private static void drawCompactBackground(GuiGraphicsExtractor graphics, BarPlacement.Bounds bounds,
                                              BetterLocatorBarClientConfig config) {
        int tint = (Math.round(config.backgroundOpacity * 255) << 24) | 0x00FFFFFF;
        drawSprite(graphics, BACKGROUND, bounds.left(), bounds.top(), bounds.width(), VANILLA_HEIGHT, tint);
        graphics.fill(bounds.center(), bounds.top() - 1, bounds.center() + 1, bounds.top() + VANILLA_HEIGHT + 1, ACCENT);
    }

    private static void drawBar(GuiGraphicsExtractor graphics, BetterLocatorBarClientConfig config,
                                List<EntityTracker.Marker> markers, double heading) {
        Minecraft client = Minecraft.getInstance();
        var placement = BarPlacement.of(config);
        boolean compact = placement.compact();
        int radius = markerRadius(config);
        var bounds = placement.bounds(graphics.guiWidth(), graphics.guiHeight(), config.barWidth, radius);
        int width = bounds.width();
        int left = bounds.left();
        int center = bounds.center();
        int top = bounds.top();

        if (!compact) {
            int tint = (Math.round(config.backgroundOpacity * 255) << 24) | 0x00FFFFFF;
            drawBackground(graphics, left, top, width, tint);
            drawScale(graphics, client.font, config, center, top, width, heading);
            graphics.fill(center, top, center + 1, top + 2, ACCENT);
            graphics.fill(center, top + HEIGHT - 2, center + 1, top + HEIGHT, ACCENT);
        } else if (placement.anchor() != BetterLocatorBarClientConfig.Anchor.VANILLA) {
            drawCompactBackground(graphics, bounds, config);
        }

        EntityTracker.Marker focused = null;
        if (config.showLabels) {
            double closest = FOCUS_DEGREES;
            // Markers are sorted farthest first, so the nearer one wins a tie.
            for (var marker : markers) {
                double angle = Math.abs(marker.relativeYaw());
                if (angle <= closest) {
                    closest = angle;
                    focused = marker;
                }
            }
        }

        // Reserve both arrow slots so the row stays still when a marker changes height.
        int iconSize = iconSize(config);
        int padding = config.showElevationArrows ? ARROW_SPACE : 0;
        boolean showMarkers = config.showPlayers || config.showTamed || config.showHostile || config.showPassive
            || config.waypointsEnabled;
        int markerHeight = showMarkers ? iconSize + 2 * padding + BAR_GAP : 0;
        int labelHeight = (int) Math.ceil(client.font.lineHeight * LABEL_SCALE);
        int contentHeight = markerHeight + (config.showHeading || config.showLabels ? labelHeight + 2 : 0);
        boolean above = top >= contentHeight && (placement.anchor() == BetterLocatorBarClientConfig.Anchor.BOTTOM
            || top + HEIGHT + contentHeight > graphics.guiHeight());
        int rowTop = above ? top - markerHeight : top + HEIGHT + BAR_GAP;
        int middle = compact ? top + VANILLA_HEIGHT / 2 : rowTop + padding + iconSize / 2;
        int limit = Math.max(0, (width - iconSize) / 2);
        for (var marker : markers) {
            drawMarker(graphics, config, marker, center, middle, width, limit);
        }

        String text = null;
        if (focused != null) {
            text = focused.label();
        } else if (!compact && config.showHeading) {
            String direction = DIRECTIONS[(int) Math.round(heading / 45) % DIRECTIONS.length];
            text = direction + " " + Math.round(heading) % 360 + "°";
        }
        if (text != null) {
            int labelY = above ? top - contentHeight : top + HEIGHT + markerHeight + 2;
            if (placement.anchor() == BetterLocatorBarClientConfig.Anchor.VANILLA) {
                // Keep focused labels above the level, hearts and hunger.
                labelY = graphics.guiHeight() - BetterLocatorBarClientConfig.Anchor.BOTTOM.defaultY - labelHeight;
            } else if (compact) {
                int gap = radius + 2;
                labelY = middle - gap - labelHeight;
                if (labelY < 0) labelY = middle + gap;
            }
            int halfText = (int) Math.ceil(client.font.width(text) * LABEL_SCALE / 2);
            int labelX = Math.clamp(center, halfText, Math.max(halfText, graphics.guiWidth() - halfText));
            graphics.pose().pushMatrix();
            try {
                GuiTransform.apply(graphics, labelX, labelY, LABEL_SCALE, LABEL_SCALE);
                graphics.centeredText(client.font, text, 0, 0, 0xFFFFFFFF);
            } finally {
                graphics.pose().popMatrix();
            }
        }
    }

    private static void drawIconOutline(GuiGraphicsExtractor graphics, int x, int y, int size, int color, int alpha) {
        int outline = (Math.round(ICON_OUTLINE_OPACITY * alpha) << 24) | (color & 0x00FFFFFF);
        graphics.outline(x - 1, y - 1, size + 2, size + 2, outline);
    }

    private static void drawMarker(GuiGraphicsExtractor graphics, BetterLocatorBarClientConfig config,
                                   EntityTracker.Marker marker, int center, int middle, int width, int limit) {
        int offset = (int) Math.round(marker.relativeYaw() * width / config.fieldOfView);
        int x = center + Math.clamp(offset, -limit, limit);
        int top, bottom;
        int waypointSize = config.waypointIconSize.pixels;
        Identifier mapSprite = marker.waypoint() == null ? marker.mapSprite() : WaypointIcons.mapSprite(marker.waypoint().icon);
        var skin = config.playerHeads && marker.info() != null ? marker.info().getSkin() : null;
        if (marker.waypoint() != null) skin = WaypointIcons.playerSkin(marker.waypoint().icon);
        Identifier portrait = marker.waypoint() == null ? marker.portrait() : MobHeads.textureFor(marker.waypoint().icon);
        if (skin != null || portrait != null) {
            int size = marker.waypoint() == null ? config.headSize.pixels : waypointSize;
            int left = x - size / 2;
            int y = middle - size / 2;
            top = y - 1;
            bottom = y + size + 1;
            // Center even-sized faces on the same pixel column as the arrows and dots.
            graphics.pose().pushMatrix();
            try {
                GuiTransform.apply(graphics, 0.5F, 0, 1, 1);
                if (marker.outlined()) drawIconOutline(graphics, left, y, size, marker.color(), marker.alpha());
                if (skin != null) PlayerFaceExtractor.extractRenderState(graphics, skin, left, y, size);
                else WaypointIcons.drawImage(graphics, portrait, left, y, size, marker.alpha());
                if (marker.equipment() != null) marker.equipment().draw(graphics, left, y, size, marker.alpha());
            } finally {
                graphics.pose().popMatrix();
            }
        } else if (mapSprite != null || (marker.waypoint() != null && marker.waypoint().symbol != null)) {
            top = middle - waypointSize / 2;
            bottom = top + waypointSize;
            // Align the even-sized symbol and its background with the 7-pixel arrow.
            graphics.pose().pushMatrix();
            try {
                GuiTransform.apply(graphics, 0.5F, 0, 1, 1);
                int left = x - waypointSize / 2;
                if (mapSprite != null) WaypointIcons.drawMapSprite(graphics, mapSprite, left, top, waypointSize);
                else WaypointIcons.drawSymbol(graphics, marker.waypoint().symbol, marker.color(), left, top, waypointSize);
            } finally {
                graphics.pose().popMatrix();
            }
        } else if (marker.waypoint() != null && WaypointIcons.drawTexture(graphics, marker.waypoint().icon,
                x - waypointSize / 2, middle - waypointSize / 2, waypointSize)) {
            top = middle - waypointSize / 2;
            bottom = top + waypointSize;
        } else {
            int index = config.dotsShrinkWithDistance ? dotIndex(marker.distanceSquared()) : (marker.waypoint() != null ? 0 : 1);
            top = middle - DOT_SIZE / 2;
            bottom = top + DOT_SIZE;
            drawSprite(graphics, DOTS[index], x - DOT_SIZE / 2, top, DOT_SIZE, DOT_SIZE, marker.color());
        }
        if (!config.showElevationArrows) return;
        if (marker.deltaY() >= 4) {
            drawSprite(graphics, ARROW_UP, x - 3, top - ARROW_SPACE, 7, 5, 0xFFFFFFFF);
        } else if (marker.deltaY() <= -4) {
            drawSprite(graphics, ARROW_DOWN, x - 3, bottom, 7, 5, 0xFFFFFFFF);
        }
    }

    private static int dotIndex(double distanceSquared) {
        if (distanceSquared < 128 * 128) return 0;
        if (distanceSquared < 230 * 230) return 1;
        if (distanceSquared < 332 * 332) return 2;
        return 3;
    }

    private static void drawBackground(GuiGraphicsExtractor graphics, int left, int top, int width, int tint) {
        // Vanilla tiles the interior if asked for a taller sprite. Draw at its native
        // height and stretch only the middle row, preserving both shaded edges.
        int edge = VANILLA_HEIGHT / 2;
        drawBand(graphics, left, top, width, 0, edge, 1, tint);
        drawBand(graphics, left, top + edge, width, edge, 1, HEIGHT - 2 * edge, tint);
        drawBand(graphics, left, top + HEIGHT - edge, width, VANILLA_HEIGHT - edge, edge, 1, tint);
    }

    private static void drawBand(GuiGraphicsExtractor graphics, int x, int y, int width,
                                 int sourceY, int rows, int scale, int tint) {
        //? if >=1.21.11 {
        graphics.enableScissor(x, y, x + width, y + rows * scale);
        graphics.pose().pushMatrix();
        try {
            graphics.pose().translate(x, y);
            graphics.pose().scale(1.0F, (float) scale);
            drawSprite(graphics, BACKGROUND, 0, -sourceY, width, VANILLA_HEIGHT, tint);
        } finally {
            graphics.pose().popMatrix();
            graphics.disableScissor();
        }
        //?} else {
        /*LegacyHud.barBand(graphics, BACKGROUND, x, y, width, rows * scale, sourceY, rows, tint);
        *///?}
    }

    private static void drawSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int color) {
        //? if >=26.4 {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height, color);
        //?} else if >=1.21.11 {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
        *///?} else {
        /*if (sprite == BACKGROUND) {
            LegacyHud.barBand(graphics, sprite, x, y, width, height, 0, VANILLA_HEIGHT, color);
        } else if (sprite == ARROW_UP || sprite == ARROW_DOWN) {
            // The two 7x5 frames last ten ticks and four ticks respectively.
            int frame = Minecraft.getInstance().level.getGameTime() % 14 < 10 ? 0 : 1;
            LegacyHud.blit(graphics, sprite, x, y, width, height, frame, 2, color);
        } else {
            LegacyHud.blit(graphics, sprite, x, y, width, height, 0, 1, color);
        }
        *///?}
    }

    private static void drawScale(GuiGraphicsExtractor graphics, Font font, BetterLocatorBarClientConfig config,
                                  int center, int top, int width, double heading) {
        double pixelsPerDegree = (double) width / config.fieldOfView;
        // Keep the four main directions legible on narrow bars with a wide field of view.
        int labelInterval = pixelsPerDegree * 45 < 16 ? 90 : 45;
        for (int bearing = 0; bearing < 360; bearing += 15) {
            double offset = Mth.wrapDegrees(bearing - heading) * pixelsPerDegree;
            int x = center + (int) Math.round(offset);
            if (Math.abs(x - center) > width / 2 - 4) continue;
            if (config.showCardinals && bearing % labelInterval == 0) {
                String label = DIRECTIONS[bearing / 45];
                if (Math.abs(x - center) + font.width(label) * DIRECTION_SCALE / 2 > width / 2 - 1) continue;
                int color = bearing == 0 ? 0xFFFF5555 : bearing % 90 == 0 ? 0xFFFFFFFF : 0xFFAAAAAA;
                float y = top + (HEIGHT - (font.lineHeight - 1) * DIRECTION_SCALE) / 2;
                graphics.pose().pushMatrix();
                try {
                    GuiTransform.apply(graphics, x, y, DIRECTION_SCALE, DIRECTION_SCALE);
                    graphics.centeredText(font, label, 0, 0, color);
                } finally {
                    graphics.pose().popMatrix();
                }
            } else {
                int tickTop = bearing % 45 == 0 ? top + 3 : top + HEIGHT - 5;
                graphics.fill(x, tickTop, x + 1, top + HEIGHT - 2, 0xAAFFFFFF);
            }
        }
    }
}
