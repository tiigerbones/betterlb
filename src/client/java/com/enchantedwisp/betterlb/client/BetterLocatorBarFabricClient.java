package com.enchantedwisp.betterlb.client;

//? if fabric {
import com.enchantedwisp.betterlb.client.core.bar.BarRenderer;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.ServerConfigPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if >=1.21.11 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.enchantedwisp.betterlb.network.PlayerMarkersPayload;
*///?}

public final class BetterLocatorBarFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BetterLocatorBarClient.init();
        Keybinds.ALL.forEach(key -> KeyMappingHelper.registerKeyMapping(key));
        //? if >=1.21.11 {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, BarRenderer.ID, BarRenderer::render);
        //?} else {
        /*HudRenderCallback.EVENT.register(BarRenderer::render);
        *///?}
        //? if >=1.20.5 {
        ClientPlayNetworking.registerGlobalReceiver(ServerConfigPayload.TYPE,
            (payload, context) -> BetterLocatorBarClient.onServerConfig(payload));
        //?} else {
        /*ClientPlayNetworking.registerGlobalReceiver(ServerConfigPayload.TYPE,
            (payload, player, sender) -> BetterLocatorBarClient.onServerConfig(payload));
        ClientPlayNetworking.registerGlobalReceiver(PlayerMarkersPayload.TYPE,
            (payload, player, sender) -> BetterLocatorBarClient.onPlayerMarkers(player.connection.getConnection(), payload));
        *///?}
        // A clientbound-only channel cannot be detected with canSend. A late sync replaces this fallback.
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> BetterLocatorBarServerConfig.markSyncUnavailable());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> BetterLocatorBarClient.disconnect());
        ClientTickEvents.END_CLIENT_TICK.register(BetterLocatorBarClient::tick);
    }
}
//?}
