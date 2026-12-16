package com.enchantedwisp.betterlb.client;

//? if neoforge {
/*import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = BetterLocatorBarCommon.MOD_ID, dist = Dist.CLIENT)
public final class BetterLocatorBarNeoForgeClient {
    public BetterLocatorBarNeoForgeClient(IEventBus modBus, ModContainer container) {
        BetterLocatorBarClient.init();
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,
            event -> BetterLocatorBarClient.tick(Minecraft.getInstance()));
    }
}
*///?}
