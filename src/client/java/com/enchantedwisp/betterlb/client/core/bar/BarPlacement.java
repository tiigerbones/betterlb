package com.enchantedwisp.betterlb.client.core.bar;

import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig.Anchor;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig.Style;

public record BarPlacement(Anchor anchor, int x, int y, Style style) {
    public static final int COMPASS_HEIGHT = 12;
    public static final int COMPACT_HEIGHT = 5;

    public static BarPlacement of(BetterLocatorBarClientConfig config) {
        return new BarPlacement(config.barAnchor, config.barX, config.barY, config.barStyle);
    }

    public void applyTo(BetterLocatorBarClientConfig config) {
        config.barAnchor = anchor;
        config.barX = x;
        config.barY = y;
    }

    public boolean compact() {
        return anchor == Anchor.VANILLA || style == Style.COMPACT;
    }

    public record Bounds(int left, int top, int width, int height) {
        public int center() {
            return left + width / 2;
        }
    }

    public Bounds bounds(int screenWidth, int screenHeight, int barWidth, int markerRadius) {
        int width = Math.min(barWidth, screenWidth);
        int height = compact() ? COMPACT_HEIGHT : COMPASS_HEIGHT;
        int left = Math.clamp(screenWidth / 2 + x - width / 2, 0, screenWidth - width);
        int top = anchor == Anchor.TOP ? y : screenHeight - y;
        // Compact heads and arrows extend beyond the five-pixel strip on both sides.
        int margin = compact() ? Math.max(0, markerRadius - height / 2) : 0;
        int maxTop = Math.max(0, screenHeight - height);
        margin = Math.min(margin, maxTop / 2);
        return new Bounds(left, Math.clamp(top, margin, maxTop - margin), width, height);
    }
}
