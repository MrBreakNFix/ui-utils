/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file UpdatedScreen.java
 */
package com.mrbreaknfix.ui_utils.gui.screen;

import com.mrbreaknfix.ui_utils.utils.Bulletin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class UpdatedScreen extends Screen {
    public UpdatedScreen() {
        super(Component.nullToEmpty("Ui-Utils has updated!"));
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(
                Button.builder(
                                Component.nullToEmpty("Quit game"),
                                (button) -> {
                                    System.exit(0);
                                })
                        .width(115)
                        .pos(5, 5)
                        .build());
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractRenderState(context, mouseX, mouseY, deltaTicks);

        int centerX = width / 2;
        int y = 30;
        String message = "Ui-Utils has updated!";
        context.text(font, message, centerX - font.width(message) / 2, y, 0xFFFFFF, false);

        String subMessage = "Please restart your game to apply the following changes:";
        context.text(
                font, subMessage, centerX - font.width(subMessage) / 2, y + 10, 0xFFFFFF, false);

        for (int i = 0; i < Bulletin.changelog.size(); i++) {
            String change = "- " + Bulletin.changelog.get(i);
            context.text(
                    font,
                    Component.literal(change).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                    centerX - font.width(change) / 2,
                    y + 30 + (i * 10),
                    0xFFFFFF,
                    false);
        }
    }

    @Override
    public void onClose() {}
}
