package com.example.twopointbuilder.network;

import com.example.twopointbuilder.TwoPointBuilder;
import com.example.twopointbuilder.build.BuildMode;
import com.example.twopointbuilder.server.PlayerBuildData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncModePacket {

    private final int modeOrdinal;

    public SyncModePacket(int modeOrdinal) {
        this.modeOrdinal = modeOrdinal;
    }

    public int modeOrdinal() {
        return modeOrdinal;
    }

    public static void encode(SyncModePacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.modeOrdinal);
    }

    public static SyncModePacket decode(FriendlyByteBuf buf) {
        return new SyncModePacket(buf.readVarInt());
    }

    public static void handle(SyncModePacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            BuildMode[] modes = BuildMode.values();
            BuildMode mode = (packet.modeOrdinal >= 0 && packet.modeOrdinal < modes.length)
                    ? modes[packet.modeOrdinal] : BuildMode.NORMAL;

            PlayerBuildData.setMode(player.getUUID(), mode);

            // No attribute modifier needed for 1.20.1; server validates distance manually
            TwoPointBuilder.LOGGER.debug("[Two Point Builder] Player {} switched to mode: {}",
                    player.getName().getString(), mode);
        });
        ctx.setPacketHandled(true);
    }
}
