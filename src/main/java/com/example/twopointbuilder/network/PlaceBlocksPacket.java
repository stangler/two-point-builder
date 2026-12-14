package com.example.twopointbuilder.network;

import com.example.twopointbuilder.server.ServerBuildHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class PlaceBlocksPacket {

    private final List<BlockPos> positions;
    private final Direction clickedFace;

    public PlaceBlocksPacket(List<BlockPos> positions, Direction clickedFace) {
        this.positions = positions;
        this.clickedFace = clickedFace;
    }

    public List<BlockPos> positions() {
        return positions;
    }

    public Direction clickedFace() {
        return clickedFace;
    }

    public static void encode(PlaceBlocksPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.positions.size());
        for (BlockPos pos : packet.positions) {
            buf.writeBlockPos(pos);
        }
        buf.writeEnum(packet.clickedFace);
    }

    public static PlaceBlocksPacket decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<BlockPos> positions = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            positions.add(buf.readBlockPos());
        }
        Direction face = buf.readEnum(Direction.class);
        return new PlaceBlocksPacket(positions, face);
    }

    public static void handle(PlaceBlocksPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> ServerBuildHandler.handlePlaceBlocks(packet, ctx));
        ctx.setPacketHandled(true);
    }
}
