package com.enchantedwisp.betterlb.config.gui;

import java.util.ArrayList;
import java.util.List;

public final class SettingsPage {
    private final String group;
    private final String name;
    private final String description;
    private final List<SettingOption> options = new ArrayList<>();

    public SettingsPage(String group, String name, String description) {
        this.group = group;
        this.name = name;
        this.description = description;
    }

    public SettingsPage add(SettingOption option) {
        options.add(option);
        return this;
    }

    public String group() {
        return group;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public List<SettingOption> options() {
        return options;
    }

    public void refreshValues() {
        options.forEach(SettingOption::refreshSavedValue);
    }

    public void reset() {
        for (SettingOption option : options) {
            if (!option.locked()) option.reset();
        }
    }
}
