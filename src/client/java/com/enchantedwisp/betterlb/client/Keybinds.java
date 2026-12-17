package com.enchantedwisp.betterlb.client;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?}

import java.util.List;

public final class Keybinds {
    //? if >=1.21.11 {
    private static final Identifier CATEGORY_ID = Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "main");
    //?}
    //? if fabric && >=1.21.11 {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(CATEGORY_ID);
    //?} else if neoforge {
    /*public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(CATEGORY_ID);
    *///?} else {
    /*public static final String CATEGORY = "key.category." + BetterLocatorBarCommon.MOD_ID + ".main";
    *///?}
    public static final KeyMapping TOGGLE = key("toggle");
    public static final KeyMapping CYCLE_MODE = key("cycle_mode");
    public static final KeyMapping ADD_WAYPOINT = key("add_waypoint");
    public static final KeyMapping REMOVE_WAYPOINT = key("remove_waypoint");
    public static final KeyMapping WAYPOINT_MANAGER = key("waypoint_manager");
    static final List<KeyMapping> ALL = List.of(TOGGLE, CYCLE_MODE, ADD_WAYPOINT, REMOVE_WAYPOINT, WAYPOINT_MANAGER);

    private static KeyMapping key(String name) {
        return new KeyMapping("key." + BetterLocatorBarCommon.MOD_ID + "." + name, InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);
    }

    private Keybinds() {}
}
