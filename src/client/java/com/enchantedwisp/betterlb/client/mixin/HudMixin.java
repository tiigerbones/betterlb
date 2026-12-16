package com.enchantedwisp.betterlb.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
public abstract class HudMixin {
    // Keep the waypoint data for our compass. Vanilla can still select XP or mount jump.
    @ModifyExpressionValue(
        method = "nextContextualInfoState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/waypoints/ClientWaypointManager;hasWaypoints()Z")
    )
    private boolean betterlb$hideVanillaLocator(boolean hasWaypoints) {
        return false;
    }
}
