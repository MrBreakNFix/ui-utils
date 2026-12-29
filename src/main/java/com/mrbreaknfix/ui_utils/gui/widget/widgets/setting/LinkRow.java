/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file LinkRow.java
 */
package com.mrbreaknfix.ui_utils.gui.widget.widgets.setting;

import com.mrbreaknfix.ui_utils.gui.ScreenOverlay;
import com.mrbreaknfix.ui_utils.gui.widget.widgets.ScrollPanelWidget;
import com.mrbreaknfix.ui_utils.utils.Browse;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

public record LinkRow(String uri) implements SettingRow {

    @Override
    public void init(
            int y,
            int width,
            ScrollPanelWidget panel,
            ScreenOverlay overlay,
            Font textRenderer,
            ColorPickerOpener opener) {
        Component linkText = Component.literal(uri).withStyle(ChatFormatting.UNDERLINE);
        Integer aquaVal = TextColor.fromLegacyFormat(ChatFormatting.AQUA).getValue();
        Integer yellowVal = TextColor.fromLegacyFormat(ChatFormatting.YELLOW).getValue();
        int baseColor = (aquaVal != null ? aquaVal : 0x55FFFF) | 0xFF000000;
        int hoverColor = (yellowVal != null ? yellowVal : 0xFFFF55) | 0xFF000000;
        Runnable openAction = () -> Browse.openLink(uri);
        ClickableLabelWidget clickableLink =
                new ClickableLabelWidget(
                        "auth_uri_link",
                        5,
                        y + 5,
                        linkText,
                        baseColor,
                        hoverColor,
                        false,
                        openAction,
                        overlay);
        panel.addContent(clickableLink);
    }

    @Override
    public int height() {
        return 20;
    }
}
