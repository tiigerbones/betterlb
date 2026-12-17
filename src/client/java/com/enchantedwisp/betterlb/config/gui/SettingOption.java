package com.enchantedwisp.betterlb.config.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public abstract class SettingOption {
    public static final int ROW_HEIGHT = 20;
    private Runnable onChange = () -> {};
    private Runnable afterSave = () -> {};

    void refreshSavedValue() {
        afterSave.run();
    }

    protected final void afterSave(Runnable refresh) {
        afterSave = refresh;
    }

    void onChange(Runnable listener) {
        onChange = listener;
    }

    protected final void changed() {
        onChange.run();
    }

    protected final String name;
    protected final String tooltip;
    private BooleanSupplier locked = () -> false;
    private String lockReason;
    private Supplier<String> serverNote = () -> null;
    //? if <1.21.11 {
    /*Supplier<String> inlineNote = () -> null;

    public SettingOption inlineNote(Supplier<String> note) {
        inlineNote = note;
        return this;
    }
    *///?}
    private String shownState;

    protected SettingOption(String name, String tooltip) {
        this.name = name;
        this.tooltip = tooltip;
    }

    /** Greys the control out with a "Set by server" tooltip while the server decides this setting. */
    public SettingOption lockedWhen(BooleanSupplier locked) {
        return lockedWhen(locked, "Set by server");
    }

    public SettingOption lockedWhen(BooleanSupplier locked, String reason) {
        this.locked = locked;
        this.lockReason = reason;
        return this;
    }

    /** An extra tooltip line about a server limit that still leaves the setting editable; null for none. */
    public SettingOption serverNote(Supplier<String> note) {
        this.serverNote = note;
        return this;
    }

    public boolean locked() {
        return locked.getAsBoolean();
    }

    /** Called every frame by the settings list: keeps the control's enabled state and tooltip in step with the server. */
    public void refresh(AbstractWidget widget) {
        boolean isLocked = locked();
        String state = isLocked ? "locked" : serverNote.get();
        widget.active = !isLocked;
        if (!Objects.equals(state, shownState)) {
            shownState = state;
            widget.setTooltip(buildTooltip());
        }
    }

    public int controlWidth() {
        return 120;
    }

    public abstract AbstractWidget createWidget(Font font, int width);

    public abstract void reset();

    protected abstract String defaultText();

    protected Tooltip buildTooltip() {
        return Tooltip.create(tooltipText());
    }

    public Component tooltipText() {
        MutableComponent text = Component.empty();
        if (locked()) {
            text.append(Component.literal(lockReason).withStyle(ChatFormatting.RED)).append("\n\n");
        }
        String note = serverNote.get();
        if (note != null) {
            text.append(Component.literal(note).withStyle(ChatFormatting.YELLOW)).append("\n\n");
        }
        if (tooltip != null && !tooltip.isEmpty()) text.append(Component.literal(tooltip));
        String value = defaultText();
        if (!value.isEmpty()) {
            if (tooltip != null && !tooltip.isEmpty()) text.append("\n\n");
            text.append(Component.literal("Default: " + value).withStyle(ChatFormatting.GRAY));
        }
        return text;
    }

    public static SettingOption action(String name, String tooltip, String label, Runnable action) {
        return new SettingOption(name, tooltip) {
            @Override
            public AbstractWidget createWidget(Font font, int width) {
                return Button.builder(Component.literal(label), button -> {
                    if (!locked()) action.run();
                }).size(width, ROW_HEIGHT).tooltip(buildTooltip()).build();
            }

            @Override
            public void reset() {}

            @Override
            protected String defaultText() {
                return "";
            }
        };
    }

    public static SettingOption header(String title) {
        return new Header(title);
    }

    public static SettingOption toggle(String name, String tooltip, BooleanSupplier getter, Consumer<Boolean> setter, boolean defaultValue) {
        return new Toggle(name, tooltip, getter, setter, defaultValue);
    }

    /** A button that cycles through an enum's values, shown with the given labels (one per value, in order). */
    public static <E extends Enum<E>> SettingOption choice(String name, String tooltip, E[] values, String[] labels,
                                                          Supplier<E> getter, Consumer<E> setter, E defaultValue) {
        return new Choice<>(name, tooltip, values, labels, getter, setter, defaultValue);
    }

    public static SettingOption number(String name, String tooltip, double min, double max, DoubleSupplier getter, DoubleConsumer setter, double defaultValue) {
        return new NumberSlider(name, tooltip, min, max, autoStep(max - min), getter, setter, defaultValue);
    }

    public static SettingOption integer(String name, String tooltip, int min, int max, IntSupplier getter, IntConsumer setter, int defaultValue) {
        int step = max - min >= 1024 ? 16 : 1;
        return new NumberSlider(name, tooltip, min, max, step, getter::getAsInt, v -> setter.accept((int) Math.round(v)), defaultValue);
    }

    private static double autoStep(double range) {
        if (range <= 2.0) return 0.01;
        if (range <= 12.0) return 0.05;
        if (range <= 40.0) return 0.1;
        if (range <= 150.0) return 1.0;
        if (range <= 1000.0) return 5.0;
        return 10.0;
    }

    static String formatNumber(double value) {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    public static final class Header extends SettingOption {
        private Header(String title) {
            super(title, null);
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            Component text = Component.literal(name).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
            return new StringWidget(width, ROW_HEIGHT, text, font);
        }

        @Override
        public void reset() {
        }

        @Override
        protected String defaultText() {
            return "";
        }
    }

    public static final class Toggle extends SettingOption {
        private final BooleanSupplier getter;
        private final Consumer<Boolean> setter;
        private final boolean defaultValue;

        private Toggle(String name, String tooltip, BooleanSupplier getter, Consumer<Boolean> setter, boolean defaultValue) {
            super(name, tooltip);
            this.getter = getter;
            this.setter = setter;
            this.defaultValue = defaultValue;
        }

        @Override
        public int controlWidth() {
            return 60;
        }

        private Component label() {
            return getter.getAsBoolean()
                    ? CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN)
                    : CommonComponents.OPTION_OFF.copy().withStyle(ChatFormatting.RED);
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            return Button.builder(label(), button -> {
                        if (locked()) return;
                        setter.accept(!getter.getAsBoolean());
                        changed();
                        button.setMessage(label());
                    })
                    .size(width, ROW_HEIGHT)
                    .tooltip(buildTooltip())
                    .build();
        }

        @Override
        public void reset() {
            setter.accept(defaultValue);
        }

        @Override
        protected String defaultText() {
            return defaultValue ? "ON" : "OFF";
        }
    }

    public static final class Choice<E extends Enum<E>> extends SettingOption {
        private final E[] values;
        private final String[] labels;
        private final Supplier<E> getter;
        private final Consumer<E> setter;
        private final E defaultValue;

        private Choice(String name, String tooltip, E[] values, String[] labels, Supplier<E> getter, Consumer<E> setter, E defaultValue) {
            super(name, tooltip);
            this.values = values;
            this.labels = labels;
            this.getter = getter;
            this.setter = setter;
            this.defaultValue = defaultValue;
        }

        @Override
        public int controlWidth() {
            return 80;
        }

        private Component label() {
            return Component.literal(labels[getter.get().ordinal()]).withStyle(locked() ? ChatFormatting.GRAY : ChatFormatting.AQUA);
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            Button choice = Button.builder(label(), button -> {
                        if (locked()) return;
                        setter.accept(values[(getter.get().ordinal() + 1) % values.length]);
                        changed();
                        button.setMessage(label());
                    })
                    .size(width, ROW_HEIGHT)
                    .tooltip(buildTooltip())
                    .build();
            afterSave(() -> choice.setMessage(label()));
            return choice;
        }

        @Override
        public void reset() {
            setter.accept(defaultValue);
        }

        @Override
        protected String defaultText() {
            return labels[defaultValue.ordinal()];
        }
    }

    public static final class NumberSlider extends SettingOption {
        private final double min;
        private final double max;
        private final double step;
        private final DoubleSupplier getter;
        private final DoubleConsumer setter;
        private final double defaultValue;

        private NumberSlider(String name, String tooltip, double min, double max, double step,
                       DoubleSupplier getter, DoubleConsumer setter, double defaultValue) {
            super(name, tooltip);
            this.min = min;
            this.max = max;
            this.step = step;
            this.getter = getter;
            this.setter = setter;
            this.defaultValue = defaultValue;
        }

        @Override
        public AbstractWidget createWidget(Font font, int width) {
            Slider slider = new Slider(width);
            afterSave(slider::readValue);
            slider.setTooltip(buildTooltip());
            return slider;
        }

        @Override
        public void reset() {
            setter.accept(defaultValue);
        }

        @Override
        protected String defaultText() {
            return formatNumber(defaultValue);
        }

        private double clamp(double v) {
            return Math.max(min, Math.min(max, v));
        }

        private final class Slider extends AbstractSliderButton {
            private double current;

            private Slider(int width) {
                super(0, 0, width, ROW_HEIGHT, Component.empty(), 0.0);
                readValue();
            }

            private void readValue() {
                this.current = clamp(getter.getAsDouble());
                this.value = max > min ? (current - min) / (max - min) : 0.0;
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.literal(formatNumber(current)).withStyle(ChatFormatting.AQUA));
            }

            @Override
            protected void applyValue() {
                // A sync can lock a slider while the mouse is still dragging it.
                if (NumberSlider.this.locked()) {
                    readValue();
                    return;
                }
                double raw = min + value * (max - min);
                double snapped = min + Math.round((raw - min) / step) * step;
                if (value >= 1.0) snapped = max;
                current = clamp(snapped);
                setter.accept(current);
                changed();
            }
        }
    }
}
