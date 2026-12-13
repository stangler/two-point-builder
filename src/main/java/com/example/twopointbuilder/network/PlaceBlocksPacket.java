package com.example.twopointbuilder.network;

import com.example.twopointbuilder.TwoPointBuilder;
import com.example.twopointbuilder.server.ServerBuildHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record PlaceBlocksPacket(List<BlockPos> positions, Direction clickedFace) implements CustomPacketPayload {

    public static final Type<PlaceBlocksPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(TwoPointBuilder.MOD_ID, "place_blocks"));

    public static final StreamCodec<FriendlyByteBuf, PlaceBlocksPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()),
            PlaceBlocksPacket::positions,
            ByteBufCodecs.idMapper(Direction::from3DDataValue, Direction::get3DDataValue),
            PlaceBlocksPacket::clickedFace,
            PlaceBlocksPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> ServerBuildHandler.handlePlaceBlocks(this, context));
    }
}
