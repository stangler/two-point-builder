package com.example.twopointbuilder.network;

import com.example.twopointbuilder.TwoPointBuilder;
import com.example.twopointbuilder.server.ServerBuildHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record DeleteBlocksPacket(List<BlockPos> positions) implements CustomPacketPayload {

    public static final Type<DeleteBlocksPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(TwoPointBuilder.MOD_ID, "delete_blocks"));

    public static final StreamCodec<FriendlyByteBuf, DeleteBlocksPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()),
            DeleteBlocksPacket::positions,
            DeleteBlocksPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> ServerBuildHandler.handleDeleteBlocks(this, context));
    }
}
