package com.enchantedwisp.betterlb.client.mixin;

//? if >=1.21.11 {
import com.enchantedwisp.betterlb.client.core.bar.BarRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.1 {
@Mixin(net.minecraft.client.gui.contextualbar.LocatorBar.class)
//?} else {
/*@Mixin(net.minecraft.client.gui.contextualbar.LocatorBarRenderer.class)
*///?}
public abstract class LocatorBarMixin {
    // Minecraft draws the XP level immediately after the contextual background.
    //? if >=26.1 {
    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    //?} else {
    /*@Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    *///?}
    //? if >=26.4 {
    private void betterlb$drawBackground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else {
    /*private void betterlb$drawBackground(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
    *///?}
        BarRenderer.renderHotbarBackground(graphics);
        ci.cancel();
    }

    //? if >=26.1 {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    //?} else {
    /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    *///?}
    //? if >=26.4 {
    private void betterlb$drawMarkers(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    //?} else {
    /*private void betterlb$drawMarkers(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
    *///?}
        BarRenderer.renderHotbarMarkers(graphics);
        ci.cancel();
    }
}
//?}
