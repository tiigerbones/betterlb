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
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public final class BetterLocatorBarFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BetterLocatorBarClient.init();
        KeyMappingHelper.registerKeyMapping(Keybinds.TOGGLE);
        KeyMappingHelper.registerKeyMapping(Keybinds.CYCLE_MODE);
        KeyMappingHelper.registerKeyMapping(Keybinds.ADD_WAYPOINT);
        KeyMappingHelper.registerKeyMapping(Keybinds.REMOVE_WAYPOINT);
        KeyMappingHelper.registerKeyMapping(Keybinds.WAYPOINT_MANAGER);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, BarRenderer.ID, BarRenderer::render);
        //? if >=1.20.5 {
        ClientPlayNetworking.registerGlobalReceiver(ServerConfigPayload.TYPE,
            (payload, context) -> BetterLocatorBarClient.onServerConfig(payload));
        //?} else {
        /*ClientPlayNetworking.registerGlobalReceiver(ServerConfigPayload.TYPE,
            (payload, player, sender) -> BetterLocatorBarClient.onServerConfig(payload));
        *///?}
        // A clientbound-only channel cannot be detected with canSend. A late sync replaces this fallback.
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> BetterLocatorBarServerConfig.markSyncUnavailable());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> BetterLocatorBarClient.disconnect());
        ClientTickEvents.END_CLIENT_TICK.register(BetterLocatorBarClient::tick);
    }
}
//?}
