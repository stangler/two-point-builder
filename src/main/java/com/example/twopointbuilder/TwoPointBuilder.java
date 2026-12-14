package com.example.twopointbuilder;

import com.example.twopointbuilder.client.ClientBuildHandler;
import com.example.twopointbuilder.client.HudRenderer;
import com.example.twopointbuilder.client.ModKeyBindings;
import com.example.twopointbuilder.client.PreviewRenderer;
import com.example.twopointbuilder.network.ModNetwork;
import com.example.twopointbuilder.server.PlayerBuildData;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod("twopointbuilder")
public class TwoPointBuilder {

    public static final String MOD_ID = "twopointbuilder";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TwoPointBuilder() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModNetwork.register();

        modEventBus.addListener(this::clientSetup);

        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLogout);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLogin);

        LOGGER.info("[Two Point Builder] Mod loaded!");
    }

    private void clientSetup(FMLClientSetupEvent event) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
            modEventBus.addListener(ModKeyBindings::registerAll);
            MinecraftForge.EVENT_BUS.register(HudRenderer.class);
            MinecraftForge.EVENT_BUS.register(ClientBuildHandler.class);
            MinecraftForge.EVENT_BUS.register(PreviewRenderer.class);
        }
    }

    private void onPlayerLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        PlayerBuildData.onPlayerLogout(player.getUUID());
        LOGGER.debug("[Two Point Builder] Cleaned up data for: {}", player.getName().getString());
    }

    private void onPlayerLogin(final PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // No attribute modifier needed for 1.20.1; server validates distance manually
    }
}
