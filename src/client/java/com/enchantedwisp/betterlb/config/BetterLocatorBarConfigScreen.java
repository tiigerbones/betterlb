package com.enchantedwisp.betterlb.config;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
//? if <1.21.11 {
/*import com.enchantedwisp.betterlb.client.BetterLocatorBarClient;
*///?}
import com.enchantedwisp.betterlb.client.BetterLocatorBarClientSettings;
import com.enchantedwisp.betterlb.client.core.waypoint.screen.WaypointManagerScreen;
import com.enchantedwisp.betterlb.config.gui.MobFilterScreen;
import com.enchantedwisp.betterlb.config.gui.SettingOption;
import com.enchantedwisp.betterlb.config.gui.SettingsPage;
import com.enchantedwisp.betterlb.config.gui.SettingsScreen;
import com.enchantedwisp.betterlb.network.BetterLocatorBarNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class BetterLocatorBarConfigScreen {
    private static final String SERVER = "Server";
    private static final String CLIENT = "Client";
    //? if >=1.21.11 {
    private static final String PLAYER_RANGE_HELP = "Includes players beyond render distance.\n0 means no distance limit.";
    //?} else {
    /*private static final String PLAYER_RANGE_HELP = "Tracking beyond view distance requires Better Locator Bar on the server.\n0 means no additional distance limit.";
    *///?}

    private final BetterLocatorBarServerConfig localEdit;
    private String savedServerConfig;

    private BetterLocatorBarConfigScreen() {
        Minecraft mc = Minecraft.getInstance();
        boolean remote = mc.getConnection() != null && mc.getSingleplayerServer() == null;
        localEdit = remote ? null : ConfigIO.copy(BetterLocatorBarServerConfig.local(), BetterLocatorBarServerConfig.class);
        if (localEdit != null) savedServerConfig = ConfigIO.toJson(localEdit);
    }

    public static Screen createConfigScreen(Screen parent) {
        return new BetterLocatorBarConfigScreen().create(parent);
    }

    private Screen create(Screen parent) {
        List<SettingsPage> configPages = new ArrayList<>(serverPages());
        addClientPages(configPages);
        return new SettingsScreen(parent, Component.literal("Better Locator Bar Settings"),
                BetterLocatorBarCommon.VERSION, configPages,
                () -> BetterLocatorBarClientSettings.hasChanges() || serverChanged(), this::save) {
            private int revision = BetterLocatorBarServerConfig.syncedRevision();
            //? if <1.21.11 {
            /*private boolean missingTracking = BetterLocatorBarClient.missingServerTracking();
            *///?}

            @Override
            public void tick() {
                super.tick();
                boolean configChanged = revision != BetterLocatorBarServerConfig.syncedRevision();
                boolean refresh = configChanged;
                //? if <1.21.11 {
                /*boolean missing = BetterLocatorBarClient.missingServerTracking();
                refresh |= missing != missingTracking;
                missingTracking = missing;
                *///?}
                if (!refresh) return;
                revision = BetterLocatorBarServerConfig.syncedRevision();
                if (configChanged && localEdit == null) {
                    configPages.removeIf(page -> SERVER.equals(page.group()));
                    configPages.addAll(0, serverPages());
                }
                refreshPage();
            }
        };
    }

    private boolean serverChanged() {
        return localEdit != null && !ConfigIO.toJson(localEdit).equals(savedServerConfig);
    }

    private boolean save() {
        boolean clientSaved = BetterLocatorBarClientSettings.save();
        if (serverChanged()) {
            if (!BetterLocatorBarServerConfig.save(localEdit)) return false;
            savedServerConfig = ConfigIO.toJson(localEdit);
            var hosted = Minecraft.getInstance().getSingleplayerServer();
            if (hosted != null) {
                hosted.execute(() -> hosted.getPlayerList().getPlayers()
                    .forEach(BetterLocatorBarNetworking::sendServerConfig));
            }
        }
        return clientSaved;
    }

    private List<SettingsPage> serverPages() {
        boolean remote = localEdit == null;
        BetterLocatorBarServerConfig synced = BetterLocatorBarServerConfig.synced();
        if (remote && synced == null) {
            String status = BetterLocatorBarServerConfig.syncUnavailable()
                    ? "No server config received. Your local settings apply."
                    : "Waiting for server config...";
            return List.of(new SettingsPage(SERVER, "General", status), new SettingsPage(SERVER, "Players", status));
        }
        BetterLocatorBarServerConfig server = remote
                ? ConfigIO.copy(synced, BetterLocatorBarServerConfig.class) : localEdit;
        List<SettingsPage> configPages = new ArrayList<>();
        BetterLocatorBarServerConfig serverDefaults = new BetterLocatorBarServerConfig();

        String serverDescription = remote ? "Server side settings (read-only)" : "Server side settings";
        configPages.add(new SettingsPage(SERVER, "General", serverDescription)
                .add(SettingOption.toggle("Require Compass", "Require a compass or recovery compass to display the bar.",
                        () -> server.requireCompass, v -> server.requireCompass = v, serverDefaults.requireCompass))
                .add(SettingOption.toggle("Keep Compass on Death", "Save this preference for future compass retention support.\nIt has no effect yet.",
                        () -> server.keepCompassOnDeath, v -> server.keepCompassOnDeath = v, serverDefaults.keepCompassOnDeath)));
        configPages.add(new SettingsPage(SERVER, "Players", serverDescription)
                .add(SettingOption.toggle("Allow Player Tracking", "Players may show other players on their bar.",
                        () -> server.allowPlayerTracking, v -> server.allowPlayerTracking = v, serverDefaults.allowPlayerTracking))
                .add(SettingOption.toggle("Respect Stealth", "Hide invisible, sneaking and spectating players from everyone's bar.",
                        () -> server.respectStealth, v -> server.respectStealth = v, serverDefaults.respectStealth))
                .add(SettingOption.integer("Max Player Range (blocks)", "Maximum tracking distance for everyone.\n" + PLAYER_RANGE_HELP,
                        0, 1024, () -> server.maxPlayerRange, v -> server.maxPlayerRange = v, serverDefaults.maxPlayerRange)));
        if (remote) {
            for (SettingsPage page : configPages) {
                for (SettingOption option : page.options()) option.lockedWhen(() -> true);
            }
        }
        return configPages;
    }

    private static void addClientPages(List<SettingsPage> configPages) {
        BetterLocatorBarClientConfig config = BetterLocatorBarClientSettings.get();
        BetterLocatorBarClientConfig defaults = new BetterLocatorBarClientConfig();

        SettingsPage general = new SettingsPage(CLIENT, "General", "When and where the bar is shown. Only affects your game.");
        general.add(SettingOption.toggle("Enabled", "Show the locator bar. Turn it off to hide the bar completely.",
                        () -> config.enabled, v -> config.enabled = v, defaults.enabled))
                .add(SettingOption.choice("Bar Position", "Top sits at the top of the screen. Bottom sits above the hotbar, hearts and hunger. Vanilla shares the XP slot and hides when empty.\nBind Cycle Bar Position in Controls to switch in game.",
                        BetterLocatorBarClientConfig.Anchor.values(), new String[]{"Top", "Bottom", "Vanilla"},
                        () -> config.barAnchor, position -> {
                            config.barAnchor = position;
                            general.refreshValues();
                        }, defaults.barAnchor))
                .add(SettingOption.choice("Bar Style", "Top and Bottom keep this style even when no markers are visible. Vanilla always uses Compact.",
                        BetterLocatorBarClientConfig.Style.values(), new String[]{"Compass", "Compact"},
                        () -> config.barAnchor == BetterLocatorBarClientConfig.Anchor.VANILLA
                                ? BetterLocatorBarClientConfig.Style.COMPACT : config.barStyle,
                        v -> config.barStyle = v, defaults.barStyle)
                        .lockedWhen(() -> config.barAnchor == BetterLocatorBarClientConfig.Anchor.VANILLA,
                                "Select Top or Bottom to change the bar style."));
        configPages.add(general);

        configPages.add(new SettingsPage(CLIENT, "Bar", "Size, details and icons. Only affects your game.")
                .add(SettingOption.integer("Bar Width (pixels)", "Width of the bar.",
                        80, 400, () -> config.barWidth, v -> config.barWidth = v, defaults.barWidth))
                .add(SettingOption.integer("Field of View (degrees)", "How much of your surroundings the bar covers.\nVanilla's locator bar uses 120.",
                        40, 360, () -> config.fieldOfView, v -> config.fieldOfView = v, defaults.fieldOfView))
                .add(SettingOption.number("Background Opacity", "Opacity of the bar's background.\n0 is invisible, 1 is as the texture is drawn.",
                        0.0, 1.0, () -> config.backgroundOpacity, v -> config.backgroundOpacity = (float) v, defaults.backgroundOpacity))
                .add(SettingOption.header("Details"))
                .add(SettingOption.toggle("Show Directions", "Show N, NE, E and the other directions on the bar.",
                        () -> config.showCardinals, v -> config.showCardinals = v, defaults.showCardinals))
                .add(SettingOption.toggle("Show Heading", "Show your direction and degrees under the bar\nwhen no marker is in focus.",
                        () -> config.showHeading, v -> config.showHeading = v, defaults.showHeading))
                .add(SettingOption.toggle("Show Labels", "Show the name and distance of the marker closest to where you look.",
                        () -> config.showLabels, v -> config.showLabels = v, defaults.showLabels))
                .add(SettingOption.toggle("Show Elevation Arrows", "Show small arrows on markers at least 4 blocks above or below you.",
                        () -> config.showElevationArrows, v -> config.showElevationArrows = v, defaults.showElevationArrows))
                .add(SettingOption.header("Icons"))
                .add(SettingOption.choice("Head Size", "Size of player faces and mob heads on the bar.",
                        BetterLocatorBarClientConfig.IconSize.values(), new String[]{"Small", "Medium", "Large"},
                        () -> config.headSize, v -> config.headSize = v, defaults.headSize))
                .add(SettingOption.choice("Waypoint Icon Size", "Size of waypoint icons and player heads assigned to waypoints on the bar.",
                        BetterLocatorBarClientConfig.IconSize.values(), new String[]{"Small", "Medium", "Large"},
                        () -> config.waypointIconSize, v -> config.waypointIconSize = v, defaults.waypointIconSize))
                .add(SettingOption.toggle("Dots Shrink With Distance", "Coloured dots get smaller the farther away they are,\nlike vanilla's locator bar. Icons and heads keep their size.",
                        () -> config.dotsShrinkWithDistance, v -> config.dotsShrinkWithDistance = v, defaults.dotsShrinkWithDistance))
                .add(SettingOption.toggle("Heads Fade With Distance", "Mob heads fade the farther away they are, down to 30%\nat the edge of their range, so nearer mobs stand out.\nNearer mobs are always drawn on top.",
                        () -> config.headsFadeWithDistance, v -> config.headsFadeWithDistance = v, defaults.headsFadeWithDistance)));

        SettingsPage entities = new SettingsPage(CLIENT, "Entities", "Players and mobs on the bar. Only affects your game.")
                .add(SettingOption.header("Players"))
                .add(SettingOption.toggle("Show Players", "Show other players on the bar.",
                        () -> !BetterLocatorBarServerConfig.locksPlayers() && config.showPlayers,
                        v -> config.showPlayers = v, defaults.showPlayers)
                        .lockedWhen(BetterLocatorBarServerConfig::locksPlayers))
                .add(SettingOption.toggle("Player Heads", "Draw player faces instead of coloured dots.",
                        () -> config.playerHeads, v -> config.playerHeads = v, defaults.playerHeads)
                        .lockedWhen(BetterLocatorBarServerConfig::locksPlayers))
                .add(SettingOption.toggle("Player Helmets", "Show equipped helmets on player heads when the player is loaded nearby.",
                        () -> config.playerHelmets, v -> config.playerHelmets = v, defaults.playerHelmets)
                        .lockedWhen(() -> BetterLocatorBarServerConfig.locksPlayers() || !config.playerHeads,
                                "Requires player heads and player tracking allowed by the server."))
                .add(SettingOption.toggle("Colored Outlines", "Draw a border around each player head in the player’s dot color.",
                        () -> config.playerHeadOutlines, v -> config.playerHeadOutlines = v, defaults.playerHeadOutlines)
                        .lockedWhen(BetterLocatorBarServerConfig::locksPlayers))
                .add(SettingOption.integer("Player Range (blocks)", "How far away you can track other players.\n" + PLAYER_RANGE_HELP,
                        0, 1024, () -> config.playerRange, v -> config.playerRange = v, defaults.playerRange)
                        //? if <1.21.11 {
                        /*.inlineNote(() -> BetterLocatorBarClient.missingServerTracking()
                                ? "Long-distance tracking requires Better Locator Bar on the server." : null)
                        *///?}
                        .lockedWhen(BetterLocatorBarServerConfig::locksPlayers)
                        .serverNote(() -> {
                            int limit = BetterLocatorBarServerConfig.syncedMaxPlayerRange();
                            return limit > 0 && !BetterLocatorBarServerConfig.locksPlayers()
                                    ? "Server limit: " + limit + " blocks\nThe slider shows your preference." : null;
                        }));
        entities.add(SettingOption.header("Tamed Animals"))
                .add(SettingOption.toggle("Show Tamed Animals", "Show your own tamed animals on the bar.",
                        () -> config.showTamed, v -> config.showTamed = v, defaults.showTamed))
                .add(SettingOption.integer("Tamed Range (blocks)", "How far away your tamed animals can be.",
                        0, 256, () -> config.tamedRange, v -> config.tamedRange = v, defaults.tamedRange))
                .add(SettingOption.toggle("Tamed Animal Heads", "Show your tamed animals as their mob head instead of a coloured dot.\nAnimals without a head stay a dot.",
                        () -> config.tamedHeads, v -> config.tamedHeads = v, defaults.tamedHeads))
                .add(SettingOption.toggle("Pet Collars", "Show dyed collars on your cat and wolf portraits.",
                        () -> config.petCollars, v -> config.petCollars = v, defaults.petCollars)
                        .lockedWhen(() -> !config.tamedHeads, "Enable Tamed Animal Heads first."))
                //? if >=1.21.11 {
                .add(SettingOption.toggle("Pet Armor", "Show armor on your wolves and nautiluses, horse armor and happy ghast harnesses. Horses and happy ghasts can also appear as passive mobs.",
                //?} else {
                /*.add(SettingOption.toggle("Horse Armor", "Show equipped armor on horse portraits. Horses can appear as passive mobs when the client cannot confirm ownership.",
                *///?}
                        () -> config.petArmor, v -> config.petArmor = v, defaults.petArmor)
                        .lockedWhen(() -> !config.tamedHeads && !config.passiveHeads, "Enable Tamed Animal Heads or Passive Mob Heads first."))
                .add(SettingOption.toggle("Colored Outlines", "Draw a green border around your tamed animal heads.",
                        () -> config.tamedHeadOutlines, v -> config.tamedHeadOutlines = v, defaults.tamedHeadOutlines))
                .add(SettingOption.header("Hostile Mobs"))
                .add(SettingOption.toggle("Show Hostile Mobs", "Show hostile mobs on the bar.",
                        () -> config.showHostile, v -> config.showHostile = v, defaults.showHostile))
                .add(MobFilterScreen.mode(() -> config.hostileFilterMode, v -> config.hostileFilterMode = v))
                .add(MobFilterScreen.list(true, () -> config.hostileFilterMode, () -> config.hostileMobList))
                .add(SettingOption.integer("Hostile Range (blocks)", "How far away hostile mobs can be.",
                        0, 256, () -> config.hostileRange, v -> config.hostileRange = v, defaults.hostileRange))
                .add(SettingOption.toggle("Hostile Mob Heads", "Show hostile mobs as their mob head instead of a coloured dot.\nMobs without a head stay a dot.",
                        () -> config.hostileHeads, v -> config.hostileHeads = v, defaults.hostileHeads))
                .add(SettingOption.toggle("Colored Outlines", "Draw a red border around hostile mob heads.",
                        () -> config.hostileHeadOutlines, v -> config.hostileHeadOutlines = v, defaults.hostileHeadOutlines))
                .add(SettingOption.header("Passive Mobs"))
                .add(SettingOption.toggle("Show Passive Mobs", "Show passive mobs (animals, villagers, golems, fish...) on the bar.\nYour own tamed animals use the tamed settings above.",
                        () -> config.showPassive, v -> config.showPassive = v, defaults.showPassive))
                .add(MobFilterScreen.mode(() -> config.passiveFilterMode, v -> config.passiveFilterMode = v))
                .add(MobFilterScreen.list(false, () -> config.passiveFilterMode, () -> config.passiveMobList))
                .add(SettingOption.integer("Passive Range (blocks)", "How far away passive mobs can be.",
                        0, 256, () -> config.passiveRange, v -> config.passiveRange = v, defaults.passiveRange))
                .add(SettingOption.toggle("Passive Mob Heads", "Show passive mobs as their mob head instead of a coloured dot.\nMobs without a head stay a dot.",
                        () -> config.passiveHeads, v -> config.passiveHeads = v, defaults.passiveHeads))
                .add(SettingOption.toggle("Colored Outlines", "Draw a yellow border around passive mob heads.",
                        () -> config.passiveHeadOutlines, v -> config.passiveHeadOutlines = v, defaults.passiveHeadOutlines));
        configPages.add(entities);

        configPages.add(new SettingsPage(CLIENT, "Waypoints", "Waypoints on the bar. Only affects your game.")
                .add(SettingOption.action("Waypoint Manager", "Manage local waypoints or view the active Xaero set. Edit Xaero waypoints in Xaero's Minimap.",
                        "Manage", () -> {
                            var client = Minecraft.getInstance();
                            client.gui.setScreen(new WaypointManagerScreen(client.gui.screen()));
                        }).lockedWhen(() -> Minecraft.getInstance().level == null, "Join a world to manage waypoints."))
                .add(SettingOption.toggle("Enable Waypoints", "Show waypoints and destinations on maps held in either hand. Map markers disappear when you put the map away. Bind Add Waypoint Here and Remove Waypoint in View in Controls.",
                        () -> config.waypointsEnabled, v -> config.waypointsEnabled = v, defaults.waypointsEnabled))
                .add(SettingOption.toggle("Prefer Own Waypoints", "Turn off to show Xaero's active waypoint set read-only. Local death tracking and cleanup pause while using Xaero. Without Xaero, local waypoints stay active.",
                        () -> config.preferOwnWaypoints, v -> config.preferOwnWaypoints = v, defaults.preferOwnWaypoints))
                .add(SettingOption.integer("Waypoint Range (blocks)", "How far away waypoints can be.\n0 means unlimited.",
                        0, 10000, () -> config.waypointRange, v -> config.waypointRange = v, defaults.waypointRange))
                .add(SettingOption.toggle("Create Death Waypoint", "Save a Latest Death skull even when waypoint display is off. Earlier markers remain as Old Death. Turning this off keeps existing markers.",
                        () -> config.deathWaypoint, v -> config.deathWaypoint = v, defaults.deathWaypoint))
                .add(SettingOption.toggle("Remove Death Waypoint on Arrival", "With waypoints enabled, remove Latest Death within 3 blocks in the same dimension. Hidden markers and Old Death waypoints are kept.",
                        () -> config.removeDeathWaypointOnArrival, v -> config.removeDeathWaypointOnArrival = v, defaults.removeDeathWaypointOnArrival)));
    }
}
