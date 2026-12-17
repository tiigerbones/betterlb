package com.enchantedwisp.betterlb.client.core.bar;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GuiTransform {
    private GuiTransform() {}

    public static void apply(GuiGraphicsExtractor graphics, float x, float y, float scaleX, float scaleY) {
        //? if >=1.21.11 {
        graphics.pose().translate(x, y);
        graphics.pose().scale(scaleX, scaleY);
        //?} else {
        /*graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scaleX, scaleY, 1);
        *///?}
    }
}
