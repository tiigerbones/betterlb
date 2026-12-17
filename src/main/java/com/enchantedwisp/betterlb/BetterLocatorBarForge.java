package com.enchantedwisp.betterlb;

//? if forge {
/*import com.enchantedwisp.betterlb.client.BetterLocatorBarForgeClient;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.BetterLocatorBarNetworking;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(BetterLocatorBarCommon.MOD_ID)
public final class BetterLocatorBarForge {
    public BetterLocatorBarForge() {
        BetterLocatorBarCommon.init();
        BetterLocatorBarNetworking.registerPayloads();
        MinecraftForge.EVENT_BUS.addListener(BetterLocatorBarForge::onServerStarting);
        MinecraftForge.EVENT_BUS.addListener(BetterLocatorBarForge::onDatapackSync);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BetterLocatorBarForgeClient.init(FMLJavaModLoadingContext.get().getModEventBus());
        }
    }

    private static void onServerStarting(ServerStartingEvent event) {
        BetterLocatorBarServerConfig.load();
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) {
            BetterLocatorBarNetworking.sendServerConfig(event.getPlayer());
        } else {
            BetterLocatorBarServerConfig.load();
            event.getPlayerList().getPlayers().forEach(BetterLocatorBarNetworking::sendServerConfig);
        }
    }
}
*///?}
