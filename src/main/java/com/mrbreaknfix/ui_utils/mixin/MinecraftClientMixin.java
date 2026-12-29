/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file MinecraftClientMixin.java
 */
package com.mrbreaknfix.ui_utils.mixin;

import com.mrbreaknfix.ui_utils.event.events.*;
import com.mrbreaknfix.ui_utils.utils.ApiUtils;
import com.mrbreaknfix.ui_utils.utils.Bulletin;

import net.minecraft.client.GameLoadCookie;
import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.mrbreaknfix.ui_utils.UiUtils.eventManager;
import static com.mrbreaknfix.ui_utils.UiUtils.mc;
import static com.mrbreaknfix.ui_utils.utils.ApiUtils.startPinger;

@Mixin(Minecraft.class)
public class MinecraftClientMixin {

    @Inject(at = @At("HEAD"), method = "tick")
    private void onPreTick(CallbackInfo info) {
        eventManager.trigger(TickEvent.Pre.get());
    }

    @Inject(at = @At("TAIL"), method = "tick")
    private void onTick(CallbackInfo info) {
        eventManager.trigger(TickEvent.Post.get());
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onInit(CallbackInfo info) {
        Runtime.getRuntime().addShutdownHook(new Thread(ApiUtils::shutdown, "ShutdownHook"));
        startPinger();
        eventManager.addListener(Bulletin.class);
        eventManager.trigger(new InitEvent());
    }

    @Inject(method = "exitWorldAndClose", at = @At("HEAD"))
    public void stop(CallbackInfo ci) {
        eventManager.trigger(new GameClosedEvent.Soft());
    }

    @Inject(method = "onGameLoadFinished", at = @At("HEAD"))
    public void onInitFinished(GameLoadCookie loadingContext, CallbackInfo ci) {
        eventManager.trigger(new InitFinishedEvent());
        eventManager.trigger(
                new ScreenResizeEvent(
                        mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()));
    }

    @Inject(method = "resizeGui", at = @At("TAIL"))
    public void onResChanged(CallbackInfo ci) {
        eventManager.trigger(
                new ScreenResizeEvent(
                        mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()));
    }
}
