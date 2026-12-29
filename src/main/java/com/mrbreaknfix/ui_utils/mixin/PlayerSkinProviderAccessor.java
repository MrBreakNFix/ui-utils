/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file PlayerSkinProviderAccessor.java
 */
package com.mrbreaknfix.ui_utils.mixin;

import net.minecraft.client.resources.SkinManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SkinManager.class)
public interface PlayerSkinProviderAccessor {
    @Accessor("skinTextures")
    SkinManager.TextureCache getSkinCache();
}
