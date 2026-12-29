/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file SettingRow.java
 */
package com.mrbreaknfix.ui_utils.gui.widget.widgets.setting;

import com.mrbreaknfix.ui_utils.gui.ScreenOverlay;
import com.mrbreaknfix.ui_utils.gui.widget.widgets.ScrollPanelWidget;

import net.minecraft.client.gui.Font;

public interface SettingRow {
    void init(
            int y,
            int width,
            ScrollPanelWidget panel,
            ScreenOverlay overlay,
            Font textRenderer,
            ColorPickerOpener opener);

    int height();
}
