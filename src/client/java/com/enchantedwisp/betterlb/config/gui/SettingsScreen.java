//? if >=1.21.11 {
package com.enchantedwisp.betterlb.config.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public class SettingsScreen extends Screen {
    private static final int HEADER_HEIGHT = 34;
    private static final int FOOTER_HEIGHT = 36;
    private static final int LINE_COLOR = 0x40FFFFFF;

    private final Screen parent;
    private final List<SettingsPage> pages;
    private final BooleanSupplier saveAction;
    private boolean saveFailed;
    private final BooleanSupplier hasChanges;
    private Button applyButton;
    private final String version;

    private int selectedPage;
    private double sidebarScroll;
    private SettingsList optionsList;

    public SettingsScreen(Screen parent, Component title, String version, List<SettingsPage> pages,
                          BooleanSupplier hasChanges, BooleanSupplier saveAction) {
        super(title);
        this.parent = parent;
        this.version = version;
        this.pages = pages;
        this.saveAction = saveAction;
        this.hasChanges = hasChanges;
    }

    private int sidebarWidth() {
        return Math.max(110, Math.min(150, width / 4));
    }

    @Override
    protected void init() {
        int sidebarWidth = sidebarWidth();
        int panelX = sidebarWidth + 1;
        int panelWidth = width - panelX;
        int panelTop = HEADER_HEIGHT;
        int panelBottom = height - FOOTER_HEIGHT;

        addRenderableWidget(new Sidebar(0, panelTop, sidebarWidth, panelBottom - panelTop));

        if (!pages.isEmpty()) {
            for (SettingOption option : pages.get(selectedPage).options()) option.onChange(this::refreshApply);
            optionsList = addRenderableWidget(new SettingsList(minecraft, font, panelX, panelTop, panelWidth,
                    panelBottom - panelTop, pages.get(selectedPage)));
        }

        int buttonWidth = Math.min(100, (panelWidth - 16) / 3);
        int buttonX = panelX + (panelWidth - 3 * buttonWidth - 8) / 2;
        int buttonY = height - FOOTER_HEIGHT + (FOOTER_HEIGHT - 20) / 2;
        addRenderableWidget(Button.builder(Component.literal("Reset"), button -> resetPage())
                .bounds(buttonX, buttonY, buttonWidth, 20)
                .tooltip(Tooltip.create(Component.literal("Reset unlocked settings on this page to their defaults.")))
                .build()).active = !pages.isEmpty() && pages.get(selectedPage).options().stream()
                    .anyMatch(option -> !(option instanceof SettingOption.Header) && !option.locked());
        applyButton = addRenderableWidget(Button.builder(Component.literal("Apply"), button -> applyChanges())
                .bounds(buttonX + buttonWidth + 4, buttonY, buttonWidth, 20)
                .tooltip(Tooltip.create(Component.literal("Save changes on all pages and keep this screen open.")))
                .build());
        refreshApply();
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(buttonX + 2 * (buttonWidth + 4), buttonY, buttonWidth, 20)
                .build());
    }

    private boolean applyChanges() {
        saveFailed = !saveAction.getAsBoolean();
        pages.get(selectedPage).refreshValues();
        refreshApply();
        return !saveFailed;
    }

    private void refreshApply() {
        applyButton.active = hasChanges.getAsBoolean();
    }

    private void resetPage() {
        if (pages.isEmpty()) return;
        pages.get(selectedPage).reset();
        refreshPage();
    }

    protected final void refreshPage() {
        if (optionsList == null) return;
        double scroll = optionsList.scrollAmount();
        rebuildWidgets();
        optionsList.setScrollAmount(scroll);
    }

    private void selectPage(int index) {
        if (index == selectedPage) return;
        selectedPage = index;
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        if (applyChanges()) minecraft.gui.setScreen(parent);
    }

    @Override
    //? if >=26.4 {
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
    //?} else {
    /*public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
    *///?}
        int sidebarWidth = sidebarWidth();
        int top = HEADER_HEIGHT;
        int bottom = height - FOOTER_HEIGHT;
        graphics.fill(0, top, sidebarWidth, bottom, 0x70000000);
        graphics.fill(sidebarWidth + 1, top, width, bottom, 0x40000000);
        graphics.horizontalLine(0, width, top - 1, LINE_COLOR);
        graphics.horizontalLine(0, width, bottom, LINE_COLOR);
        graphics.verticalLine(sidebarWidth, top - 1, bottom, LINE_COLOR);
    }

    @Override
    //? if >=26.4 {
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
    //?} else {
    /*public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    *///?}
        int textY = (HEADER_HEIGHT - font.lineHeight) / 2;
        if (saveFailed && applyButton.active) {
            graphics.text(font, "Save failed. Check the log and retry.", 8, textY, 0xFFFF8080);
        } else {
            graphics.text(font, title, 8, textY, 0xFFFFFFFF);
        }
        if (!version.isEmpty()) {
            String text = "v" + version;
            graphics.text(font, text, width - 8 - font.width(text), textY, 0xFFA0A0A0);
        }
    }

    private final class Sidebar extends AbstractWidget {
        private static final int ROW = 16;

        private record Row(int page, String text, int top, int height) {
            boolean isDivider() {
                return page < 0;
            }
        }

        private final List<Row> rows = new ArrayList<>();
        private int contentHeight;

        private Sidebar(int x, int y, int width, int height) {
            super(x, y, width, height, Component.literal("Categories"));
            buildRows();
            clampScroll();
        }

        private void buildRows() {
            int y = 2;
            String group = null;
            for (int i = 0; i < pages.size(); i++) {
                SettingsPage page = pages.get(i);
                if (page.group() != null && !Objects.equals(page.group(), group)) {
                    group = page.group();
                    rows.add(new Row(-1, group, y, ROW));
                    y += ROW;
                }
                rows.add(new Row(i, page.name(), y, ROW));
                y += ROW;
            }
            contentHeight = y + 2;
        }

        private void clampScroll() {
            double max = Math.max(0, contentHeight - height);
            sidebarScroll = Math.max(0, Math.min(max, sidebarScroll));
        }

        @Override
        //? if >=26.4 {
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            int mouseY = graphics.mouseY();
        //?} else {
        /*protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        *///?}
            int left = getX();
            int right = getRight();
            graphics.enableScissor(left, getY(), right, getBottom());
            for (Row row : rows) {
                int top = getY() + row.top() - (int) sidebarScroll;
                if (top + row.height() < getY() || top > getBottom()) continue;

                if (row.isDivider()) {
                    int textWidth = font.width(row.text());
                    int center = left + width / 2;
                    int lineY = top + ROW / 2;
                    graphics.horizontalLine(left + 4, center - textWidth / 2 - 5, lineY, 0xA0FFFFFF);
                    graphics.horizontalLine(center + textWidth / 2 + 4, right - 5, lineY, 0xA0FFFFFF);
                    graphics.centeredText(font, row.text(), center, top + (ROW - font.lineHeight) / 2 + 1, 0xFFE0E0E0);
                    continue;
                }

                boolean selected = row.page() == selectedPage;
                boolean hovered = isHovered() && mouseY >= top && mouseY < top + row.height();
                if (selected) {
                    graphics.fill(left, top, right, top + row.height(), 0x80B07A1E);
                } else if (hovered) {
                    graphics.fill(left, top, right, top + row.height(), 0x30FFFFFF);
                }
                graphics.text(font, row.text(), left + 6, top + (ROW - font.lineHeight) / 2 + 1, selected ? 0xFFFFFFFF : 0xFFD0D0D0);

            }
            graphics.disableScissor();
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            double localY = event.y() - getY() + sidebarScroll;
            for (Row row : rows) {
                if (!row.isDivider() && localY >= row.top() && localY < row.top() + row.height()) {
                    selectPage(row.page());
                    return;
                }
            }
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
            if (!isMouseOver(mouseX, mouseY) || contentHeight <= height) return false;
            sidebarScroll -= scrollY * ROW;
            clampScroll();
            return true;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            if (!pages.isEmpty()) {
                output.add(NarratedElementType.TITLE, Component.literal("Category: " + pages.get(selectedPage).name()));
            }
        }
    }
}
//?} else {
/*package com.enchantedwisp.betterlb.config.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public class SettingsScreen extends Screen {
    private static final int HEADER_HEIGHT = 34;
    private static final int FOOTER_HEIGHT = 36;
    private static final int LINE_COLOR = 0x40FFFFFF;

    private final Screen parent;
    private final List<SettingsPage> pages;
    private final BooleanSupplier saveAction;
    private boolean saveFailed;
    private final BooleanSupplier hasChanges;
    private Button applyButton;
    private final String version;

    private int selectedPage;
    private double sidebarScroll;
    private SettingsList optionsList;

    public SettingsScreen(Screen parent, Component title, String version, List<SettingsPage> pages,
                          BooleanSupplier hasChanges, BooleanSupplier saveAction) {
        super(title);
        this.parent = parent;
        this.version = version;
        this.pages = pages;
        this.saveAction = saveAction;
        this.hasChanges = hasChanges;
    }

    private int sidebarWidth() {
        return Math.max(110, Math.min(150, width / 4));
    }

    @Override
    protected void init() {
        int sidebarWidth = sidebarWidth();
        int panelX = sidebarWidth + 1;
        int panelWidth = width - panelX;
        int panelTop = HEADER_HEIGHT;
        int panelBottom = height - FOOTER_HEIGHT;

        addRenderableWidget(new Sidebar(0, panelTop, sidebarWidth, panelBottom - panelTop));

        if (!pages.isEmpty()) {
            for (SettingOption option : pages.get(selectedPage).options()) option.onChange(this::refreshApply);
            optionsList = addRenderableWidget(new SettingsList(minecraft, font, panelX, panelTop, panelWidth,
                    panelBottom - panelTop, pages.get(selectedPage)));
        }

        int buttonWidth = Math.min(100, (panelWidth - 16) / 3);
        int buttonX = panelX + (panelWidth - 3 * buttonWidth - 8) / 2;
        int buttonY = height - FOOTER_HEIGHT + (FOOTER_HEIGHT - 20) / 2;
        addRenderableWidget(Button.builder(Component.literal("Reset"), button -> resetPage())
                .bounds(buttonX, buttonY, buttonWidth, 20)
                .tooltip(Tooltip.create(Component.literal("Reset unlocked settings on this page to their defaults.")))
                .build()).active = !pages.isEmpty() && pages.get(selectedPage).options().stream()
                    .anyMatch(option -> !(option instanceof SettingOption.Header) && !option.locked());
        applyButton = addRenderableWidget(Button.builder(Component.literal("Apply"), button -> applyChanges())
                .bounds(buttonX + buttonWidth + 4, buttonY, buttonWidth, 20)
                .tooltip(Tooltip.create(Component.literal("Save changes on all pages and keep this screen open.")))
                .build());
        refreshApply();
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(buttonX + 2 * (buttonWidth + 4), buttonY, buttonWidth, 20)
                .build());
    }

    private boolean applyChanges() {
        saveFailed = !saveAction.getAsBoolean();
        pages.get(selectedPage).refreshValues();
        refreshApply();
        return !saveFailed;
    }

    private void refreshApply() {
        applyButton.active = hasChanges.getAsBoolean();
    }

    private void resetPage() {
        if (pages.isEmpty()) return;
        pages.get(selectedPage).reset();
        refreshPage();
    }

    protected final void refreshPage() {
        if (optionsList == null) return;
        double scroll = optionsList.getScrollAmount();
        rebuildWidgets();
        optionsList.setScrollAmount(scroll);
    }

    private void selectPage(int index) {
        if (index == selectedPage) return;
        selectedPage = index;
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        if (applyChanges()) minecraft.gui.setScreen(parent);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int sidebarWidth = sidebarWidth();
        int top = HEADER_HEIGHT;
        int bottom = height - FOOTER_HEIGHT;
        graphics.fill(0, top, sidebarWidth, bottom, 0x70000000);
        graphics.fill(sidebarWidth + 1, top, width, bottom, 0x40000000);
        graphics.horizontalLine(0, width, top - 1, LINE_COLOR);
        graphics.horizontalLine(0, width, bottom, LINE_COLOR);
        graphics.verticalLine(sidebarWidth, top - 1, bottom, LINE_COLOR);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractBackground(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int textY = (HEADER_HEIGHT - font.lineHeight) / 2;
        if (saveFailed && applyButton.active) {
            graphics.text(font, "Save failed. Check the log and retry.", 8, textY, 0xFFFF8080);
        } else {
            graphics.text(font, title, 8, textY, 0xFFFFFFFF);
        }
        if (!version.isEmpty()) {
            String text = "v" + version;
            graphics.text(font, text, width - 8 - font.width(text), textY, 0xFFA0A0A0);
        }
    }

    private final class Sidebar extends AbstractWidget {
        private static final int ROW = 16;

        private record Row(int page, String text, int top, int height) {
            boolean isDivider() {
                return page < 0;
            }
        }

        private final List<Row> rows = new ArrayList<>();
        private int contentHeight;

        private Sidebar(int x, int y, int width, int height) {
            super(x, y, width, height, Component.literal("Categories"));
            buildRows();
            clampScroll();
        }

        private void buildRows() {
            int y = 2;
            String group = null;
            for (int i = 0; i < pages.size(); i++) {
                SettingsPage page = pages.get(i);
                if (page.group() != null && !Objects.equals(page.group(), group)) {
                    group = page.group();
                    rows.add(new Row(-1, group, y, ROW));
                    y += ROW;
                }
                rows.add(new Row(i, page.name(), y, ROW));
                y += ROW;
            }
            contentHeight = y + 2;
        }

        private void clampScroll() {
            double max = Math.max(0, contentHeight - height);
            sidebarScroll = Math.max(0, Math.min(max, sidebarScroll));
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int left = getX();
            int right = left + width;
            graphics.enableScissor(left, getY(), right, getY() + height);
            for (Row row : rows) {
                int top = getY() + row.top() - (int) sidebarScroll;
                if (top + row.height() < getY() || top > getY() + height) continue;

                if (row.isDivider()) {
                    int textWidth = font.width(row.text());
                    int center = left + width / 2;
                    int lineY = top + ROW / 2;
                    graphics.horizontalLine(left + 4, center - textWidth / 2 - 5, lineY, 0xA0FFFFFF);
                    graphics.horizontalLine(center + textWidth / 2 + 4, right - 5, lineY, 0xA0FFFFFF);
                    graphics.centeredText(font, row.text(), center, top + (ROW - font.lineHeight) / 2 + 1, 0xFFE0E0E0);
                    continue;
                }

                boolean selected = row.page() == selectedPage;
                boolean hovered = isHovered() && mouseY >= top && mouseY < top + row.height();
                if (selected) {
                    graphics.fill(left, top, right, top + row.height(), 0x80B07A1E);
                } else if (hovered) {
                    graphics.fill(left, top, right, top + row.height(), 0x30FFFFFF);
                }
                graphics.text(font, row.text(), left + 6, top + (ROW - font.lineHeight) / 2 + 1, selected ? 0xFFFFFFFF : 0xFFD0D0D0);

            }
            graphics.disableScissor();
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            double localY = mouseY - getY() + sidebarScroll;
            for (Row row : rows) {
                if (!row.isDivider() && localY >= row.top() && localY < row.top() + row.height()) {
                    selectPage(row.page());
                    return;
                }
            }
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
            if (!isMouseOver(mouseX, mouseY) || contentHeight <= height) return false;
            sidebarScroll -= scrollY * ROW;
            clampScroll();
            return true;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            if (!pages.isEmpty()) {
                output.add(NarratedElementType.TITLE, Component.literal("Category: " + pages.get(selectedPage).name()));
            }
        }
    }
}
*///?}
