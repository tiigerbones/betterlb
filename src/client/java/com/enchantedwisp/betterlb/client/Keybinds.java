package com.enchantedwisp.betterlb.client;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class Keybinds {
    private static final Identifier CATEGORY_ID = Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "main");
    //? if fabric {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(CATEGORY_ID);
    //?} else {
    /*public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(CATEGORY_ID);
    *///?}
    public static final KeyMapping TOGGLE = key("toggle");
    public static final KeyMapping CYCLE_MODE = key("cycle_mode");
    public static final KeyMapping ADD_WAYPOINT = key("add_waypoint");
    public static final KeyMapping REMOVE_WAYPOINT = key("remove_waypoint");
    public static final KeyMapping WAYPOINT_MANAGER = key("waypoint_manager");

    private static KeyMapping key(String name) {
        return new KeyMapping("key." + BetterLocatorBarCommon.MOD_ID + "." + name, InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);
    }

    private Keybinds() {}
}
