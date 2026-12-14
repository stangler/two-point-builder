package com.example.twopointbuilder.network;

import com.example.twopointbuilder.server.ServerBuildHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RedoPacket {

    public RedoPacket() {
    }

    public static void encode(RedoPacket packet, FriendlyByteBuf buf) {
        // No data to encode
    }

    public static RedoPacket decode(FriendlyByteBuf buf) {
        return new RedoPacket();
    }

    public static void handle(RedoPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> ServerBuildHandler.handleRedo(ctx));
        ctx.setPacketHandled(true);
    }
}
