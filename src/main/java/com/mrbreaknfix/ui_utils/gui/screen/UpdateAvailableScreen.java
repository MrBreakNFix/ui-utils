/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file UpdateAvailableScreen.java
 */
package com.mrbreaknfix.ui_utils.gui.screen;

import com.mrbreaknfix.ui_utils.UiUtils;
import com.mrbreaknfix.ui_utils.persistance.PersistentSettings;
import com.mrbreaknfix.ui_utils.persistance.Settings;
import com.mrbreaknfix.ui_utils.update.Updater;
import com.mrbreaknfix.ui_utils.utils.Bulletin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class UpdateAvailableScreen extends Screen {
    public UpdateAvailableScreen() {
        super(Component.nullToEmpty("A Ui-Utils update is available!"));
    }

    @Override
    protected void init() {
        super.init();

        int buttonWidth = 100;
        int buttonSpacing = 10;
        int centerX = width / 2;
        int yStart = 30 + (Bulletin.changelog.size() * 10) + 30; // y-position below the changelog

        this.addRenderableWidget(
                Button.builder(
                                Component.nullToEmpty("Yes"),
                                (button) -> {
                                    Settings.autoUpdate = true;
                                    PersistentSettings.setBoolean("update", true, Settings.file);
                                    PersistentSettings.save(Settings.file);
                                    UiUtils.LOGGER.info("Starting auto update...");
                                    Updater.handleUpdate(
                                            Bulletin.nextUpdateUrl, Bulletin.nextUpdateSHA256);
                                    this.onClose();
                                })
                        .width(buttonWidth)
                        .pos(centerX - buttonWidth - buttonSpacing, yStart)
                        .build());

        this.addRenderableWidget(
                Button.builder(
                                Component.nullToEmpty("No"),
                                (button) -> {
                                    System.out.println(
                                            "User selected 'No'. Dismissing the update.");
                                    this.onClose();
                                })
                        .width(buttonWidth)
                        .pos(centerX + buttonSpacing, yStart)
                        .build());
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
        super.extractRenderState(context, mouseX, mouseY, deltaTicks);

        int centerX = width / 2;
        int y = 30;
        String message = "A Ui-Utils update is available!";
        context.text(font, message, centerX - font.width(message) / 2, y, 0xFFFFFF, false);

        String subMessage = "Would you like to auto update to apply these changes?";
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
}
