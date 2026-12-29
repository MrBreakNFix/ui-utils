/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file InfoRow.java
 */
package com.mrbreaknfix.ui_utils.gui.widget.widgets.setting;

import com.mrbreaknfix.ui_utils.gui.GuiTheme;
import com.mrbreaknfix.ui_utils.gui.ScreenOverlay;
import com.mrbreaknfix.ui_utils.gui.widget.widgets.ScrollPanelWidget;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

public class InfoRow implements SettingRow {
    private final Component text;

    public InfoRow(String text) {
        this.text = Component.literal(text).withStyle(ChatFormatting.GRAY);
    }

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
                        "info_" + text.getString(),
                        5,
                        y + 5,
                        text,
                        GuiTheme.TEXT_SECONDARY,
                        false));
    }

    @Override
    public int height() {
        return 20;
    }
}
