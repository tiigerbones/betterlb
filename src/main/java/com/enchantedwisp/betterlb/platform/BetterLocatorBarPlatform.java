package com.enchantedwisp.betterlb.platform;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
//? if fabric {
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//?} else if neoforge {
/*import net.neoforged.neoforge.network.PacketDistributor;
*///?}

import java.nio.file.Path;

public final class BetterLocatorBarPlatform {
    private BetterLocatorBarPlatform() {}

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        //? if fabric {
        if (ServerPlayNetworking.canSend(player, payload.type())) {
            ServerPlayNetworking.send(player, payload);
        }
        //?} else if neoforge {
        /*if (player.connection.hasChannel(payload.type())) {
            PacketDistributor.sendToPlayer(player, payload);
        }
        *///?}
    }

    public static boolean isModLoaded(String id) {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(id);
        //?} else if neoforge {
        /*return net.neoforged.fml.ModList.get().isLoaded(id);
        *///?} else if forge {
        /*return net.minecraftforge.fml.ModList.get().isLoaded(id);
        *///?}
    }

    public static String loaderName() {
        //? if fabric {
        return "Fabric";
        //?} else if neoforge {
        /*return "NeoForge";
        *///?} else if forge {
        /*return "Forge";
        *///?}
    }

    public static Path configDir() {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir();
        //?} else if neoforge {
        /*return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
        *///?} else if forge {
        /*return net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get();
        *///?}
    }
}
