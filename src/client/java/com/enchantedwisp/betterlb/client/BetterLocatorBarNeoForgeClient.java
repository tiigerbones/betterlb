package com.enchantedwisp.betterlb.client;

//? if neoforge {
/*import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.client.core.bar.BarRenderer;
import com.enchantedwisp.betterlb.client.datagen.ExampleMobIcons;
import com.enchantedwisp.betterlb.config.BetterLocatorBarConfigScreen;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.ServerConfigPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
//? if >=26.4 {
/^import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
^///?} else {
/^import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
^///?}

@Mod(value = BetterLocatorBarCommon.MOD_ID, dist = Dist.CLIENT)
public final class BetterLocatorBarNeoForgeClient {
    public BetterLocatorBarNeoForgeClient(IEventBus modBus, ModContainer container) {
        BetterLocatorBarClient.init();
        modBus.addListener(GatherDataEvent.Client.class, event -> {
            //? if >=26.4 {
            /^event.addProvider(ExampleMobIcons::new);
            ^///?} else {
            /^event.createProvider(ExampleMobIcons::new);
            ^///?}
        });
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
            event.registerCategory(Keybinds.CATEGORY);
            event.register(Keybinds.TOGGLE);
            event.register(Keybinds.CYCLE_MODE);
            event.register(Keybinds.ADD_WAYPOINT);
            event.register(Keybinds.REMOVE_WAYPOINT);
            event.register(Keybinds.WAYPOINT_MANAGER);
        });
        //? if >=26.4 {
        /^modBus.addListener(RegisterHudLayersEvent.class, event ->
            event.registerBelow(VanillaHudLayers.CHAT, BarRenderer.ID, BarRenderer::render));
        ^///?} else {
        /^modBus.addListener(RegisterGuiLayersEvent.class, event ->
            event.registerBelow(VanillaGuiLayers.CHAT, BarRenderer.ID, BarRenderer::render));
        ^///?}
        modBus.addListener(RegisterClientPayloadHandlersEvent.class, event ->
            event.register(ServerConfigPayload.TYPE, (payload, context) -> BetterLocatorBarClient.onServerConfig(payload)));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> {
            if (!event.getPlayer().connection.hasChannel(ServerConfigPayload.TYPE)) {
                BetterLocatorBarServerConfig.markSyncUnavailable();
            }
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class,
            event -> BetterLocatorBarClient.disconnect());
        container.registerExtensionPoint(IConfigScreenFactory.class,
            (IConfigScreenFactory) (mod, parent) -> BetterLocatorBarConfigScreen.createConfigScreen(parent));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,
            event -> BetterLocatorBarClient.tick(Minecraft.getInstance()));
    }
}
*///?}
