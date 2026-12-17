package com.enchantedwisp.betterlb.client.mixin;

//? if >=1.21.11 {
import com.enchantedwisp.betterlb.client.core.bar.BarRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.1 {
@Mixin(net.minecraft.client.gui.Hud.class)
//?} else {
/*@Mixin(net.minecraft.client.gui.Gui.class)
*///?}
public abstract class HudMixin {
    // Only the Vanilla position shares the contextual slot with XP.
    @ModifyExpressionValue(
        method = "nextContextualInfoState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/waypoints/ClientWaypointManager;hasWaypoints()Z")
    )
    private boolean betterlb$useLocatorSlot(boolean hasWaypoints) {
        return BarRenderer.prepareHotbar();
    }
}
//?}
