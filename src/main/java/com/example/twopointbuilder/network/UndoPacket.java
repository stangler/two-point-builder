package com.example.twopointbuilder.network;

import com.example.twopointbuilder.server.ServerBuildHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class UndoPacket {

    public UndoPacket() {
    }

    public static void encode(UndoPacket packet, FriendlyByteBuf buf) {
        // No data to encode
    }

    public static UndoPacket decode(FriendlyByteBuf buf) {
        return new UndoPacket();
    }

    public static void handle(UndoPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> ServerBuildHandler.handleUndo(ctx));
        ctx.setPacketHandled(true);
    }
}
