package com.enchantedwisp.betterlb;

//? if fabric {
import net.fabricmc.api.ModInitializer;

public class BetterLocatorBarFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        BetterLocatorBarCommon.init();
    }
}
//?}
