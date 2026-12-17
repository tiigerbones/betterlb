package com.enchantedwisp.betterlb.config.gui;

import com.enchantedwisp.betterlb.config.BetterLocatorBarClientConfig.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if <1.21.11 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
//? if >=26.1 {
import net.minecraft.world.entity.EntityTypes;
//?}
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.monster.Enemy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MobFilterScreen extends Screen {
    private record Entry(String id, String name) {}

    private final Screen parent;
    private final Set<String> original;
    private final Set<String> selected;
    private final List<Entry> entries = new ArrayList<>();
    private final List<String> matches = new ArrayList<>();
    private final boolean whitelist;
    private String query = "";
    private SettingsList rows;
    private Button toggleAll;
    private Button clear;

    public static SettingOption mode(Supplier<FilterMode> getter, Consumer<FilterMode> setter) {
        return SettingOption.choice("Filter Mode", "Blacklist hides the selected mobs. Whitelist shows only the selected mobs. Switching modes keeps the same list.",
            FilterMode.values(), new String[]{"Blacklist", "Whitelist"}, getter, setter, FilterMode.BLACKLIST);
    }

    public static SettingOption list(boolean hostile, Supplier<FilterMode> mode, Supplier<Set<String>> entries) {
        String name = hostile ? "Hostile Mob List" : "Passive Mob List";
        return new SettingOption(name, "Choose mob types by name or ID. This affects both dots and heads.") {
            @Override
            public Button createWidget(Font font, int width) {
                return Button.builder(Component.literal("Edit (" + entries.get().size() + ")"), button -> {
                    var client = Minecraft.getInstance();
                    client.gui.setScreen(new MobFilterScreen(client.gui.screen(), hostile, mode.get(), entries.get()));
                }).size(width, ROW_HEIGHT).tooltip(buildTooltip()).build();
            }

            @Override
            public void reset() {
                entries.get().clear();
            }

            @Override
            protected String defaultText() {
                return "Empty";
            }
        };
    }

    private MobFilterScreen(Screen parent, boolean hostile, FilterMode mode, Set<String> original) {
        super(Component.literal((hostile ? "Hostile Mob " : "Passive Mob ")
            + (mode == FilterMode.WHITELIST ? "Whitelist" : "Blacklist")));
        this.parent = parent;
        this.original = original;
        selected = new LinkedHashSet<>(original);
        whitelist = mode == FilterMode.WHITELIST;

        // Use the same classification as EntityTracker for loaded mobs, including custom mobs.
        var loaded = new IdentityHashMap<EntityType<?>, Boolean>();
        var level = Minecraft.getInstance().level;
        if (level != null) {
            for (var entity : level.entitiesForRendering()) {
                if (entity instanceof Mob mob) loaded.put(mob.getType(), mob instanceof Enemy);
            }
        }

        // Keep entries from temporarily absent mods visible so they can still be removed.
        Set<String> missing = new LinkedHashSet<>(selected);
        for (var type : BuiltInRegistries.ENTITY_TYPE) {
            String id = EntityType.getKey(type).toString();
            if (!missing.remove(id)) {
                //? if >=26.1 {
                if (type == EntityTypes.PLAYER || type == EntityTypes.ARMOR_STAND || type == EntityTypes.MANNEQUIN) continue;
                //?} else if >=1.21.11 {
                /*if (type == EntityType.PLAYER || type == EntityType.ARMOR_STAND || type == EntityType.MANNEQUIN) continue;
                *///?} else {
                /*if (type == EntityType.PLAYER || type == EntityType.ARMOR_STAND) continue;
                *///?}
                if (type.getCategory() == MobCategory.MISC && !loaded.containsKey(type) && !DefaultAttributes.hasSupplier(type)) continue;
                if (loaded.getOrDefault(type, defaultHostile(type)) != hostile) continue;
            }
            entries.add(new Entry(id, type.getDescription().getString()));
        }
        for (String id : missing) entries.add(new Entry(id, id));
        entries.sort(Comparator.comparing(Entry::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Entry::id));
    }

    private static boolean defaultHostile(EntityType<?> type) {
        // These spawn in the monster category but do not implement Enemy.
        //? if >=26.1 {
        return type.getCategory() == MobCategory.MONSTER && type != EntityTypes.CAMEL_HUSK
            && type != EntityTypes.SULFUR_CUBE && type != EntityTypes.ZOMBIE_HORSE && type != EntityTypes.ZOMBIE_NAUTILUS;
        //?} else if >=1.21.11 {
        /*return type.getCategory() == MobCategory.MONSTER && type != EntityType.CAMEL_HUSK
            && type != EntityType.ZOMBIE_HORSE && type != EntityType.ZOMBIE_NAUTILUS;
        *///?} else {
        /*return type.getCategory() == MobCategory.MONSTER && type != EntityType.ZOMBIE_HORSE;
        *///?}
    }

    @Override
    protected void init() {
        int center = width / 2;
        int panel = Math.min(420, width - 20);
        addRenderableWidget(new StringWidget(width, 18, title, font)).setY(4);
        int left = center - panel / 2;
        EditBox search = new EditBox(font, left, 26, panel - 86, 20, Component.literal("Search mobs"));
        search.setHint(Component.literal("Search by mob name or ID"));
        search.setMaxLength(128);
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            showResults();
        });
        addRenderableWidget(search);
        setInitialFocus(search);
        toggleAll = addRenderableWidget(Button.builder(Component.literal("Toggle All"), button -> {
            if (selected.containsAll(matches)) selected.removeAll(matches);
            else selected.addAll(matches);
            refreshResults();
        }).bounds(left + panel - 80, 26, 80, 20)
            .tooltip(Tooltip.create(Component.literal("Select all matching mobs, or deselect them if all are selected.")))
            .build());
        int footer = height - 27;
        clear = addRenderableWidget(Button.builder(clearLabel(), button -> {
            selected.clear();
            refreshResults();
        }).bounds(center - 136, footer, 92, 20)
            .tooltip(Tooltip.create(Component.literal("Clear all selections, including mobs outside the search.")))
            .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
            .bounds(center - 40, footer, 86, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            original.clear();
            original.addAll(selected);
            onClose();
        }).bounds(center + 50, footer, 86, 20).build());
        rows = null;
        showResults();
    }

    private Component clearLabel() {
        return Component.literal("Clear (" + selected.size() + ")");
    }

    private void refreshResults() {
        //? if >=1.21.11 {
        double scroll = rows.scrollAmount();
        //?} else {
        /*double scroll = rows.getScrollAmount();
        *///?}
        showResults();
        rows.setScrollAmount(scroll);
    }

    private void showResults() {
        if (rows != null) removeWidget(rows);
        matches.clear();
        String filter = query.strip().toLowerCase(Locale.ROOT);
        SettingsPage page = new SettingsPage("", "", whitelist
            ? "Only mobs set to ON appear on the bar." : "Mobs set to ON are hidden from the bar.");
        for (Entry entry : entries) {
            if (!entry.name().toLowerCase(Locale.ROOT).contains(filter) && !entry.id().contains(filter)) continue;
            matches.add(entry.id());
            page.add(SettingOption.toggle(entry.name(), entry.id(), () -> selected.contains(entry.id()), checked -> {
                if (checked) selected.add(entry.id());
                else selected.remove(entry.id());
                refreshCount();
            }, false));
        }
        toggleAll.active = !matches.isEmpty();
        if (matches.isEmpty()) page.add(SettingOption.header("No matching mobs"));
        int panel = Math.min(440, width);
        rows = addRenderableWidget(new SettingsList(minecraft, font, (width - panel) / 2, 50, panel, height - 84, page));
        refreshCount();
    }

    private void refreshCount() {
        clear.active = !selected.isEmpty();
        clear.setMessage(clearLabel());
    }

    //? if <1.21.11 {
    /*@Override
    public void tick() {
        super.tick();
        if (getFocused() instanceof EditBox search) search.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractBackground(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    *///?}
    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
