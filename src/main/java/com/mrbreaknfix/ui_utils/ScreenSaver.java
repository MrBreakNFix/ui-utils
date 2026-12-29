/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file ScreenSaver.java
 */
package com.mrbreaknfix.ui_utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;

import static com.mrbreaknfix.ui_utils.UiUtils.mc;

public class ScreenSaver {

    public static Map<String, SavedScreen> savedScreens = new ConcurrentHashMap<>();

    static {
        savedScreens.put("default", new SavedScreen(null, null));
    }

    public static void saveScreen(String name) {
        if (mc.gui.screen() == null) {
            throw new IllegalStateException("Cannot save when no screen is open.");
        }

        Screen currentScreen = mc.gui.screen();
        AbstractContainerMenu currentScreenHandler =
                (currentScreen instanceof AbstractContainerScreen)
                        ? ((AbstractContainerScreen<?>) currentScreen).getMenu()
                        : null;

        savedScreens.put(name, new SavedScreen(currentScreen, currentScreenHandler));
    }

    public static void loadScreen(String name) {
        SavedScreen saved = savedScreens.get(name);
        if (saved == null) {
            throw new IllegalArgumentException("No screen saved in slot: \"" + name + "\"");
        }

        mc.execute(
                () -> {
                    mc.gui.setScreen(saved.screen());

                    if (mc.player != null && saved.screenHandler() != null) {
                        mc.player.containerMenu = saved.screenHandler();
                    }
                });
    }

    public static String getInfo(String name) {
        SavedScreen saved = savedScreens.get(name);
        if (saved == null) {
            return null;
        }
        String className = saved.screen().getClass().getName();
        String title = saved.screen().getTitle().getString();
        return String.format("Class: %s, Title: %s", className, title);
    }

    public static boolean removeScreen(String slotName) {
        return savedScreens.remove(slotName) != null;
    }
}
