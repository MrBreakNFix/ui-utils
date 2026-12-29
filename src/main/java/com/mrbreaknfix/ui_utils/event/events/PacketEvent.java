/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file PacketEvent.java
 */
package com.mrbreaknfix.ui_utils.event.events;

import com.mrbreaknfix.ui_utils.event.Event;

import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;

public class PacketEvent extends Event {
    public static class Receive extends Event {
        public Packet<?> packet;
        public Connection connection;

        public Receive(Packet<?> packet, Connection connection) {
            this.packet = packet;
            this.connection = connection;
        }
    }

    public static class Send extends Event {
        public Packet<?> packet;
        public Connection connection;

        public Send(Packet<?> packet, Connection connection) {
            this.packet = packet;
            this.connection = connection;
        }
    }

    public static class Sent extends Event {
        public Packet<?> packet;
        public Connection connection;

        public Sent(Packet<?> packet, Connection connection) {
            this.packet = packet;
            this.connection = connection;
        }
    }
}
