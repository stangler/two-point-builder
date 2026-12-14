package com.example.twopointbuilder.network;

import com.example.twopointbuilder.server.ServerBuildHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class DeleteBlocksPacket {

    private final List<BlockPos> positions;

    public DeleteBlocksPacket(List<BlockPos> positions) {
        this.positions = positions;
    }

    public List<BlockPos> positions() {
        return positions;
    }

    public static void encode(DeleteBlocksPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.positions.size());
        for (BlockPos pos : packet.positions) {
            buf.writeBlockPos(pos);
        }
    }

    public static DeleteBlocksPacket decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<BlockPos> positions = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            positions.add(buf.readBlockPos());
        }
        return new DeleteBlocksPacket(positions);
    }

    public static void handle(DeleteBlocksPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> ServerBuildHandler.handleDeleteBlocks(packet, ctx));
        ctx.setPacketHandled(true);
    }
}
