/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file KeyboardMixin.java
 */
package com.mrbreaknfix.ui_utils.mixin;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.mrbreaknfix.ui_utils.UiUtils.overlay;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardMixin {

    @Inject(at = @At("HEAD"), method = "charTyped", cancellable = true)
    private void onChar(long window, CharacterEvent input, CallbackInfo ci) {
        if (overlay.onChar(
                (char) input.codepoint(),
                Minecraft.getInstance().hasShiftDown() ? InputConstants.MOD_SHIFT : 0)) ci.cancel();
    }
}
