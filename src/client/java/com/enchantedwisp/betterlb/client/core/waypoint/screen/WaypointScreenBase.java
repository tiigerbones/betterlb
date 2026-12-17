package com.enchantedwisp.betterlb.client.core.waypoint.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
//? if <1.21.11 {
/*import com.enchantedwisp.betterlb.client.core.bar.LegacyHud;
import net.minecraft.client.gui.components.EditBox;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class WaypointScreenBase extends Screen {
    static final int TEXT = 0xFFFFFFFF;
    static final int MUTED = 0xFFB0B0B0;
    static final int ERROR = 0xFFFF6666;
    private final Screen parent;

    protected WaypointScreenBase(Screen parent, Component title) {
        super(title);
        this.parent = parent;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    protected Button button(Component label, int x, int y, int width, Button.OnPress action) {
        return addRenderableWidget(Button.builder(label, action).bounds(x, y, width, 20).build());
    }

    protected String fit(String text, int maxWidth) {
        if (font.width(text) <= maxWidth) return text;
        return font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("..."))) + "...";
    }

    static Component tr(String key, Object... args) {
        return Component.translatable("screen.betterlb." + key, args);
    }

    static String dimensionName(String id) {
        if (!id.startsWith("minecraft:")) return id;
        String name = id.substring("minecraft:".length()).replace('_', ' ');
        return name.isEmpty() ? id : Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    //? if <1.21.11 {
    /*@Override
    public void tick() {
        super.tick();
        if (getFocused() instanceof EditBox box) box.tick();
    }

    *///?}
    @Override
    //? if >=26.4 {
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
    //?} else if >=1.21.11 {
    /*public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    *///?} else {
    /*public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractBackground(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    *///?}
        graphics.centeredText(font, title, width / 2, 10, TEXT);
        //? if >=1.21.11 {
        drawContent(graphics);
        //?} else {
        /*try (var state = new LegacyHud(graphics)) {
            drawContent(graphics);
        }
        *///?}
    }

    protected abstract void drawContent(GuiGraphicsExtractor graphics);
}
