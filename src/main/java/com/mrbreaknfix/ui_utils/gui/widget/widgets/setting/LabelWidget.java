/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file LabelWidget.java
 */
package com.mrbreaknfix.ui_utils.gui.widget.widgets.setting;

import com.mrbreaknfix.ui_utils.gui.widget.Widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static com.mrbreaknfix.ui_utils.UiUtils.mc;

public class LabelWidget extends Widget {
    private final Component text;
    private final int color;
    private final boolean shadow;

    public LabelWidget(String id, int x, int y, Component text, int color, boolean shadow) {
        super(id, x, y, mc.font.width(text), mc.font.lineHeight, null);
        this.text = text;
        this.color = color;
        this.shadow = shadow;
    }

    @Override
    public void render(
            GuiGraphicsExtractor context,
            Screen screen,
            double mouseX,
            double mouseY,
            float deltaTicks) {
        if (!isVisible()) return;
        if (shadow) context.text(screen.getFont(), text, x, y, color);
        else context.text(screen.getFont(), text, x, y, color, false);
    }
}
