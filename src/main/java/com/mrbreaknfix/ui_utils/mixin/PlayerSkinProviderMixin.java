/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file PlayerSkinProviderMixin.java
 */
package com.mrbreaknfix.ui_utils.mixin;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mrbreaknfix.ui_utils.utils.Capes;

import net.minecraft.client.resources.SkinManager;
import net.minecraft.world.entity.player.PlayerSkin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SkinManager.class)
public abstract class PlayerSkinProviderMixin {
    @Unique private MinecraftProfileTexture cape;

    @Inject(
            method =
                    "registerTextures(Ljava/util/UUID;Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;)Ljava/util/concurrent/CompletableFuture;",
            at = @At("HEAD"))
    private void fetchSkinTextures(
            UUID uuid,
            MinecraftProfileTextures textures,
            CallbackInfoReturnable<CompletableFuture<PlayerSkin>> cir) {
        String capeUrl = Capes.capeUrlFor(uuid);
        cape = capeUrl == null ? null : new MinecraftProfileTexture(capeUrl, null);
    }

    @ModifyVariable(
            at = @At("STORE"),
            method =
                    "registerTextures(Ljava/util/UUID;Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;)Ljava/util/concurrent/CompletableFuture;",
            ordinal = 1,
            name = "capeInfo")
    private MinecraftProfileTexture replaceTexture(MinecraftProfileTexture original) {
        if (cape == null) return original;

        MinecraftProfileTexture result = cape;
        cape = null;
        return result;
    }
}
