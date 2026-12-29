/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file ContainerWidget.java
 */
package com.mrbreaknfix.ui_utils.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface ContainerWidget {
    void renderDebugHighlight(GuiGraphicsExtractor context, double mouseX, double mouseY);

    Widget getHoveredChild(double mouseX, double mouseY);
}
