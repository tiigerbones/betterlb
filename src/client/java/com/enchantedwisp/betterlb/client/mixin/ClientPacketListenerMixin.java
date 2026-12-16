package com.enchantedwisp.betterlb.client.mixin;

import com.enchantedwisp.betterlb.client.BetterLocatorBarClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    // Vanilla reaches this call only for the local player, before choosing a death screen or immediate respawn.
    @Inject(method = "handlePlayerCombatKill", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;shouldShowDeathScreen()Z"))
    private void betterlb$recordDeath(ClientboundPlayerCombatKillPacket packet, CallbackInfo ci) {
        BetterLocatorBarClient.onDeath(Minecraft.getInstance());
    }
}
