package com.enchantedwisp.betterlb.client.core.bar;

import com.enchantedwisp.betterlb.client.BetterLocatorBarClient;
import com.enchantedwisp.betterlb.client.BetterLocatorBarClientSettings;
import com.enchantedwisp.betterlb.client.core.tracking.PlayerTracker;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.RenderPipelines;
*///?}

public final class BarRenderer {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("better-lb", "locator_bar");
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("hud/locator_bar_background");
    private static final Identifier PLAYER_DOT = Identifier.withDefaultNamespace("hud/locator_bar_dot/default_0");
    private static final int DOT_SIZE = 9;
    private static final String[] DIRECTIONS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static final int HEIGHT = 12;
    private static final float DIRECTION_SCALE = 0.7F;
    private static final int VANILLA_HEIGHT = 5;
    private static final int ACCENT = 0xFFFFD24A;

    private BarRenderer() {}

    //? if >=26.4 {
    public static void render(GuiGraphicsExtractor graphics) {
        var delta = Minecraft.getInstance().getDeltaTracker();
    //?} else {
    /*public static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
    *///?}
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.gui.hud.isHidden()) return;
        BetterLocatorBarClientConfig config = BetterLocatorBarClientSettings.effective();
        if (!config.enabled || !BetterLocatorBarClient.canShowBar()) return;
        if (config.barStyle != BetterLocatorBarClientConfig.Style.COMPASS) return;

        int width = Math.min(config.barWidth, graphics.guiWidth());
        int left = Math.clamp(graphics.guiWidth() / 2 + config.barX - width / 2, 0, graphics.guiWidth() - width);
        int center = left + width / 2;
        int y = config.barAnchor == BetterLocatorBarClientConfig.Anchor.TOP
            ? config.barY : graphics.guiHeight() - config.barY;
        int top = Math.clamp(y, 0, Math.max(0, graphics.guiHeight() - HEIGHT));
        int tint = (Math.round(config.backgroundOpacity * 255) << 24) | 0x00FFFFFF;
        drawBackground(graphics, left, top, width, tint);

        // Minecraft yaw is zero facing south. Compass bearings start at north.
        float partialTick = delta.getGameTimeDeltaPartialTick(true);
        float yaw = client.player.getViewYRot(partialTick);
        double heading = Mth.wrapDegrees((double) yaw) + 180.0;
        drawScale(graphics, client.font, config, center, top, width, heading);
        graphics.fill(center, top, center + 1, top + 2, ACCENT);
        graphics.fill(center, top + HEIGHT - 2, center + 1, top + HEIGHT, ACCENT);

        var players = PlayerTracker.collect(client, config, partialTick, yaw);
        // Keep the heading stationary as players enter and leave the field of view.
        int markerHeight = config.showPlayers ? DOT_SIZE + 2 : 0;
        int contentHeight = markerHeight + (config.showHeading ? client.font.lineHeight + 2 : 0);
        boolean above = top + HEIGHT + contentHeight > graphics.guiHeight();
        int dotY = above ? top - DOT_SIZE - 2 : top + HEIGHT + 2;
        for (PlayerTracker.Marker player : players) {
            int x = center + (int) Math.round(player.relativeYaw() * width / config.fieldOfView);
            int dotX = Math.clamp(x - DOT_SIZE / 2, left, left + Math.max(0, width - DOT_SIZE));
            drawSprite(graphics, PLAYER_DOT, dotX, dotY, DOT_SIZE, DOT_SIZE, player.color());
        }

        if (config.showHeading) {
            String direction = DIRECTIONS[(int) Math.round(heading / 45) % DIRECTIONS.length];
            String text = direction + " " + Math.round(heading) % 360 + "°";
            int labelY = above ? top - contentHeight : top + HEIGHT + markerHeight + 2;
            graphics.centeredText(client.font, text, center, labelY, 0xFFFFFFFF);
        }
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
    }

    private static void drawSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int color) {
        //? if >=26.4 {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height, color);
        //?} else {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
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
                    graphics.pose().translate(x, y);
                    graphics.pose().scale(DIRECTION_SCALE, DIRECTION_SCALE);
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
