package com.enchantedwisp.betterlb.client.core.bar;

import com.enchantedwisp.betterlb.client.BetterLocatorBarClient;
import com.enchantedwisp.betterlb.client.BetterLocatorBarClientSettings;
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
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("better-lb", "hud/locator_bar_background_wide");
    private static final String[] DIRECTIONS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static final int HEIGHT = 12;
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
        //? if >=26.4 {
        graphics.blitSprite(GuiPipeline.TEXTURED, BACKGROUND, left, top, width, HEIGHT, tint);
        //?} else {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top, width, HEIGHT, tint);
        *///?}

        // Minecraft yaw is zero facing south. Compass bearings start at north.
        float yaw = client.player.getViewYRot(delta.getGameTimeDeltaPartialTick(true));
        double heading = Mth.wrapDegrees((double) yaw) + 180.0;
        drawScale(graphics, client.font, config, center, top, width, heading);
        graphics.fill(center, top, center + 1, top + 2, ACCENT);
        graphics.fill(center, top + HEIGHT - 2, center + 1, top + HEIGHT, ACCENT);

        if (config.showHeading) {
            String direction = DIRECTIONS[(int) Math.round(heading / 45) % DIRECTIONS.length];
            String text = direction + " " + Math.round(heading) % 360 + "°";
            int labelY = top + HEIGHT + 2;
            if (labelY + client.font.lineHeight > graphics.guiHeight()) labelY = top - client.font.lineHeight - 2;
            graphics.centeredText(client.font, text, center, labelY, 0xFFFFFFFF);
        }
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
                if (Math.abs(x - center) + font.width(label) / 2 > width / 2 - 1) continue;
                int color = bearing == 0 ? 0xFFFF5555 : bearing % 90 == 0 ? 0xFFFFFFFF : 0xFFAAAAAA;
                graphics.centeredText(font, label, x, top + 2, color);
            } else {
                int tickTop = bearing % 45 == 0 ? top + 3 : top + HEIGHT - 5;
                graphics.fill(x, tickTop, x + 1, top + HEIGHT - 2, 0xAAFFFFFF);
            }
        }
    }
}
