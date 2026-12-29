/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file CursorManager.java
 */
package com.mrbreaknfix.ui_utils.utils;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;

import static com.mrbreaknfix.ui_utils.UiUtils.mc;

public class CursorManager {
    public static final CursorType ARROW = CursorTypes.ARROW;
    public static final CursorType IBEAM = CursorTypes.IBEAM;
    public static final CursorType HAND = CursorTypes.POINTING_HAND;

    public static void setCursor(CursorType type) {
        if (mc == null || mc.gui.screen() == null) return;
        mc.getWindow().selectCursor(type);
    }
}
