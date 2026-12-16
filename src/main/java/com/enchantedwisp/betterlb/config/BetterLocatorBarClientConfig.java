package com.enchantedwisp.betterlb.config;

import java.util.Objects;

public final class BetterLocatorBarClientConfig implements ConfigIO.Settings {
    public enum Anchor {
        TOP(3),
        BOTTOM(61),
        VANILLA(29);

        public final int defaultY;

        Anchor(int defaultY) {
            this.defaultY = defaultY;
        }
    }

    public enum Style {
        COMPASS,
        COMPACT
    }

    public enum IconSize {
        SMALL(6),
        MEDIUM(8),
        LARGE(12);

        public final int pixels;

        IconSize(int pixels) {
            this.pixels = pixels;
        }
    }

    @Comment("Show the locator bar. Turn it off to hide the bar completely, for example when a modpack includes this mod. Default: true")
    public boolean enabled = true;

    @Comment("Style for TOP and BOTTOM: COMPASS with directions or COMPACT with markers on a thin bar. Default: COMPASS")
    public Style barStyle = Style.COMPASS;
    @Comment("Position: TOP, BOTTOM above the survival HUD or VANILLA in the XP slot. Only VANILLA hides when empty and always uses Compact. Default: TOP")
    public Anchor barAnchor = Anchor.TOP;
    @Comment("Horizontal position of the bar's centre, in GUI pixels from the middle of the screen, negative = left (-4000-4000). Default: 0")
    public int barX = 0;
    @Comment("Distance from the selected screen edge in GUI pixels (0-4000). Defaults to 3 for TOP and 61 for BOTTOM. VANILLA ignores offsets.")
    public int barY = Anchor.TOP.defaultY;

    @Comment("Bar width in pixels (80-400). Default: 182")
    public int barWidth = 182;
    @Comment("Degrees of view the bar covers. Vanilla uses 120 (40-360). Default: 120")
    public int fieldOfView = 120;
    @Comment("Opacity of the bar background, 0 is invisible and 1 is as the texture is drawn (0-1). Default: 1.0")
    public float backgroundOpacity = 0.5F;
    @Comment("Show compass directions (N, NE, E, ...) on the bar. Default: true")
    public boolean showCardinals = true;
    @Comment("Show your heading (direction and degrees) under the bar when no marker is in focus. Default: false")
    public boolean showHeading = false;
    @Comment("Show the name and distance of the marker closest to where you look. Default: true")
    public boolean showLabels = true;
    @Comment("Show small arrows on markers at least 4 blocks above or below you. Default: true")
    public boolean showElevationArrows = true;
    @Comment("Size of player faces and mob heads on the bar: SMALL (6 px), MEDIUM (8 px) or LARGE (12 px). Default: MEDIUM")
    public IconSize headSize = IconSize.MEDIUM;
    @Comment("Size of waypoint icons on the bar, Xaero's Minimap markers included: SMALL, MEDIUM or LARGE. Default: MEDIUM")
    public IconSize waypointIconSize = IconSize.MEDIUM;
    @Comment("Draw coloured dots smaller the farther away they are, like vanilla's locator bar (full size under 128 blocks, smallest from 332). Off: waypoints use the big dot, everything else the next size. Default: true")
    public boolean dotsShrinkWithDistance = true;
    @Comment("Mob heads fade the farther away they are, down to 30% at the edge of their range, so nearer mobs stand out. Default: true")
    public boolean headsFadeWithDistance = true;

    @Comment("Show other players on the bar. Default: true")
    public boolean showPlayers = true;
    @Comment("Draw player faces instead of coloured dots. Default: true")
    public boolean playerHeads = true;
    @Comment("Player range in blocks, including players beyond render distance. 0 means no limit (0-1024). Default: 0")
    public int playerRange = 0;

    @Comment("Show your own tamed animals on the bar. Default: true")
    public boolean showTamed = true;
    @Comment("Tamed animal range in blocks (0-256). Default: 64")
    public int tamedRange = 64;
    @Comment("Draw tamed animals as their mob head instead of a coloured dot. Mobs without a head stay a dot. Default: true")
    public boolean tamedHeads = true;
    @Comment("Show hostile mobs on the bar. Default: false")
    public boolean showHostile = false;
    @Comment("Hostile mob range in blocks (0-256). Default: 24")
    public int hostileRange = 24;
    @Comment("Draw hostile mobs as their mob head instead of a coloured dot. Mobs without a head stay a dot. Default: false")
    public boolean hostileHeads = false;
    @Comment("Show passive mobs (animals, villagers, golems, fish...) on the bar. Your own tamed animals stay in their own group. Default: false")
    public boolean showPassive = false;
    @Comment("Passive mob range in blocks (0-256). Default: 24")
    public int passiveRange = 24;
    @Comment("Draw passive mobs as their mob head instead of a coloured dot. Mobs without a head stay a dot. Default: true")
    public boolean passiveHeads = true;

    @Comment("Show waypoints on the bar. Default: false")
    public boolean waypointsEnabled = false;
    @Comment("Use Better Locator Bar waypoints. Turn off to use Xaero's Minimap waypoints when installed. Default: true")
    public boolean preferOwnWaypoints = true;
    @Comment("Waypoint range in blocks, 0 means unlimited (0-10000). Default: 0")
    public int waypointRange = 0;
    @Comment("Create a Latest Death skull waypoint when you die and keep previous markers as Old Death. Default: true")
    public boolean deathWaypoint = true;
    @Comment("Remove the enabled Latest Death waypoint within 3 blocks in the same dimension. Default: false")
    public boolean removeDeathWaypointOnArrival = false;

    public void setPosition(Anchor position) {
        barAnchor = position;
        barX = 0;
        barY = position.defaultY;
    }

    @Override
    public void sanitize() {
        BetterLocatorBarClientConfig defaults = new BetterLocatorBarClientConfig();
        barStyle = Objects.requireNonNullElse(barStyle, defaults.barStyle);
        barAnchor = Objects.requireNonNullElse(barAnchor, defaults.barAnchor);
        headSize = Objects.requireNonNullElse(headSize, defaults.headSize);
        waypointIconSize = Objects.requireNonNullElse(waypointIconSize, defaults.waypointIconSize);

        barX = Math.clamp(barX, -4000, 4000);
        barY = Math.clamp(barY, barAnchor == Anchor.BOTTOM ? Anchor.BOTTOM.defaultY : 0, 4000);
        if (barAnchor == Anchor.VANILLA) setPosition(Anchor.VANILLA);
        barWidth = Math.clamp(barWidth, 80, 400);
        fieldOfView = Math.clamp(fieldOfView, 40, 360);
        backgroundOpacity = Float.isFinite(backgroundOpacity)
            ? Math.clamp(backgroundOpacity, 0.0F, 1.0F) : defaults.backgroundOpacity;
        playerRange = Math.clamp(playerRange, 0, 1024);
        tamedRange = Math.clamp(tamedRange, 0, 256);
        hostileRange = Math.clamp(hostileRange, 0, 256);
        passiveRange = Math.clamp(passiveRange, 0, 256);
        waypointRange = Math.clamp(waypointRange, 0, 10000);
    }
}
