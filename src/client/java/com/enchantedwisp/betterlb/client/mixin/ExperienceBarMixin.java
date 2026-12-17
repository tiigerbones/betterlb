package com.enchantedwisp.betterlb.client.mixin;

//? if <1.21.11 {
/*import com.enchantedwisp.betterlb.client.core.bar.BarRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// ForgeGui.renderExperience delegates to this same vanilla method.
@Mixin(Gui.class)
public abstract class ExperienceBarMixin {
    @ModifyExpressionValue(method = "renderExperienceBar", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;getXpNeededForNextLevel()I"))
    private int betterlb$replaceXpStrip(int needed, GuiGraphicsExtractor graphics, int x) {
        if (!BarRenderer.prepareHotbar()) return needed;
        BarRenderer.renderHotbarBackground(graphics);
        // Only the two strip blits depend on this local value. Leave the level draw intact.
        return 0;
    }

    @Inject(method = "renderExperienceBar", at = @At("TAIL"))
    private void betterlb$drawAboveLevel(GuiGraphicsExtractor graphics, int x, CallbackInfo ci) {
        BarRenderer.renderHotbarMarkers(graphics);
    }
}
*///?}
