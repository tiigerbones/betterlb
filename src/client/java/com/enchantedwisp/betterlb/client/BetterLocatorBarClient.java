package com.enchantedwisp.betterlb.client;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.client.core.bar.BarPlacement;
import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.ServerConfigPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

public final class BetterLocatorBarClient {
    private static boolean hasCompass;

    private BetterLocatorBarClient() {}

    public static void init() {
        BetterLocatorBarCommon.LOGGER.info("Initializing Better Locator Bar client");
        BetterLocatorBarClientSettings.register();
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            hasCompass = false;
            return;
        }
        hasCompass = BetterLocatorBarServerConfig.effective().requireCompass
            && carriesCompass(client.player.getInventory());
        while (Keybinds.TOGGLE.consumeClick()) {
            BetterLocatorBarClientConfig config = BetterLocatorBarClientSettings.get();
            config.enabled = !config.enabled;
            String message = config.enabled ? "message.better-lb.enabled" : "message.better-lb.disabled";
            if (!BetterLocatorBarClientSettings.save()) {
                config.enabled = !config.enabled;
                message = "message.better-lb.save_failed";
            }
            client.gui.hud.setOverlayMessage(Component.translatable(message), false);
        }
        while (Keybinds.CYCLE_MODE.consumeClick()) {
            BetterLocatorBarClientConfig config = BetterLocatorBarClientSettings.get();
            BarPlacement previous = BarPlacement.of(config);
            var positions = BetterLocatorBarClientConfig.Anchor.values();
            var next = positions[(config.barAnchor.ordinal() + 1) % positions.length];
            config.setPosition(next);
            if (BetterLocatorBarClientSettings.save()) {
                client.gui.hud.setOverlayMessage(Component.translatable("message.better-lb.placement",
                    Component.translatable("placement.better-lb." + next.name().toLowerCase(Locale.ROOT))), false);
            } else {
                previous.applyTo(config);
                client.gui.hud.setOverlayMessage(Component.translatable("message.better-lb.save_failed"), false);
            }
        }
    }

    public static boolean canShowBar() {
        return hasCompass || !BetterLocatorBarServerConfig.effective().requireCompass;
    }

    private static boolean carriesCompass(Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() == Items.COMPASS || stack.getItem() == Items.RECOVERY_COMPASS) return true;
        }
        return false;
    }

    public static void onServerConfig(ServerConfigPayload payload) {
        if (!BetterLocatorBarServerConfig.receive(payload.json())) return;
        BetterLocatorBarClientConfig client = BetterLocatorBarClientSettings.effective();
        BetterLocatorBarCommon.LOGGER.info("Server config synced (cap {}, player range {})",
            BetterLocatorBarServerConfig.effective().maxPlayerRange, client.showPlayers ? client.playerRange : "off");
    }
}
