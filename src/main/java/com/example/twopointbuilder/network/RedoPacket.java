package com.example.twopointbuilder.network;

import com.example.twopointbuilder.TwoPointBuilder;
import com.example.twopointbuilder.server.ServerBuildHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client → Server: redo packet (no payload) */
public record RedoPacket() implements CustomPacketPayload {

    public static final Type<RedoPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(TwoPointBuilder.MOD_ID, "redo"));

    public static final StreamCodec<FriendlyByteBuf, RedoPacket> STREAM_CODEC =
            StreamCodec.unit(new RedoPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> ServerBuildHandler.handleRedo(context));
    }
}
