package com.enchantedwisp.betterlb.client.core.waypoint.screen;

import com.enchantedwisp.betterlb.client.core.waypoint.Waypoint;
import com.enchantedwisp.betterlb.client.core.waypoint.WaypointStore;
import com.enchantedwisp.betterlb.client.core.waypoint.icon.WaypointIcons;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

final class WaypointEditScreen extends WaypointScreenBase {
    private static final int WIDTH = 252;
    private static final int[] COLORS = {
        0xFFFFFF, 0xAAAAAA, 0x555555, 0x000000, 0xFF5555, 0xAA0000, 0xFFAA00, 0xFFFF55,
        0x55FF55, 0x00AA00, 0x55FFFF, 0x00AAAA, 0x5555FF, 0x0000AA, 0xFF55FF, 0xAA00AA
    };

    private final WaypointManagerScreen manager;
    private final Waypoint original;
    private final Waypoint draft;
    private String x;
    private String y;
    private String z;
    private Component error;

    WaypointEditScreen(WaypointManagerScreen manager, Waypoint original, Waypoint draft) {
        super(manager, tr(original == null ? "edit.new" : "edit.title"));
        this.manager = manager;
        this.original = original;
        this.draft = draft;
        x = Integer.toString(draft.x);
        y = Integer.toString(draft.y);
        z = Integer.toString(draft.z);
    }

    private int top() {
        return Math.max(28, (height - 204) / 2);
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = top();
        EditBox name = new EditBox(font, left, top + 12, WIDTH, 20, tr("edit.name"));
        name.setMaxLength(Math.max(64, draft.name.length()));
        name.setValue(draft.name);
        name.setResponder(value -> draft.name = value);
        addRenderableWidget(name);
        setInitialFocus(name);

        coordinate(left, top + 50, "X", x, value -> x = value);
        coordinate(left + 85, top + 50, "Y", y, value -> y = value);
        coordinate(left + 170, top + 50, "Z", z, value -> z = value);
        button(tr("edit.here"), left, top + 76, WIDTH, b -> {
            if (minecraft.player == null) return;
            var pos = minecraft.player.blockPosition();
            x = Integer.toString(pos.getX());
            y = Integer.toString(pos.getY());
            z = Integer.toString(pos.getZ());
            error = null;
            rebuildWidgets();
        }).active = minecraft.level != null && draft.dimension.equals(minecraft.level.dimension().identifier().toString());

        button(tr("edit.color"), left, top + 102, 110, b -> {
            int next = 0;
            for (int i = 0; i < COLORS.length; i++) {
                if ((draft.color & 0xFFFFFF) == COLORS[i]) {
                    next = (i + 1) % COLORS.length;
                    break;
                }
            }
            draft.color = 0xFF000000 | COLORS[next];
        });
        button(tr("edit.icon"), left, top + 128, 110, b ->
            minecraft.gui.setScreen(new WaypointIconPickerScreen(this, draft.icon, draft.color, icon -> draft.icon = icon)));
        button(tr("edit.save"), left, top + 184, 124, b -> save());
        button(CommonComponents.GUI_CANCEL, left + 128, top + 184, 124, b -> onClose());
    }

    private void coordinate(int left, int top, String label, String value, Consumer<String> setter) {
        var box = new EditBox(font, left, top, 82, 20, Component.literal(label));
        box.setMaxLength(11);
        box.setValue(value);
        box.setResponder(text -> {
            setter.accept(text);
            error = null;
            box.setTextColor(parse(text) == null ? ERROR : TEXT);
        });
        box.setTextColor(parse(value) == null ? ERROR : TEXT);
        addRenderableWidget(box);
    }

    private static Integer parse(String value) {
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private void save() {
        Integer px = parse(x), py = parse(y), pz = parse(z);
        if (px == null || py == null || pz == null) {
            error = tr("edit.invalid");
            return;
        }
        draft.name = draft.name.isBlank() ? tr("edit.unnamed").getString() : draft.name.trim();
        draft.x = px;
        draft.y = py;
        draft.z = pz;
        if (!WaypointStore.commit(original, draft)) {
            error = Component.translatable("message.betterlb.waypoint_save_failed");
            return;
        }
        manager.saved(draft);
        onClose();
    }

    @Override
    protected void drawContent(GuiGraphicsExtractor graphics) {
        int left = (width - WIDTH) / 2;
        int top = top();
        graphics.text(font, tr("edit.name"), left, top, MUTED);
        graphics.text(font, tr("edit.coordinates"), left, top + 38, MUTED);
        graphics.fill(left + 118, top + 103, left + 136, top + 121, 0xFF000000 | draft.color);
        graphics.outline(left + 118, top + 103, 18, 18, MUTED);
        graphics.text(font, String.format("#%06X", draft.color & 0xFFFFFF), left + 143, top + 108, TEXT);
        WaypointIcons.drawPreview(graphics, draft.icon, draft.color, left + 119, top + 130);
        graphics.text(font, fit(WaypointIcons.label(draft.icon).getString(), WIDTH - 143), left + 143, top + 134, TEXT);
        graphics.text(font, fit(dimensionName(draft.dimension), WIDTH), left, top + 155, MUTED);
        if (error != null) graphics.centeredText(font, error, width / 2, top + 170, ERROR);
    }
}
