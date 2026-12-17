package com.enchantedwisp.betterlb.client.mixin;

import com.enchantedwisp.betterlb.client.core.waypoint.icon.WaypointIcons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.11 {
@Mixin(net.minecraft.client.Minecraft.class)
//?} else {
/*@Mixin(net.minecraft.client.ResourceLoadStateTracker.class)
*///?}
public abstract class MinecraftMixin {
    //? if >=1.21.11 {
    @Inject(method = "onResourceLoadFinished", at = @At("TAIL"))
    //?} else {
    /*// 1.20.1 finishes both initial loading and later pack reloads here.
    @Inject(method = "finishReload", at = @At("TAIL"))
    *///?}
    private void betterlb$reloadWaypointIcons(CallbackInfo ci) {
        WaypointIcons.reload();
    }
}
