package com.enchantedwisp.betterlb.client.core.waypoint.screen;

import com.enchantedwisp.betterlb.client.BetterLocatorBarClientSettings;
import com.enchantedwisp.betterlb.client.core.waypoint.Waypoint;
import com.enchantedwisp.betterlb.client.core.waypoint.WaypointSource;
import com.enchantedwisp.betterlb.client.core.waypoint.WaypointStore;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.WaypointIcons;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
//? if <1.20.5 {
/*import net.minecraft.util.Mth;
*///?}

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public final class WaypointManagerScreen extends WaypointScreenBase {
    private enum Sort { NAME, DISTANCE, ADDED }

    private static final int ROW = 26;
    private static final int TOP = 64;
    private static final String ALL = "*";
    private final List<Waypoint> rows = new ArrayList<>();
    private Waypoint reveal;
    private String filter;
    private Sort sort = Sort.NAME;
    private int page;
    private int pages;
    private int left;
    private int listWidth;
    private boolean failed;
    private boolean available;
    private boolean readOnly;

    public WaypointManagerScreen(Screen parent) {
        super(parent, tr("waypoints.title"));
    }

    private String dimension() {
        return minecraft.level.dimension().identifier().toString();
    }

    @Override
    protected void init() {
        var config = BetterLocatorBarClientSettings.get();
        available = WaypointSource.openManager(minecraft, config);
        readOnly = WaypointSource.usesXaero(config);
        listWidth = Math.min(width - 16, 420);
        left = (width - listWidth) / 2;
        int footer = height - 26;
        button(CommonComponents.GUI_DONE, left + listWidth - 90, footer, 90, b -> onClose());
        if (!available) return;

        var all = WaypointSource.all(minecraft, config);
        var dimensions = new LinkedHashSet<String>();
        dimensions.add(dimension());
        dimensions.add(ALL);
        for (var point : all) dimensions.add(point.dimension);
        var options = List.copyOf(dimensions);
        if (filter == null || !dimensions.contains(filter)) filter = dimension();

        rows.clear();
        for (var point : all) {
            if (ALL.equals(filter) || filter.equals(point.dimension)) rows.add(point);
        }
        switch (sort) {
            case NAME -> rows.sort(Comparator.comparing(point -> point.name, String.CASE_INSENSITIVE_ORDER));
            case DISTANCE -> rows.sort(Comparator.comparingDouble(this::distanceSquared));
            case ADDED -> { }
        }

        int filterWidth = listWidth - (readOnly ? 108 : 172);
        String label = ALL.equals(filter) ? tr("waypoints.all").getString() : dimensionName(filter);
        button(Component.literal(fit(label, filterWidth - 12)), left, 25, filterWidth, b -> {
            filter = options.get((options.indexOf(filter) + 1) % options.size());
            page = 0;
            rebuildWidgets();
        }).active = !readOnly;
        button(tr("waypoints.sort", tr("waypoints.sort." + sort.name().toLowerCase(Locale.ROOT))),
            left + filterWidth + 4, 25, 104, b -> {
                sort = Sort.values()[(sort.ordinal() + 1) % Sort.values().length];
                page = 0;
                rebuildWidgets();
            });
        if (!readOnly) button(tr("waypoints.add"), left + listWidth - 60, 25, 60, b -> {
            if (minecraft.player != null && minecraft.level != null) {
                var draft = WaypointStore.create(dimension(), minecraft.player.blockPosition());
                minecraft.gui.setScreen(new WaypointEditScreen(this, null, draft));
            }
        });

        pages = Math.max(1, (rows.size() + perPage() - 1) / perPage());
        if (reveal != null) {
            page = rows.indexOf(reveal) / perPage();
            reveal = null;
        }
        page = Math.clamp(page, 0, pages - 1);
        int right = left + listWidth - 3;
        for (int i = 0; !readOnly && i < visibleCount(); i++) {
            var point = rows.get(page * perPage() + i);
            int y = TOP + i * ROW + 3;
            var state = point.enabled ? tr("waypoints.shown").copy().withStyle(ChatFormatting.GREEN)
                : tr("waypoints.hidden").copy().withStyle(ChatFormatting.GRAY);
            button(state, right - 152, y, 54, b -> {
                var draft = point.copy();
                draft.enabled = !point.enabled;
                failed = !WaypointStore.commit(point, draft);
                rebuildWidgets();
            });
            button(tr("waypoints.edit"), right - 95, y, 40, b ->
                minecraft.gui.setScreen(new WaypointEditScreen(this, point, point.copy())));
            button(tr("waypoints.delete"), right - 52, y, 52, b ->
                minecraft.gui.setScreen(new ConfirmScreen(confirmed -> {
                    if (confirmed) failed = !WaypointStore.remove(point);
                    minecraft.gui.setScreen(this);
                }, tr("waypoints.confirm", point.name), Component.literal(details(point)))));
        }
        button(Component.literal("<"), left, footer, 20, b -> { page--; rebuildWidgets(); }).active = page > 0;
        button(Component.literal(">"), left + 86, footer, 20, b -> { page++; rebuildWidgets(); }).active = page + 1 < pages;
    }

    void saved(Waypoint point) {
        failed = false;
        if (!ALL.equals(filter)) filter = point.dimension;
        // The list can move after renaming or adding a waypoint.
        reveal = point;
    }

    private int perPage() {
        return Math.max(1, (height - 30 - TOP) / ROW);
    }

    private int visibleCount() {
        return Math.min(perPage(), rows.size() - page * perPage());
    }

    private double distanceSquared(Waypoint point) {
        if (minecraft.player == null || minecraft.level == null || !point.dimension.equals(dimension())) {
            return Double.POSITIVE_INFINITY;
        }
        var viewer = minecraft.player.position();
        return viewer.distanceToSqr(point.x + 0.5, point.hasY ? point.y : viewer.y, point.z + 0.5);
    }

    private String details(Waypoint point) {
        String coords = point.x + ", " + (point.hasY ? Integer.toString(point.y) : "?") + ", " + point.z;
        double distance = distanceSquared(point);
        if (Double.isFinite(distance)) coords += "   " + Math.round(Math.sqrt(distance)) + " m";
        if (ALL.equals(filter)) coords += "   " + dimensionName(point.dimension);
        return coords;
    }

    @Override
    protected void drawContent(GuiGraphicsExtractor graphics) {
        if (!available) {
            graphics.centeredText(font, Component.translatable("message.betterlb.waypoints_unavailable"), width / 2, TOP, ERROR);
            return;
        }
        if (failed) {
            graphics.centeredText(font, Component.translatable("message.betterlb.waypoint_save_failed"), width / 2, 50, ERROR);
        } else if (readOnly) {
            graphics.centeredText(font, tr("waypoints.xaero"), width / 2, 50, 0xFFFFC860);
        } else if (!BetterLocatorBarClientSettings.effective().waypointsEnabled) {
            graphics.centeredText(font, tr("waypoints.disabled"), width / 2, 50, 0xFFFFC860);
        }
        if (rows.isEmpty()) graphics.centeredText(font, tr("waypoints.empty"), width / 2, TOP + 12, MUTED);
        for (int i = 0; i < visibleCount(); i++) {
            var point = rows.get(page * perPage() + i);
            int y = TOP + i * ROW;
            int rowWidth = readOnly ? listWidth : listWidth - 158;
            graphics.fill(left, y, left + rowWidth, y + ROW - 1, i % 2 == 0 ? 0x30FFFFFF : 0x18FFFFFF);
            if (point.symbol != null) WaypointIcons.drawSymbol(graphics, point.symbol, point.color, left + 2, y + 5, 16);
            else WaypointIcons.drawPreview(graphics, point.icon, point.color, left + 2, y + 5);
            int space = rowWidth - 24;
            graphics.text(font, fit(point.name, space), left + 19, y + 3, point.enabled ? TEXT : MUTED);
            graphics.text(font, fit(details(point), space), left + 19, y + 14, MUTED);
        }
        graphics.centeredText(font, (page + 1) + " / " + pages, left + 53, height - 20, MUTED);
    }
}
