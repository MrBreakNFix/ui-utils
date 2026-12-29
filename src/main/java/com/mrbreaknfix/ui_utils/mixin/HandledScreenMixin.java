/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file HandledScreenMixin.java
 */
package com.mrbreaknfix.ui_utils.mixin;

import com.mrbreaknfix.ui_utils.gui.widget.Typeable;
import com.mrbreaknfix.ui_utils.utils.ScreenCommandSlotManager;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.mrbreaknfix.ui_utils.UiUtils.*;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {
    @Unique private static boolean isOverSlot = false;

    @Unique private static final int PICKING_CURSOR_COLOR = 0x40FFFFFF;

    @Inject(at = @At("RETURN"), method = "extractRenderState")
    private void renderOverlayOnTop(
            GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!slotManager.isPicking()) return;

        int color =
                isOverSlot
                        ? slotManager.getHighlightColor().getHexCustomAlpha(0x80)
                        : PICKING_CURSOR_COLOR;
        context.fill(RenderPipelines.GUI, mouseX - 8, mouseY - 8, mouseX + 8, mouseY + 8, color);
        isOverSlot = false;
    }

    @Inject(
            method =
                    "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onClickSlot(
            Slot slot, int slotId, int button, ContainerInput actionType, CallbackInfo ci) {
        if (!slotManager.isPicking()) return;

        if (slot != null) slotManager.setHighlightedSlotID(slot.index);
        slotManager.setShouldStopPicking(true);
        ci.cancel();
    }

    @Inject(method = "extractSlotHighlightFront", at = @At("RETURN"))
    private void onDrawSlotHighlight(GuiGraphicsExtractor context, CallbackInfo ci) {
        isOverSlot = true;
    }

    @Inject(method = "extractSlot", at = @At("RETURN"))
    private void onDrawSlot(
            GuiGraphicsExtractor context, Slot slot, int x, int y, CallbackInfo ci) {
        ScreenCommandSlotManager.drawHighlightOnSlot(context, slot);
        ScreenCommandSlotManager.drawSlotId(context, slot);

        if (slot.index == slotManager.getHighlightedSlotID()
                && slotManager.shouldRenderHighlightedSlot()) {
            slotManager.drawHighlightedOnSlot(context, slot);
        }
        if (slotManager.shouldDrawSlotIDs()) {
            slotManager.drawSlotID(context, slot);
        }
    }

    @Inject(at = @At("HEAD"), method = "keyPressed", cancellable = true)
    public void onKeyPressed(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if (mc.options.keyInventory.matches(input)) {
            if (overlay.focusedWidget instanceof Typeable) {
                cir.setReturnValue(false);
            }
        }
    }
}
