package com.enchantedwisp.betterlb.network;

import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.platform.BetterLocatorBarPlatform;
import net.minecraft.server.level.ServerPlayer;
//? if fabric {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} else if neoforge {
/*import net.neoforged.neoforge.network.registration.PayloadRegistrar;
*///?}

public final class BetterLocatorBarNetworking {
    private BetterLocatorBarNetworking() {}

    //? if fabric {
    public static void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(ServerConfigPayload.TYPE, ServerConfigPayload.CODEC);
    }
    //?} else if neoforge {
    /*public static void registerPayloads(PayloadRegistrar registrar) {
        registrar.optional().playToClient(ServerConfigPayload.TYPE, ServerConfigPayload.CODEC);
    }
    *///?}

    public static void sendServerConfig(ServerPlayer player) {
        BetterLocatorBarPlatform.send(player, new ServerConfigPayload(BetterLocatorBarServerConfig.json()));
    }
}
