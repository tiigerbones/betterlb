//? if >=1.21.11 {
package com.enchantedwisp.betterlb.config.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class SettingsList extends ContainerObjectSelectionList<SettingsList.Row> {
    private static final int OPTION_HEIGHT = 24;
    private static final int HEADER_HEIGHT = 22;

    private final Font font;

    public SettingsList(Minecraft minecraft, Font font, int x, int y, int width, int height, SettingsPage page) {
        super(minecraft, width, height, y, OPTION_HEIGHT);
        this.font = font;
        updateSizeAndPosition(width, height, x, y);

        String description = page.description();
        if (description != null && !description.isEmpty()) {
            DescriptionRow row = new DescriptionRow(Component.literal(description));
            addEntry(row, row.lines.size() * font.lineHeight + 10);
        }

        int index = 0;
        for (SettingOption option : page.options()) {
            if (option instanceof SettingOption.Header header) {
                addEntry(new HeaderRow(Component.literal(header.name)), HEADER_HEIGHT);
                index = 0;
            } else {
                addEntry(new OptionRow(option, option.createWidget(font, option.controlWidth()), index++ % 2 == 0), OPTION_HEIGHT);
            }
        }
    }

    @Override
    public int getRowWidth() {
        return Math.max(160, width - 20);
    }

    @Override
    protected int scrollBarX() {
        // Keep the whole thumb inside the list's mouse bounds, even with full-width rows.
        //? if >=26.1 {
        return getRight() - scrollbarWidth() - 2;
        //?} else {
        /*return getRight() - SCROLLBAR_WIDTH - 2;
        *///?}
    }

    @Override
    protected void extractListBackground(GuiGraphicsExtractor graphics) {
    }

    @Override
    protected void extractListSeparators(GuiGraphicsExtractor graphics) {
    }

    public abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
    }

    private final class DescriptionRow extends Row {
        private final List<FormattedCharSequence> lines;

        private DescriptionRow(Component text) {
            this.lines = font.split(text.copy().withStyle(ChatFormatting.AQUA), Math.max(100, getRowWidth() - 16));
        }

        @Override
        //? if >=26.4 {
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
        //?} else {
        /*public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
        *///?}
            int y = getContentY() + 4;
            for (FormattedCharSequence line : lines) {
                graphics.text(font, line, getContentX() + 6, y, 0xFFFFFFFF);
                y += font.lineHeight;
            }
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    private final class HeaderRow extends Row {
        private final Component text;

        private HeaderRow(Component text) {
            this.text = text.copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        }

        @Override
        //? if >=26.4 {
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
        //?} else {
        /*public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
        *///?}
            int textY = getContentY() + getContentHeight() - font.lineHeight - 3;
            graphics.text(font, text, getContentX() + 6, textY, 0xFFFFFFFF);
            graphics.horizontalLine(getContentX() + 6, getContentRight() - 4, getContentBottom() - 1, 0x60FFC860);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    private final class OptionRow extends Row {
        private final SettingOption option;
        private final AbstractWidget widget;
        private final boolean striped;
        private final Component name;

        private OptionRow(SettingOption option, AbstractWidget widget, boolean striped) {
            this.option = option;
            this.widget = widget;
            option.refresh(widget);
            this.striped = striped;
            this.name = Component.literal(option.name);
        }

        @Override
        //? if >=26.4 {
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            int mouseX = graphics.mouseX();
            int mouseY = graphics.mouseY();
        //?} else {
        /*public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
        *///?}
            int left = getContentX();
            int right = getContentRight();
            int top = getContentY();
            int height = getContentHeight();

            if (striped) {
                graphics.fill(left, top, right, top + height, 0x18FFFFFF);
            }

            option.refresh(widget);
            widget.setX(right - widget.getWidth() - 4);
            widget.setY(top + (height - widget.getHeight()) / 2);

            int nameWidth = widget.getX() - left - 16;
            String shown = font.plainSubstrByWidth(option.name, nameWidth);
            int nameColor = option.locked() ? 0xFF808080 : 0xFFFFFFFF;
            graphics.text(font, shown.equals(option.name) ? name : Component.literal(shown + "..."), left + 6, top + (height - font.lineHeight) / 2 + 1, nameColor);

            //? if >=26.4 {
            widget.extractRenderState(graphics);
            //?} else {
            /*widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
            *///?}

            if (hovered && !widget.isMouseOver(mouseX, mouseY) && mouseX < widget.getX()) {
                graphics.setTooltipForNextFrame(font.split(option.tooltipText(), 220), mouseX, mouseY);
            }
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of(widget);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(widget);
        }
    }
}
//?} else {
/*package com.enchantedwisp.betterlb.config.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class SettingsList extends ContainerObjectSelectionList<SettingsList.Row> {
    private static final int OPTION_HEIGHT = 24;
    private static final int DESCRIPTION_LINES_PER_ROW = 2;

    private final Font font;

    public SettingsList(Minecraft minecraft, Font font, int x, int y, int width, int height, SettingsPage page) {
        super(minecraft, width, height, y, y + height, OPTION_HEIGHT);
        this.font = font;
        setLeftPos(x);
        setRenderBackground(false);
        setRenderTopAndBottom(false);
        setRenderSelection(false);

        String description = page.description();
        if (description != null && !description.isEmpty()) {
            addTextRows(description, ChatFormatting.AQUA);
        }

        int index = 0;
        for (SettingOption option : page.options()) {
            if (option instanceof SettingOption.Header header) {
                addEntry(new HeaderRow(Component.literal(header.name)));
                index = 0;
            } else {
                addEntry(new OptionRow(option, option.createWidget(font, option.controlWidth()), index++ % 2 == 0));
                String note = option.inlineNote.get();
                if (note != null) addTextRows(note, ChatFormatting.GRAY);
            }
        }
    }

    private void addTextRows(String text, ChatFormatting color) {
        List<FormattedCharSequence> lines = font.split(
            Component.literal(text).withStyle(color), Math.max(100, getRowWidth() - 16));
        for (int i = 0; i < lines.size(); i += DESCRIPTION_LINES_PER_ROW) {
            addEntry(new DescriptionRow(lines.subList(i, Math.min(lines.size(), i + DESCRIPTION_LINES_PER_ROW))));
        }
    }

    @Override
    public int getRowWidth() {
        return Math.max(160, width - 20);
    }

    @Override
    protected int getScrollbarPosition() {
        // Leave the six-pixel thumb inside the list's mouse bounds.
        return x1 - 8;
    }

    @Override
    protected void updateScrollingState(double mouseX, double mouseY, int button) {
        // A previous slider drag must not consume the scrollbar's drag events.
        setDragging(false);
        super.updateScrollingState(mouseX, mouseY, button);
    }

    public abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
    }

    private final class DescriptionRow extends Row {
        private final List<FormattedCharSequence> lines;

        private DescriptionRow(List<FormattedCharSequence> lines) {
            this.lines = lines;
        }

        @Override
        public void render(GuiGraphicsExtractor graphics, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean hovered, float partialTick) {
            int y = top + 2;
            for (FormattedCharSequence line : lines) {
                graphics.text(font, line, left + 6, y, 0xFFFFFFFF);
                y += font.lineHeight;
            }
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    private final class HeaderRow extends Row {
        private final Component text;

        private HeaderRow(Component text) {
            this.text = text.copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        }

        @Override
        public void render(GuiGraphicsExtractor graphics, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean hovered, float partialTick) {
            int textY = top + height - font.lineHeight - 3;
            graphics.text(font, text, left + 6, textY, 0xFFFFFFFF);
            graphics.horizontalLine(left + 6, left + width - 4, top + height - 1, 0x60FFC860);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }

    private final class OptionRow extends Row {
        private final SettingOption option;
        private final AbstractWidget widget;
        private final boolean striped;
        private final Component name;

        private OptionRow(SettingOption option, AbstractWidget widget, boolean striped) {
            this.option = option;
            this.widget = widget;
            option.refresh(widget);
            this.striped = striped;
            this.name = Component.literal(option.name);
        }

        @Override
        public void render(GuiGraphicsExtractor graphics, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean hovered, float partialTick) {
            int right = left + width;

            if (striped) {
                graphics.fill(left, top, right, top + height, 0x18FFFFFF);
            }

            option.refresh(widget);
            widget.setX(right - widget.getWidth() - 4);
            widget.setY(top + (height - widget.getHeight()) / 2);

            int nameWidth = widget.getX() - left - 16;
            String shown = font.plainSubstrByWidth(option.name, nameWidth);
            int nameColor = option.locked() ? 0xFF808080 : 0xFFFFFFFF;
            graphics.text(font, shown.equals(option.name) ? name : Component.literal(shown + "..."), left + 6, top + (height - font.lineHeight) / 2 + 1, nameColor);

            widget.extractRenderState(graphics, mouseX, mouseY, partialTick);

            if (hovered && !widget.isMouseOver(mouseX, mouseY) && mouseX < widget.getX() && minecraft.screen != null) {
                minecraft.screen.setTooltipForNextRenderPass(font.split(option.tooltipText(), 220));
            }
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of(widget);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(widget);
        }
    }
}
*///?}
