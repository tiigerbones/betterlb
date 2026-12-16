package com.enchantedwisp.betterlb.client.core.waypoint.icon;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.client.core.waypoint.Waypoint;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}

public final class WaypointIcons {
    private static final Identifier SKULL = Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "textures/gui/waypoint_icons/skull.png");

    private WaypointIcons() {}

    public static boolean draw(GuiGraphicsExtractor graphics, Waypoint point, int x, int y, int size) {
        if (!Waypoint.SKULL.equals(point.icon)) return false;
        //? if >=26.4 {
        graphics.blit(GuiPipeline.TEXTURED, SKULL, x, y, 0, 0, size, size, 16, 16, 16, 16);
        //?} else {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, SKULL, x, y, 0, 0, size, size, 16, 16, 16, 16);
        *///?}
        return true;
    }
}
