/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file SavedScreen.java
 */
package com.mrbreaknfix.ui_utils;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;

public record SavedScreen(Screen screen, AbstractContainerMenu screenHandler) {}
