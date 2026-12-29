/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file ClientPlayNetworkHandlerAccessor.java
 */
package com.mrbreaknfix.ui_utils.mixin.accessor;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.LastSeenMessagesTracker;
import net.minecraft.network.chat.SignedMessageChain;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.world.flag.FeatureFlagSet;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientPacketListener.class)
public interface ClientPlayNetworkHandlerAccessor {
    @Accessor("COMMAND_NODE_BUILDER")
    static ClientboundCommandsPacket.NodeBuilder<ClientSuggestionProvider>
            uiutils$getCommandNodeFactory() {
        return null;
    }

    @Accessor("serverChunkRadius")
    int getChunkLoadDistance();

    @Accessor("signedMessageEncoder")
    SignedMessageChain.Encoder getMessagePacker();

    @Accessor("lastSeenMessages")
    LastSeenMessagesTracker getLastSeenMessagesCollector();

    @Accessor("registryAccess")
    RegistryAccess.Frozen getCombinedDynamicRegistries();

    @Accessor("enabledFeatures")
    FeatureFlagSet uiutils$getEnabledFeatures();

    @Accessor("registryAccess")
    RegistryAccess.Frozen uiutils$getCombinedDynamicRegistries();
}
