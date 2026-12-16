package com.enchantedwisp.betterlb.client.core.waypoint;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;

public final class Waypoint {
    public static final String SKULL = "icon:" + BetterLocatorBarCommon.MOD_ID + ":skull";

    public String name = "Waypoint";
    public String dimension = "minecraft:overworld";
    public int x;
    public int y;
    public int z;
    public int color = 0xFFFFFFFF;
    public boolean enabled = true;
    public String icon = "";
    public boolean death;

    // Display information from an external waypoint set, never part of local saves.
    public transient boolean hasY = true;
    public transient String symbol;

    public Waypoint copy() {
        Waypoint result = new Waypoint();
        result.name = name;
        result.dimension = dimension;
        result.x = x;
        result.y = y;
        result.z = z;
        result.color = color;
        result.enabled = enabled;
        result.icon = icon;
        result.death = death;
        return result;
    }
}
