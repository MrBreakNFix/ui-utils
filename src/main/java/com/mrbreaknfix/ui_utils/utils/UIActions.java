/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file UIActions.java
 */
package com.mrbreaknfix.ui_utils.utils;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.List;

import com.google.common.collect.Lists;
import com.google.common.primitives.Shorts;
import com.google.common.primitives.SignedBytes;
import com.mrbreaknfix.ui_utils.mixin.accessor.ClientConnectionAccessor;
import com.mrbreaknfix.ui_utils.persistance.Settings;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.NonNullList;
import net.minecraft.network.HashedStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import static com.mrbreaknfix.ui_utils.UiUtils.LOGGER;
import static com.mrbreaknfix.ui_utils.UiUtils.mc;

public class UIActions {
    private static boolean sendPackets = true;
    private static boolean delayPackets = false;
    public static boolean shouldEditSign = true;
    public static ArrayList<Packet<?>> delayedUIPackets = new ArrayList<>();
    public static ArrayList<String> delayedChatMessages = new ArrayList<>();

    public static void sendBundleSelectPacket(int slot, int bundleId) {
        if (mc.getConnection() == null) {
            LOGGER.warn(
                    "Minecraft network handler was null while using 'sendBundleSelectPacket' in UI Utils.");
            return;
        }
        ServerboundSelectBundleItemPacket packet =
                new ServerboundSelectBundleItemPacket(slot, bundleId); // Corrected usage
        mc.getConnection().send(packet);
        LOGGER.info("Sent BundleSelect packet: Slot: {}, BundleID: {}", slot, bundleId);
        if (mc.player != null) {
            mc.player.sendSystemMessage(
                    Component.literal("Sent BundleSelect: slot=" + slot + ", bundleId=" + bundleId)
                            .withStyle(ChatFormatting.GRAY));
        }
    }

    // todo: allow user to choose which syncid to desync
    public static void desync() {
        if (mc.player == null) {
            LOGGER.warn("Minecraft player was null while using 'De-sync' in UI Utils.");
            return;
        }

        if (mc.getConnection() == null) {
            LOGGER.warn("Minecraft network handler was null while using 'De-sync' in UI Utils.");
            return;
        }

        mc.getConnection()
                .send(new ServerboundContainerClosePacket(mc.player.containerMenu.containerId));
        mc.player.sendSystemMessage(Component.nullToEmpty("De-sync"));
        LOGGER.info("De-sync");
    }

    public static void CWoP() {
        //        if (mc.player == null) {
        //            LOGGER.warn("Minecraft player was null while using 'CWoP' in UI Utils.");
        //            return;
        //        }

        mc.gui.setScreen(null);
        LOGGER.info("CWoP");
    }

    public static void sendClickSlotPacket(
            int syncId,
            int revision,
            short slot,
            byte button,
            ContainerInput action,
            int timesToSend) {
        if (mc.getConnection() == null) {
            LOGGER.warn(
                    "Minecraft network handler was null while using 'sendClickSlotPacket' in UI Utils.");
            return;
        }

        if (mc.player == null) {
            LOGGER.warn("Minecraft player was null while using 'sendClickSlotPacket' in UI Utils.");
            return;
        }

        MultiPlayerGameMode interactionManager = mc.gameMode;
        AbstractContainerMenu screenHandler = mc.player.containerMenu;

        for (int k = 0; k < timesToSend; k++) {
            if (interactionManager != null) {

                NonNullList<Slot> defaultedList = screenHandler.slots;
                int i = defaultedList.size();
                List<ItemStack> list = Lists.newArrayListWithCapacity(i);

                for (Slot s : defaultedList) {
                    list.add(s.getItem().copy());
                }

                screenHandler.clicked(slot, button, action, mc.player);
                Int2ObjectMap<HashedStack> int2ObjectMap = new Int2ObjectOpenHashMap<>();

                for (int j = 0; j < i; ++j) {
                    ItemStack itemStack = (ItemStack) list.get(j);
                    ItemStack itemStack2 = ((Slot) defaultedList.get(j)).getItem();
                    if (!ItemStack.matches(itemStack, itemStack2)) {
                        int2ObjectMap.put(
                                j,
                                HashedStack.create(
                                        itemStack2,
                                        mc.getConnection().decoratedHashOpsGenenerator()));
                    }
                }

                HashedStack itemStackHash =
                        HashedStack.create(
                                screenHandler.getCarried(),
                                mc.getConnection().decoratedHashOpsGenenerator());
                mc.getConnection()
                        .send(
                                new ServerboundContainerClickPacket(
                                        syncId,
                                        revision,
                                        Shorts.checkedCast((long) slot),
                                        SignedBytes.checkedCast((long) button),
                                        action,
                                        int2ObjectMap,
                                        itemStackHash));
            }
        }

        String s =
                "Sent ClickSlot packet: SyncID: %d, Revision: %d, Slot: %s, Button: %s, Action: %s, %d times."
                        .formatted(syncId, revision, slot, button, action, timesToSend);
        LOGGER.info(s);
    }

    public static void sendClickButtonPacket(int syncId, int buttonId, int timesToSend) {
        if (mc.getConnection() == null) {
            LOGGER.warn(
                    "Minecraft network handler was null while using 'sendClickButtonPacket' in UI Utils.");
            return;
        }
        if (mc.player == null) {
            LOGGER.warn(
                    "Minecraft player was null while using 'sendClickButtonPacket' in UI Utils.");
            return;
        }
        ServerboundContainerButtonClickPacket packet =
                new ServerboundContainerButtonClickPacket(syncId, buttonId);

        for (int i = 0; i < timesToSend; i++) {
            sendUnfiltered(packet);
        }
        //        mc.player.sendMessage(Text.of("Sent ClickButton packet: SyncID: " + syncId + ",
        // ButtonID: " + buttonId + ", " + timesToSend + " times."), false);
        LOGGER.info(
                "Sent ClickButton packet: SyncID: "
                        + syncId
                        + ", ButtonID: "
                        + buttonId
                        + ", "
                        + timesToSend
                        + " times.");
        if (mc.player != null) {
            //            mc.player.sendMessage(Text.literal("Sent ClickButton: syncId=" + syncId +
            // ",
            // buttonId=" + buttonId + ", times=" + timesToSend).formatted(Formatting.GRAY), false);
        }
    }

    private static void sendUnfiltered(Packet<?> packet) {
        ((ClientConnectionAccessor) mc.getConnection().getConnection())
                .getChannel()
                .writeAndFlush(packet);
    }

    public static void setSendPackets(boolean sendPackets) {
        UIActions.sendPackets = sendPackets;
        LOGGER.info("Send Packets: " + sendPackets);
    }

    public static void toggleSendPackets() {
        sendPackets = !sendPackets;
        LOGGER.info("Send Packets: " + sendPackets);
    }

    public static boolean setDelayPackets(boolean delayPackets) {
        UIActions.delayPackets = delayPackets;
        LOGGER.info("Delay Packets: " + delayPackets);

        if (!delayPackets && mc.getConnection() != null) {
            for (Packet<?> packet : delayedUIPackets) {
                sendUnfiltered(packet);
            }
            delayedUIPackets.clear();
        }

        if (!delayPackets && Settings.delayChatPackets) {
            for (String message : delayedChatMessages) {
                sendChatMessageInternal(message);
            }
            delayedChatMessages.clear();
        }

        return delayPackets;
    }

    public static void toggleDelayPackets() {

        delayPackets = !delayPackets;

        if (!delayPackets && mc.getConnection() != null) {
            for (Packet<?> packet : delayedUIPackets) {
                sendUnfiltered(packet);
            }
            delayedUIPackets.clear();
        }

        LOGGER.info("Delay Packets: " + delayPackets);
    }

    public static boolean shouldSendPackets() {
        return sendPackets;
    }

    public static boolean shouldDelayPackets() {
        return delayPackets;
    }

    public static void disconnectAndSendPackets() {
        if (mc.player == null) {
            LOGGER.warn(
                    "Minecraft player was null while using 'disconnectAndSendPackets' in UI Utils.");
            return;
        }

        if (mc.getConnection() == null) {
            LOGGER.warn(
                    "Minecraft network handler was null while using 'disconnectAndSendPackets' in UI Utils.");
            return;
        }
        delayPackets = false;
        for (Packet<?> packet : delayedUIPackets) {
            sendUnfiltered(packet);
        }

        mc.getConnection()
                .getConnection()
                .disconnect(Component.nullToEmpty("UI-Utils: Disconnected and sent packets"));

        LOGGER.info("Disconnected and sent packets");
        delayedUIPackets.clear();
    }

    public static void chat(String msg) {
        if (mc.player == null) {
            LOGGER.warn("Minecraft player was null while using 'chat' in UI Utils.");
            return;
        }

        if (mc.getConnection() == null) {
            LOGGER.warn("Minecraft network handler was null while using 'chat' in UI Utils.");
            return;
        }

        // handle delayed chat messages
        if (Settings.delayChatPackets && delayPackets) {
            delayedChatMessages.add(msg);
            mc.player.sendSystemMessage(
                    Component.literal("[Ui-Utils] Delayed chat message: " + msg)
                            .withStyle(ChatFormatting.ITALIC, ChatFormatting.LIGHT_PURPLE));
            return;
        }

        // handle commands
        sendChatMessageInternal(msg);
    }

    private static void sendChatMessageInternal(String msg) {
        if (mc.player == null) {
            LOGGER.warn("Minecraft player was null while using 'chat' in UI Utils.");
            return;
        }

        if (mc.getConnection() == null) {
            LOGGER.warn("Minecraft network handler was null while using 'chat' in UI Utils.");
            return;
        }

        if (msg.startsWith("/")) {
            mc.getConnection().sendCommand(msg.substring(1));
        } else {
            mc.getConnection().sendChat(msg);
        }
    }
}
