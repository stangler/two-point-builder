package com.example.twopointbuilder.network;

import com.example.twopointbuilder.TwoPointBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {

    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TwoPointBuilder.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        int id = 0;

        CHANNEL.registerMessage(id++, PlaceBlocksPacket.class,
                PlaceBlocksPacket::encode,
                PlaceBlocksPacket::decode,
                PlaceBlocksPacket::handle);

        CHANNEL.registerMessage(id++, DeleteBlocksPacket.class,
                DeleteBlocksPacket::encode,
                DeleteBlocksPacket::decode,
                DeleteBlocksPacket::handle);

        CHANNEL.registerMessage(id++, UndoPacket.class,
                UndoPacket::encode,
                UndoPacket::decode,
                UndoPacket::handle);

        CHANNEL.registerMessage(id++, RedoPacket.class,
                RedoPacket::encode,
                RedoPacket::decode,
                RedoPacket::handle);

        CHANNEL.registerMessage(id++, SyncModePacket.class,
                SyncModePacket::encode,
                SyncModePacket::decode,
                SyncModePacket::handle);
    }

    public static SimpleChannel getChannel() {
        return CHANNEL;
    }
}
