package com.enchantedwisp.betterlb.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class Keybinds {
    private static final Identifier CATEGORY_ID = Identifier.fromNamespaceAndPath("better-lb", "main");
    //? if fabric {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(CATEGORY_ID);
    //?} else {
    /*public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(CATEGORY_ID);
    *///?}
    public static final KeyMapping TOGGLE = new KeyMapping("key.better-lb.toggle",
        InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);
    public static final KeyMapping CYCLE_MODE = new KeyMapping("key.better-lb.cycle_mode",
        InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);

    private Keybinds() {}
}
