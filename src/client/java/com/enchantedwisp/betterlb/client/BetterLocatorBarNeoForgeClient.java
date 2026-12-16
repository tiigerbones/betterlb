package com.enchantedwisp.betterlb.client;

//? if neoforge {
/*import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.config.BetterLocatorBarConfigScreen;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = BetterLocatorBarCommon.MOD_ID, dist = Dist.CLIENT)
public final class BetterLocatorBarNeoForgeClient {
    public BetterLocatorBarNeoForgeClient(IEventBus modBus, ModContainer container) {
        BetterLocatorBarClient.init();
        container.registerExtensionPoint(IConfigScreenFactory.class,
            (IConfigScreenFactory) (mod, parent) -> BetterLocatorBarConfigScreen.createConfigScreen(parent));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,
            event -> BetterLocatorBarClient.tick(Minecraft.getInstance()));
    }
}
*///?}
