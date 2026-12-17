package com.enchantedwisp.betterlb.client.core.waypoint.screen;

import com.enchantedwisp.betterlb.client.core.waypoint.icon.MobHeads;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.WaypointIcons;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
//? if <1.20.5 {
/*import net.minecraft.util.Mth;
*///?}

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

final class WaypointIconPickerScreen extends WaypointScreenBase {
    private enum Tab { ICONS, MAPS, MOBS, PLAYERS }

    private static final int CELL = 26;
    private final String current;
    private final int color;
    private final Consumer<String> onPick;
    private final List<String> items = new ArrayList<>();
    private Tab tab;
    private String playerName;
    private int revision;
    private int page;
    private int pages;
    private int capacity;
    private int columns;
    private int left;
    private int top;

    WaypointIconPickerScreen(Screen parent, String current, int color, Consumer<String> onPick) {
        super(parent, tr("icons.title"));
        this.current = current == null ? "" : current;
        this.color = color;
        this.onPick = onPick;
        if (WaypointIcons.isPlayer(current)) tab = Tab.PLAYERS;
        else if (WaypointIcons.isMap(current)) tab = Tab.MAPS;
        else tab = this.current.startsWith("mob:") ? Tab.MOBS : Tab.ICONS;
        playerName = tab == Tab.PLAYERS ? current.substring(WaypointIcons.PLAYER.length()) : "";
        page = -1;
    }

    @Override
    public void tick() {
        super.tick();
        if (revision != WaypointIcons.revision()) rebuildWidgets();
    }

    @Override
    protected void init() {
        revision = WaypointIcons.revision();
        columns = Math.clamp((width - 24) / CELL, 1, 10);
        left = (width - columns * CELL) / 2;
        top = tab == Tab.PLAYERS ? 80 : 54;
        capacity = columns * Math.max(1, (height - top - 36) / CELL);
        int center = width / 2;
        button(tr("icons.images"), center - 130, 26, 46, b -> switchTab(Tab.ICONS)).active = tab != Tab.ICONS;
        button(tr("icons.maps"), center - 80, 26, 44, b -> switchTab(Tab.MAPS)).active = tab != Tab.MAPS;
        button(tr("icons.mobs"), center - 32, 26, 44, b -> switchTab(Tab.MOBS)).active = tab != Tab.MOBS;
        button(tr("icons.players"), center + 16, 26, 56, b -> switchTab(Tab.PLAYERS)).active = tab != Tab.PLAYERS;
        button(tr("icons.dot"), center + 76, 26, 54, b -> pick(""));

        items.clear();
        if (tab == Tab.PLAYERS) {
            var box = new EditBox(font, center - 128, 53, 190, 20, tr("icons.name"));
            box.setMaxLength(16);
            box.setHint(tr("icons.name"));
            box.setValue(playerName);
            var use = button(tr("icons.use"), center + 66, 53, 62, b -> pick(WaypointIcons.PLAYER + playerName.trim()));
            use.active = !playerName.isBlank();
            box.setResponder(value -> {
                playerName = value;
                use.active = !value.isBlank();
            });
            addRenderableWidget(box);
            var connection = minecraft.getConnection();
            if (connection != null) {
                for (var info : connection.getOnlinePlayers()) {
                    items.add(WaypointIcons.PLAYER + info.getProfile().name());
                }
            }
            items.sort(String.CASE_INSENSITIVE_ORDER);
        } else if (tab == Tab.MOBS || tab == Tab.MAPS) {
            items.addAll(tab == Tab.MAPS ? WaypointIcons.availableMaps() : MobHeads.available());
            items.sort(Comparator.comparing(icon -> WaypointIcons.label(icon).getString(), String.CASE_INSENSITIVE_ORDER));
        } else {
            items.addAll(WaypointIcons.available());
        }

        pages = Math.max(1, (items.size() + capacity - 1) / capacity);
        if (page < 0) page = Math.max(0, items.indexOf(current)) / capacity;
        page = Math.min(page, pages - 1);
        for (int i = 0; i < visibleCount(); i++) {
            String item = items.get(page * capacity + i);
            Component label = WaypointIcons.label(item);
            var tooltip = tab == Tab.PLAYERS ? label : label.copy().append("\n" + item.substring(item.indexOf(':') + 1));
            addRenderableWidget(Button.builder(Component.empty(), b -> pick(item))
                .bounds(cellX(i) + 1, cellY(i) + 1, CELL - 2, CELL - 2)
                .tooltip(Tooltip.create(tooltip)).build());
        }
        int footer = height - 26;
        button(Component.literal("<"), center - 128, footer, 20, b -> { page--; rebuildWidgets(); }).active = page > 0;
        button(Component.literal(">"), center - 42, footer, 20, b -> { page++; rebuildWidgets(); }).active = page + 1 < pages;
        button(CommonComponents.GUI_CANCEL, center + 28, footer, 100, b -> onClose());
    }

    private void switchTab(Tab next) {
        tab = next;
        page = -1;
        rebuildWidgets();
    }

    private int visibleCount() {
        return Math.min(capacity, items.size() - page * capacity);
    }

    private int cellX(int index) {
        return left + index % columns * CELL;
    }

    private int cellY(int index) {
        return top + index / columns * CELL;
    }

    private void pick(String icon) {
        onPick.accept(icon);
        onClose();
    }

    @Override
    protected void drawContent(GuiGraphicsExtractor graphics) {
        for (int i = 0; i < visibleCount(); i++) {
            String icon = items.get(page * capacity + i);
            int x = cellX(i);
            int y = cellY(i);
            if (icon.equalsIgnoreCase(current)) graphics.outline(x, y, CELL, CELL, 0xFFFFC860);
            WaypointIcons.drawPreview(graphics, icon, color, x + 5, y + 5);
        }
        if (items.isEmpty()) graphics.centeredText(font, tr(tab == Tab.PLAYERS ? "icons.no_players" : "icons.empty"), width / 2, top + 8, MUTED);
        graphics.centeredText(font, (page + 1) + " / " + pages, width / 2 - 75, height - 20, MUTED);
    }
}
