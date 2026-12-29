/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file MouseMixin.java
 */
package com.mrbreaknfix.ui_utils.mixin;

import com.mojang.blaze3d.platform.Window;
import com.mrbreaknfix.ui_utils.event.events.ScrollEvent;
import com.mrbreaknfix.ui_utils.event.events.mouse.ClickEvent;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.mrbreaknfix.ui_utils.UiUtils.eventManager;
import static com.mrbreaknfix.ui_utils.UiUtils.mc;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void onMouseButton(long window, MouseButtonInfo input, int action, CallbackInfo ci) {
        // Backported for 1.21.4: Manually calculate scaled coordinates
        Window w = mc.getWindow();
        double d =
                mc.mouseHandler.xpos()
                        * (double) w.getGuiScaledWidth()
                        / (double) w.getScreenWidth();
        double e =
                mc.mouseHandler.ypos()
                        * (double) w.getGuiScaledHeight()
                        / (double) w.getScreenHeight();

        ClickEvent clickEvent = new ClickEvent(action, input.modifiers(), input.button(), d, e);
        eventManager.trigger(clickEvent);
        if (clickEvent.isCancelled()) ci.cancel();
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        // Backported for 1.21.4: Manually calculate scaled coordinates
        Window w = mc.getWindow();
        double d =
                mc.mouseHandler.xpos()
                        * (double) w.getGuiScaledWidth()
                        / (double) w.getScreenWidth();
        double e =
                mc.mouseHandler.ypos()
                        * (double) w.getGuiScaledHeight()
                        / (double) w.getScreenHeight();

        ScrollEvent clickEvent = new ScrollEvent(horizontal, vertical, d, e);
        eventManager.trigger(clickEvent);
        if (clickEvent.isCancelled()) ci.cancel();
    }
}
