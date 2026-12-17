package com.enchantedwisp.betterlb.client.core.bar;

//? if <1.21.11 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

// Snapshot once per HUD or preview pass, never once per marker.
public final class LegacyHud implements AutoCloseable {
    private final GuiGraphicsExtractor graphics;
    private final float[] color = RenderSystem.getShaderColor().clone();
    private final boolean blending = GL11.glIsEnabled(GL11.GL_BLEND);
    private final int sourceRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
    private final int destRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
    private final int sourceAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
    private final int destAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);

    public LegacyHud(GuiGraphicsExtractor graphics) {
        this.graphics = graphics;
        graphics.setColor(1, 1, 1, 1);
    }

    @Override
    public void close() {
        graphics.setColor(color[0], color[1], color[2], color[3]);
        RenderSystem.blendFuncSeparate(sourceRgb, destRgb, sourceAlpha, destAlpha);
        if (blending) RenderSystem.enableBlend();
        else RenderSystem.disableBlend();
    }

    private static void tint(GuiGraphicsExtractor graphics, int color) {
        // Text and fills can disable blending between two sprite draws.
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F,
            (color & 255) / 255F, (color >>> 24) / 255F);
    }

    public static void blit(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
                            int width, int height, int frame, int frames, int color) {
        blitCell(graphics, texture, x, y, width, height, frame, 1, frames, color);
    }

    public static void blitCell(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
                                int width, int height, int cell, int columns, int rows, int color) {
        tint(graphics, color);
        try {
            graphics.blit(texture, x, y, width, height, (float) (cell % columns), cell / columns, 1, 1, columns, rows);
        } finally {
            graphics.setColor(1, 1, 1, 1);
        }
    }

    static void barBand(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width,
                        int height, int sourceY, int rows, int color) {
        // The 12x5 sprite has five-pixel end caps and a two-pixel stretchable center.
        int cap = Math.min(5, width / 2);
        tint(graphics, color);
        try {
            graphics.blit(texture, x, y, cap, height, 0F, sourceY, 5, rows, 12, 5);
            graphics.blit(texture, x + cap, y, width - 2 * cap, height, 5F, sourceY, 2, rows, 12, 5);
            graphics.blit(texture, x + width - cap, y, cap, height, 7F, sourceY, 5, rows, 12, 5);
        } finally {
            graphics.setColor(1, 1, 1, 1);
        }
    }
}
*///?}
