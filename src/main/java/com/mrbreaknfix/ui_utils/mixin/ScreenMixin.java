/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file ScreenMixin.java
 */
package com.mrbreaknfix.ui_utils.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrbreaknfix.ui_utils.UiUtils;
import com.mrbreaknfix.ui_utils.gui.screen.UiUtilsConfigScreen;
import com.mrbreaknfix.ui_utils.gui.screen.UpdateAvailableScreen;
import com.mrbreaknfix.ui_utils.gui.screen.UpdatedScreen;
import com.mrbreaknfix.ui_utils.persistance.Settings;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.mrbreaknfix.ui_utils.UiUtils.mc;
import static com.mrbreaknfix.ui_utils.UiUtils.overlay;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(at = @At("RETURN"), method = "extractRenderStateWithTooltipAndSubtitles")
    private void onRender(
            GuiGraphicsExtractor context,
            int mouseX,
            int mouseY,
            float deltaTicks,
            CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;

        boolean shouldRender = true;
        if (screen != null) {
            // todo: configurable list of screens to disable overlay on
            boolean isBlacklistedScreen =
                    screen instanceof UiUtilsConfigScreen
                            || screen instanceof UpdatedScreen
                            || screen instanceof UpdateAvailableScreen
                            || screen.getClass()
                                    .getPackageName()
                                    .contains("meteordevelopment.meteorclient");

            if (isBlacklistedScreen) {
                shouldRender = false;
            } else if (Settings.onlyShowOverlayIngame) {
                if (mc.level == null || mc.player == null) {
                    shouldRender = false;
                }
            }
        }
        overlay.setEnabled(shouldRender);

        context.nextStratum();

        context.pose().pushMatrix();

        int mx = mouseX;
        int my = mouseY;

        overlay.render(context, screen, mx, my, deltaTicks);

        context.pose().popMatrix();
    }

    @Inject(at = @At("HEAD"), method = "keyPressed", cancellable = true)
    public void onKeyPressed(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if (input.key() == InputConstants.KEY_R && input.hasControlDown()) {
            if (mc.player != null)
                mc.player.sendOverlayMessage(
                        Component.literal("Reloading UI-Utils Overlay...")
                                .withStyle(ChatFormatting.LIGHT_PURPLE));
            UiUtils.LOGGER.info("Reloading UI-Utils Overlay...");
            overlay.reload();
        }
        if (overlay.onKey(input.key(), input.keycode(), 1, input.modifiers()))
            cir.setReturnValue(false);
    }
}
