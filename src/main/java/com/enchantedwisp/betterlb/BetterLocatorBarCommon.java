package com.enchantedwisp.betterlb;

import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BetterLocatorBarCommon {
    public static final String MOD_ID = "betterlb";
    public static final String VERSION = /*$ mod_version*/"0.1.0";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private BetterLocatorBarCommon() {}

    public static boolean carriesCompass(Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            var item = inventory.getItem(slot).getItem();
            if (item == Items.COMPASS || item == Items.RECOVERY_COMPASS) return true;
        }
        return false;
    }

    public static void init() {
        LOGGER.info("Initializing Better Locator Bar");
        BetterLocatorBarServerConfig.load();
    }
}
