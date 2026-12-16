package com.enchantedwisp.betterlb.client.mixin;

import com.enchantedwisp.betterlb.client.core.bar.BarRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.LocatorBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocatorBar.class)
public abstract class LocatorBarMixin {
    // Minecraft draws the XP level immediately after the contextual background.
    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    //? if >=26.4 {
    private void betterlb$drawBackground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else {
    /*private void betterlb$drawBackground(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
    *///?}
        BarRenderer.renderHotbarBackground(graphics);
        ci.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    //? if >=26.4 {
    private void betterlb$drawMarkers(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else {
    /*private void betterlb$drawMarkers(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
    *///?}
        BarRenderer.renderHotbarMarkers(graphics);
        ci.cancel();
    }
}
