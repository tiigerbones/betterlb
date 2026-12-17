package com.enchantedwisp.betterlb;

//? if fabric {
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.BetterLocatorBarNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class BetterLocatorBarFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        BetterLocatorBarCommon.init();
        BetterLocatorBarNetworking.registerPayloads();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> BetterLocatorBarServerConfig.load());
        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((server, resources) -> BetterLocatorBarServerConfig.load());
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
            //? if <1.20.5 {
            /*if (joined) return; // Initial sync waits for the client's channel registration.
            *///?}
            BetterLocatorBarNetworking.sendServerConfig(player);
        });
    }
}
//?}
