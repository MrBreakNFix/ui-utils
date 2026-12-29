/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file ClientConnectionAccessor.java
 */
package com.mrbreaknfix.ui_utils.mixin.accessor;

import io.netty.channel.Channel;

import net.minecraft.network.Connection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Connection.class)
public interface ClientConnectionAccessor {
    @Accessor
    Channel getChannel();
}
