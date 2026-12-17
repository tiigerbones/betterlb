package com.enchantedwisp.betterlb;

//? if forge {
/*import com.enchantedwisp.betterlb.client.BetterLocatorBarForgeClient;
import com.enchantedwisp.betterlb.client.datagen.ExampleMobIcons;
import com.enchantedwisp.betterlb.config.BetterLocatorBarServerConfig;
import com.enchantedwisp.betterlb.network.BetterLocatorBarNetworking;
import com.enchantedwisp.betterlb.network.ServerPlayerTracking;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TickEvent;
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
        MinecraftForge.EVENT_BUS.addListener(BetterLocatorBarForge::onServerTick);
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(BetterLocatorBarForge::gatherData);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BetterLocatorBarForgeClient.init(modBus);
        }
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) ServerPlayerTracking.tick(event.getServer());
    }

    private static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        generator.addProvider(event.includeClient(), new ExampleMobIcons(generator.getPackOutput()));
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
