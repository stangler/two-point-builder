package com.example.effortlesslite;

import com.example.effortlesslite.client.ClientBuildHandler;
import com.example.effortlesslite.client.HudRenderer;
import com.example.effortlesslite.client.ModKeyBindings;
import com.example.effortlesslite.client.PreviewRenderer;
import com.example.effortlesslite.network.ModNetwork;
import com.example.effortlesslite.server.PlayerBuildData;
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

@Mod("effortlesslite")
public class EffortlessLite {

    public static final String MOD_ID = "effortlesslite";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EffortlessLite(IEventBus modEventBus) {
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

        LOGGER.info("[Effortless Lite] Mod loaded!");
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
        LOGGER.debug("[Effortless Lite] Cleaned up data for: {}", player.getName().getString());
    }

    private void onPlayerLogin(final PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        var reachAttr = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if (reachAttr != null) {
            reachAttr.removeModifier(PlayerBuildData.REACH_MODIFIER_ID);
        }
    }
}