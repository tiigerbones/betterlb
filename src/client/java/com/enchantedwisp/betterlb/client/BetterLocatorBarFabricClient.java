package com.enchantedwisp.betterlb.client;

//? if fabric {
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class BetterLocatorBarFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BetterLocatorBarClient.init();
        ClientTickEvents.END_CLIENT_TICK.register(BetterLocatorBarClient::tick);
    }
}
//?}
