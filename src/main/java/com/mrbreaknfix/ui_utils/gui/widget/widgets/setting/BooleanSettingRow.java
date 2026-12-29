/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file BooleanSettingRow.java
 */
package com.mrbreaknfix.ui_utils.gui.widget.widgets.setting;

import java.util.function.Consumer;
import java.util.function.Supplier;

import com.mrbreaknfix.ui_utils.gui.GuiTheme;
import com.mrbreaknfix.ui_utils.gui.ScreenOverlay;
import com.mrbreaknfix.ui_utils.gui.widget.widgets.ButtonWidget;
import com.mrbreaknfix.ui_utils.gui.widget.widgets.ScrollPanelWidget;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;

public record BooleanSettingRow(
        String name, String description, Supplier<Boolean> getter, Consumer<Boolean> setter)
        implements SettingRow {

    @Override
    public void init(
            int y,
            int width,
            ScrollPanelWidget panel,
            ScreenOverlay overlay,
            Font textRenderer,
            ColorPickerOpener opener) {
        panel.addContent(
                new LabelWidget(
                        "label_" + name,
                        0,
                        y + 2,
                        Component.nullToEmpty(name),
                        CommonColors.WHITE,
                        false));
        panel.addContent(
                new LabelWidget(
                        "desc_" + name,
                        0,
                        y + 12,
                        Component.literal(description).withStyle(ChatFormatting.ITALIC),
                        GuiTheme.TEXT_SECONDARY,
                        false));
        ButtonWidget toggleButton =
                new ButtonWidget(
                        "toggle_" + name.replace(' ', '_'),
                        getter.get() ? "Enabled" : "Disabled",
                        width - 75,
                        y,
                        75,
                        20,
                        overlay);
        toggleButton.setOnClick(
                () -> {
                    boolean newValue = !getter.get();
                    setter.accept(newValue);
                    toggleButton.setText(newValue ? "Enabled" : "Disabled");
                });
        panel.addContent(toggleButton);
        panel.addContent(new DividerWidget("div_" + name, 0, y + 30, width));
    }

    @Override
    public int height() {
        return 42;
    }
}
