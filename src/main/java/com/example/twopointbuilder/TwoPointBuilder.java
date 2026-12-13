package com.example.twopointbuilder;

import com.example.twopointbuilder.client.ClientBuildHandler;
import com.example.twopointbuilder.client.HudRenderer;
import com.example.twopointbuilder.client.ModKeyBindings;
import com.example.twopointbuilder.client.PreviewRenderer;
import com.example.twopointbuilder.network.ModNetwork;
import com.example.twopointbuilder.server.PlayerBuildData;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

@Mod("twopointbuilder")
public class TwoPointBuilder {

    public static final String MOD_ID = "twopointbuilder";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TwoPointBuilder(IEventBus modEventBus) {
        modEventBus.addListener(this::registerNetwork);
        modEventBus.addListener(this::registerKeyMappings);
        modEventBus.addListener(HudRenderer::onRegisterHudLayers);

        NeoForge.EVENT_BUS.addListener(this::onPlayerLogout);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLogin);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            NeoForge.EVENT_BUS.addListener(ClientBuildHandler::onClientTick);
            NeoForge.EVENT_BUS.addListener(ClientBuildHandler::onKeyInput);
            NeoForge.EVENT_BUS.addListener(ClientBuildHandler::onInteractionKey);
            NeoForge.EVENT_BUS.addListener(PreviewRenderer::onSubmitCustomGeometry);
        }

        LOGGER.info("[Two Point Builder] Mod loaded!");
    }

    private void registerNetwork(final RegisterPayloadHandlersEvent event) {
        ModNetwork.register(event);
    }

    private void registerKeyMappings(final RegisterKeyMappingsEvent event) {
        ModKeyBindings.registerAll(event);
    }

    private void onPlayerLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        var reachAttr = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if (reachAttr != null) {
            reachAttr.removeModifier(PlayerBuildData.REACH_MODIFIER_ID);
        }

        PlayerBuildData.onPlayerLogout(player.getUUID());
        LOGGER.debug("[Two Point Builder] Cleaned up data for: {}", player.getName().getString());
    }

    private void onPlayerLogin(final PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        var reachAttr = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if (reachAttr != null) {
            reachAttr.removeModifier(PlayerBuildData.REACH_MODIFIER_ID);
        }
    }
}
