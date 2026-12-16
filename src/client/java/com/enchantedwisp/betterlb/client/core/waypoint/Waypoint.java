package com.enchantedwisp.betterlb.client.core.waypoint;

/** Field names and defaults match the original waypoint JSON, including optional icon and death data. */
public final class Waypoint {
    public String name = "Waypoint";
    public String dimension = "minecraft:overworld";
    public int x;
    public int y;
    public int z;
    public int color = 0xFFFFFFFF;
    public boolean enabled = true;
    public String icon = "";
    public boolean death;
}
