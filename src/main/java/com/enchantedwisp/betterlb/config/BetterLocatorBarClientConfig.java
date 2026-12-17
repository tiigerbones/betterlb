package com.enchantedwisp.betterlb.config;

import net.minecraft.resources.Identifier;
//? if <1.20.5 {
/*import net.minecraft.util.Mth;
*///?}
import net.minecraft.world.entity.EntityType;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class BetterLocatorBarClientConfig implements ConfigIO.Settings {
    public enum FilterMode {
        BLACKLIST, WHITELIST;

        public boolean allows(EntityType<?> type, Set<String> entries) {
            boolean listed = !entries.isEmpty() && entries.contains(EntityType.getKey(type).toString());
            return this == WHITELIST ? listed : !listed;
        }
    }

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
    @Comment("Show equipped helmets on nearby player heads. Default: false")
    public boolean playerHelmets = false;
    @Comment("Draw a border around each player head in the player’s dot color. Default: true")
    public boolean playerHeadOutlines = false;
    //? if >=1.21.11 {
    @Comment("Player range in blocks, including players beyond render distance. 0 means no limit (0-1024). Default: 0")
    //?} else {
    /*@Comment("Player range in blocks (0-1024). Tracking beyond view distance requires Better Locator Bar on the server. 0 means no additional distance limit. Default: 0")
    *///?}
    public int playerRange = 0;

    @Comment("Show your own tamed animals on the bar. Default: true")
    public boolean showTamed = true;
    @Comment("Tamed animal range in blocks (0-256). Default: 64")
    public int tamedRange = 64;
    @Comment("Draw tamed animals as their mob head instead of a coloured dot. Mobs without a head stay a dot. Default: true")
    public boolean tamedHeads = true;
    @Comment("Show dyed collars on your cat and wolf heads. Default: false")
    public boolean petCollars = false;
    //? if >=1.21.11 {
    @Comment("Show pet armor, horse armor and happy ghast harnesses on visible portraits. Default: false")
    //?} else {
    /*@Comment("Show equipped horse armor on visible horse portraits. Default: false")
    *///?}
    public boolean petArmor = false;
    @Comment("Draw a green border around your tamed animal heads. Default: true")
    public boolean tamedHeadOutlines = false;
    @Comment("Show hostile mobs on the bar. Default: false")
    public boolean showHostile = false;
    @Comment("BLACKLIST hides listed hostile mobs. WHITELIST shows only listed hostile mobs. Default: BLACKLIST")
    public FilterMode hostileFilterMode = FilterMode.BLACKLIST;
    @Comment("Hostile mob IDs, for example [\"minecraft:creeper\", \"minecraft:zombie\"]. Default: []")
    public Set<String> hostileMobList = new LinkedHashSet<>();
    @Comment("Hostile mob range in blocks (0-256). Default: 24")
    public int hostileRange = 24;
    @Comment("Draw hostile mobs as their mob head instead of a coloured dot. Mobs without a head stay a dot. Default: false")
    public boolean hostileHeads = false;
    @Comment("Draw a red border around hostile mob heads. Default: true")
    public boolean hostileHeadOutlines = false;
    @Comment("Show passive mobs (animals, villagers, golems, fish...) on the bar. Your own tamed animals stay in their own group. Default: false")
    public boolean showPassive = false;
    @Comment("BLACKLIST hides listed passive mobs. WHITELIST shows only listed passive mobs. Default: BLACKLIST")
    public FilterMode passiveFilterMode = FilterMode.BLACKLIST;
    @Comment("Passive mob IDs, for example [\"minecraft:cow\", \"minecraft:pig\"]. Default: []")
    public Set<String> passiveMobList = new LinkedHashSet<>();
    @Comment("Passive mob range in blocks (0-256). Default: 24")
    public int passiveRange = 24;
    @Comment("Draw passive mobs as their mob head instead of a coloured dot. Mobs without a head stay a dot. Default: true")
    public boolean passiveHeads = true;
    @Comment("Draw a yellow border around passive mob heads. Default: true")
    public boolean passiveHeadOutlines = false;

    @Comment("Show waypoints on the bar. Default: true")
    public boolean waypointsEnabled = true;
    @Comment("Use Better Locator Bar waypoints. Turn off to use Xaero's Minimap waypoints when installed. Default: true")
    public boolean preferOwnWaypoints = true;
    @Comment("Waypoint range in blocks, 0 means unlimited (0-10000). Default: 0")
    public int waypointRange = 0;
    @Comment("Create a Latest Death skull waypoint when you die and keep previous markers as Old Death. Default: true")
    public boolean deathWaypoint = true;
    @Comment("Remove the enabled Latest Death waypoint within 3 blocks in the same dimension. Default: true")
    public boolean removeDeathWaypointOnArrival = true;

    private static Set<String> normalizeIds(Set<String> entries) {
        Set<String> ids = new LinkedHashSet<>();
        if (entries != null) {
            for (String entry : entries) {
                if (entry == null || entry.isBlank()) continue;
                Identifier id = Identifier.tryParse(entry.trim());
                if (id != null && !id.getPath().isEmpty()) ids.add(id.toString());
            }
        }
        return ids;
    }

    @Override
    public void sanitize() {
        BetterLocatorBarClientConfig defaults = new BetterLocatorBarClientConfig();
        barStyle = Objects.requireNonNullElse(barStyle, defaults.barStyle);
        barAnchor = Objects.requireNonNullElse(barAnchor, defaults.barAnchor);
        headSize = Objects.requireNonNullElse(headSize, defaults.headSize);
        waypointIconSize = Objects.requireNonNullElse(waypointIconSize, defaults.waypointIconSize);
        hostileFilterMode = Objects.requireNonNullElse(hostileFilterMode, defaults.hostileFilterMode);
        passiveFilterMode = Objects.requireNonNullElse(passiveFilterMode, defaults.passiveFilterMode);
        hostileMobList = normalizeIds(hostileMobList);
        passiveMobList = normalizeIds(passiveMobList);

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
