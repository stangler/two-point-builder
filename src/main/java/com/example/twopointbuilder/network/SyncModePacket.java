package com.example.twopointbuilder.network;

import com.example.twopointbuilder.TwoPointBuilder;
import com.example.twopointbuilder.build.BuildMode;
import com.example.twopointbuilder.server.PlayerBuildData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client → Server: build mode sync packet
 *
 * Notifies the server when the build mode changes on the client.
 * Depending on the mode, the server adjusts the BLOCK_INTERACTION_RANGE attribute
 * to enable or disable extended reach.
 */
public record SyncModePacket(int modeOrdinal) implements CustomPacketPayload {

    public static final Type<SyncModePacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(TwoPointBuilder.MOD_ID, "sync_mode")
    );

    public static final StreamCodec<FriendlyByteBuf, SyncModePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            SyncModePacket::modeOrdinal,
            SyncModePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            BuildMode[] modes = BuildMode.values();
            BuildMode mode = (modeOrdinal >= 0 && modeOrdinal < modes.length)
                    ? modes[modeOrdinal] : BuildMode.NORMAL;

            PlayerBuildData.setMode(player.getUUID(), mode);

            // ─ Update the extended reach attribute ─
            // Uses the vanilla BLOCK_INTERACTION_RANGE attribute (Minecraft 1.20.5+)
            var reachAttr = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
            if (reachAttr != null) {
                // Remove the existing modifier, then re-apply it
                reachAttr.removeModifier(PlayerBuildData.REACH_MODIFIER_ID);
                if (mode != BuildMode.NORMAL) {
                    reachAttr.addTransientModifier(new AttributeModifier(
                            PlayerBuildData.REACH_MODIFIER_ID,
                            PlayerBuildData.EXTENDED_REACH_BONUS,
                            AttributeModifier.Operation.ADD_VALUE
                    ));
                }
            }

            TwoPointBuilder.LOGGER.debug("[Two Point Builder] Player {} switched to mode: {}",
                    player.getName().getString(), mode);
        });
    }
}
