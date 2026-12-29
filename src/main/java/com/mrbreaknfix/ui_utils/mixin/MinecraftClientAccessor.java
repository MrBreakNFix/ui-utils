/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file MinecraftClientAccessor.java
 */
package com.mrbreaknfix.ui_utils.mixin;

import java.util.concurrent.CompletableFuture;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.ProfileResult;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.server.Services;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftClientAccessor {

    @Mutable
    @Accessor("user")
    void setSession(User session);

    @Mutable
    @Accessor("profileKeyPairManager")
    void setProfileKeys(ProfileKeyPairManager keys);

    @Mutable
    @Accessor("userApiService")
    void setUserApiService(UserApiService apiService);

    @Mutable
    @Accessor("skinManager")
    void setSkinProvider(SkinManager skinProvider);

    @Mutable
    @Accessor("playerSocialManager")
    void setSocialInteractionsManager(PlayerSocialManager socialInteractionsManager);

    @Accessor("remoteFriendListUpdateHandler")
    RemoteFriendListUpdateHandler getRemoteFriendListUpdateHandler();

    @Mutable
    @Accessor("remoteFriendListUpdateHandler")
    void setRemoteFriendListUpdateHandler(RemoteFriendListUpdateHandler handler);

    @Mutable
    @Accessor("reportingContext")
    void setAbuseReportContext(ReportingContext abuseReportContext);

    @Mutable
    @Accessor("profileFuture")
    void setGameProfileFuture(CompletableFuture<ProfileResult> future);

    @Mutable
    @Accessor("userPropertiesFuture")
    void setUserPropertiesFuture(CompletableFuture<UserApiService.UserProperties> future);

    @Mutable
    @Accessor("services")
    void setApiServices(Services apiServices);
}
