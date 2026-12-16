package com.enchantedwisp.betterlb.platform;

import java.nio.file.Path;

public final class BetterLocatorBarPlatform {
    private BetterLocatorBarPlatform() {}

    public static String loaderName() {
        //? if fabric {
        return "Fabric";
        //?} else {
        /*return "NeoForge";
        *///?}
    }

    public static Path configDir() {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir();
        //?} else {
        /*return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
        *///?}
    }
}
