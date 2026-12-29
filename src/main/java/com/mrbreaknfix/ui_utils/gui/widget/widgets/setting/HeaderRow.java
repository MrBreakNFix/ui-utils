/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file HeaderRow.java
 */
package com.mrbreaknfix.ui_utils.gui.widget.widgets.setting;

import com.mrbreaknfix.ui_utils.gui.ScreenOverlay;
import com.mrbreaknfix.ui_utils.gui.widget.widgets.ScrollPanelWidget;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;

public class HeaderRow implements SettingRow {
    private final Component text;

    public HeaderRow(String text) {
        this.text = Component.literal(text).withStyle(ChatFormatting.UNDERLINE);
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
                        "header_" + text.getString(), 0, y, text, CommonColors.WHITE, false));
    }

    @Override
    public int height() {
        return 20;
    }
}
