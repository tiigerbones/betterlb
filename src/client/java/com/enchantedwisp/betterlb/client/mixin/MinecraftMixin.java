package com.enchantedwisp.betterlb.client.mixin;

import com.enchantedwisp.betterlb.client.core.waypoint.icon.WaypointIcons;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "onResourceLoadFinished", at = @At("TAIL"))
    private void betterlb$reloadWaypointIcons(CallbackInfo ci) {
        WaypointIcons.reload();
    }
}
