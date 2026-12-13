package com.example.twopointbuilder.network;

import com.example.twopointbuilder.server.ServerBuildHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModNetwork {

    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");

        // Place blocks
        registrar.playToServer(
                PlaceBlocksPacket.TYPE,
                PlaceBlocksPacket.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx));

        // Delete blocks
        registrar.playToServer(
                DeleteBlocksPacket.TYPE,
                DeleteBlocksPacket.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx));

        // Undo
        registrar.playToServer(
                UndoPacket.TYPE,
                UndoPacket.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx));

        // Redo
        registrar.playToServer(
                RedoPacket.TYPE,
                RedoPacket.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx));

        // Sync build mode
        registrar.playToServer(
                SyncModePacket.TYPE,
                SyncModePacket.STREAM_CODEC,
                (packet, ctx) -> packet.handle(ctx));
    }
}
