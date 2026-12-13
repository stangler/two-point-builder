package com.example.twopointbuilder.network;

import com.example.twopointbuilder.TwoPointBuilder;
import com.example.twopointbuilder.server.ServerBuildHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client → Server: undo packet (no payload) */
public record UndoPacket() implements CustomPacketPayload {

    public static final Type<UndoPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(TwoPointBuilder.MOD_ID, "undo"));

    public static final StreamCodec<FriendlyByteBuf, UndoPacket> STREAM_CODEC =
            StreamCodec.unit(new UndoPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> ServerBuildHandler.handleUndo(context));
    }
}
