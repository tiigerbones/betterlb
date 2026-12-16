package com.enchantedwisp.betterlb;

//? if neoforge {
/*import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.BetterLocatorBarNetworking;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(BetterLocatorBarCommon.MOD_ID)
public class BetterLocatorBarNeoForge {
    public BetterLocatorBarNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        BetterLocatorBarCommon.init();
        modEventBus.addListener(RegisterPayloadHandlersEvent.class,
            event -> BetterLocatorBarNetworking.registerPayloads(event.registrar("1")));
        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, event -> BetterLocatorBarServerConfig.load());
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) BetterLocatorBarServerConfig.load();
            event.getRelevantPlayers().forEach(BetterLocatorBarNetworking::sendServerConfig);
        });
    }
}
*///?}
