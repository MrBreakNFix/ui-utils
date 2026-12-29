/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file PickSlotWidget.java
 */
package com.mrbreaknfix.ui_utils.gui.widget.widgets;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrbreaknfix.ui_utils.gui.BaseOverlay;
import com.mrbreaknfix.ui_utils.gui.widget.HandCursor;
import com.mrbreaknfix.ui_utils.gui.widget.Noisy;
import com.mrbreaknfix.ui_utils.gui.widget.Widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import static com.mrbreaknfix.ui_utils.UiUtils.slotManager;

public class PickSlotWidget extends Widget implements HandCursor, Noisy {
    private static final Identifier ACTIVE_TEXTURE =
            Identifier.fromNamespaceAndPath("ui_utils", "pickslot_active.png");
    private static final Identifier INACTIVE_TEXTURE =
            Identifier.fromNamespaceAndPath("ui_utils", "pickslot_inactive.png");
    private final SlotManagerWidget parent;
    private boolean picking;
    private boolean disabled;

    public PickSlotWidget(
            String id,
            int x,
            int y,
            int width,
            int height,
            SlotManagerWidget parent,
            BaseOverlay overlay) {
        super(id, x, y, width, height, overlay);
        this.parent = parent;
    }

    @Override
    public void render(
            GuiGraphicsExtractor context,
            Screen screen,
            double mouseX,
            double mouseY,
            float deltaTicks) {
        if (!isVisible()) return;

        if (slotManager.shouldStopPicking()) {
            slotManager.setShouldStopPicking(false);
            picking = false;
            return;
        }
        slotManager.setPicking(picking);

        context.blit(
                RenderPipelines.GUI_TEXTURED,
                picking ? ACTIVE_TEXTURE : INACTIVE_TEXTURE,
                x,
                y,
                0,
                0,
                width,
                height,
                width,
                height,
                width,
                height);
    }

    @Override
    public void onMouseClick(double mouseX, double mouseY, double button) {
        if (!isVisible() || button != InputConstants.MOUSE_BUTTON_LEFT) return;

        if (disabled) {
            parent.slotIDInputWidget.clearInput();
            this.setDisabled(false);
            picking = true;
        } else if (!picking) {
            picking = true;
        }
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }
}
