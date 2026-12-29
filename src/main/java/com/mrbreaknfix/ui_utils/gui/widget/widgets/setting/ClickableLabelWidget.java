/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file ClickableLabelWidget.java
 */
package com.mrbreaknfix.ui_utils.gui.widget.widgets.setting;

import com.mrbreaknfix.ui_utils.gui.ScreenOverlay;
import com.mrbreaknfix.ui_utils.gui.widget.Widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static com.mrbreaknfix.ui_utils.UiUtils.mc;

public class ClickableLabelWidget extends Widget {
    private final Component baseText;
    private final int color;
    private final int hoverColor;
    private final boolean shadow;
    private final Runnable onClick;

    public ClickableLabelWidget(
            String id,
            int x,
            int y,
            Component text,
            int color,
            int hoverColor,
            boolean shadow,
            Runnable onClick,
            ScreenOverlay overlay) {
        super(id, x, y, mc.font.width(text), mc.font.lineHeight, overlay);
        this.baseText = text;
        this.color = color;
        this.hoverColor = hoverColor;
        this.shadow = shadow;
        this.onClick = onClick;
    }

    @Override
    public void render(
            GuiGraphicsExtractor context,
            Screen screen,
            double mouseX,
            double mouseY,
            float deltaTicks) {
        boolean hovered = this.isMouseOver(mouseX, mouseY);
        int currentColor = hovered ? hoverColor : color;
        if ((currentColor & 0xFF000000) == 0) currentColor |= 0xFF000000;

        if (shadow) {
            context.text(screen.getFont(), baseText, x, y, currentColor);
        } else {
            context.text(screen.getFont(), baseText, x, y, currentColor, false);
        }
    }

    @Override
    public void onMouseClick(double mouseX, double mouseY, double button) {
        super.onMouseClick(mouseX, mouseY, button);

        if (onClick != null) {
            onClick.run();
        }
    }
}
