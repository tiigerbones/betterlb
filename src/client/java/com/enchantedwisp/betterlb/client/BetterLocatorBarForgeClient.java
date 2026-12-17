package com.enchantedwisp.betterlb.client;

//? if forge {
/*import com.enchantedwisp.betterlb.client.core.bar.BarRenderer;
import com.enchantedwisp.betterlb.config.BetterLocatorBarConfigScreen;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.BetterLocatorBarNetworking;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;

public final class BetterLocatorBarForgeClient {
    private BetterLocatorBarForgeClient() {}

    public static void init(IEventBus modBus) {
        BetterLocatorBarClient.init();
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) ->
                BetterLocatorBarConfigScreen.createConfigScreen(parent)));
        modBus.addListener(BetterLocatorBarForgeClient::registerKeys);
        modBus.addListener(BetterLocatorBarForgeClient::registerOverlays);
        MinecraftForge.EVENT_BUS.addListener(BetterLocatorBarForgeClient::onClientTick);
        BetterLocatorBarNetworking.setClientHandlers((connection, payload) -> {
            // Ignore queued packets from a world the client has already left.
            var current = Minecraft.getInstance().getConnection();
            if (current != null && current.getConnection() == connection && connection.isConnected()) {
                BetterLocatorBarClient.onServerConfig(payload);
            }
        }, BetterLocatorBarClient::onPlayerMarkers);
        MinecraftForge.EVENT_BUS.addListener(BetterLocatorBarForgeClient::onLogin);
        MinecraftForge.EVENT_BUS.addListener(BetterLocatorBarForgeClient::onLogout);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        Keybinds.ALL.forEach(event::register);
    }

    private static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerBelow(VanillaGuiOverlay.CHAT_PANEL.id(), BarRenderer.ID.getPath(),
            (gui, graphics, partialTick, width, height) -> BarRenderer.render(graphics, partialTick));
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) BetterLocatorBarClient.tick(Minecraft.getInstance());
    }

    private static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (!BetterLocatorBarNetworking.supportsSync(event.getConnection())) {
            BetterLocatorBarServerConfig.markSyncUnavailable();
        }
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        BetterLocatorBarClient.disconnect();
    }
}
*///?}
