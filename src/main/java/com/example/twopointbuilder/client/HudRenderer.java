package com.example.twopointbuilder.client;

import com.example.twopointbuilder.build.BuildMode;
import com.example.twopointbuilder.build.BuildState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

public class HudRenderer {

    private static final String MOD_ID = "twopointbuilder";

    public static void onRegisterHudLayers(RegisterHudLayersEvent event) {
        event.registerAbove(VanillaHudLayers.HOTBAR, Identifier.fromNamespaceAndPath(MOD_ID, "hud"), graphics -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            if (mc.gui.hud.isHidden()) return;

            BuildMode mode = BuildState.mode;
            boolean isErase = mode.isErase();

            int x = 6;
            int y = 6;
            int lineHeight = 10;

            MutableComponent modeName = Component.translatable(mode.getTranslationKey())
                    .withStyle(isErase ? ChatFormatting.RED : ChatFormatting.AQUA);
            MutableComponent mirrorName = Component.translatable(BuildState.mirror.getTranslationKey())
                    .withStyle(ChatFormatting.GRAY);
            MutableComponent line1 = Component.literal("[TPB] ").withStyle(ChatFormatting.WHITE)
                    .append(modeName)
                    .append(Component.translatable("hud.twopointbuilder.mirror_suffix", mirrorName)
                            .withStyle(ChatFormatting.GRAY));
            graphics.text(mc.font, line1, x, y, 0xFFFFFFFF, false);
            y += lineHeight;

            MutableComponent action;
            if (!BuildState.isFirstPositionSet()) {
                if (mode == BuildMode.NORMAL || mode == BuildMode.ERASE_NORMAL) {
                    action = Component.translatable(isErase
                            ? "hud.twopointbuilder.action.erase_one"
                            : "hud.twopointbuilder.action.place_one");
                } else {
                    action = Component.translatable("hud.twopointbuilder.action.set_start");
                }
            } else {
                action = Component.translatable(isErase
                        ? "hud.twopointbuilder.action.set_end_erase"
                        : "hud.twopointbuilder.action.set_end");
            }
            action = action.copy().withStyle(ChatFormatting.GRAY);
            MutableComponent cancel = Component.translatable("hud.twopointbuilder.action.cancel")
                    .withStyle(ChatFormatting.DARK_GRAY);
            graphics.text(mc.font,
                    Component.translatable("hud.twopointbuilder.action_line", action, cancel)
                            .withStyle(ChatFormatting.GRAY),
                    x, y, 0xFFFFFFFF, false);
            y += lineHeight;

            int lineColor = isErase ? 0xFFCC0000 : 0xFF00CCCC;
            graphics.fill(x, y, x + 140, y + 1, lineColor);
            y += 4;

            DimensionDisplayState dim = DimensionDisplayState.INSTANCE;
            if (dim.shouldDisplay()) {
                float alpha = dim.getFadeAlpha();
                int a = Math.max(1, (int) (alpha * 255));

                int dx = dim.getSizeX();
                int dy = dim.getSizeY();
                int dz = dim.getSizeZ();
                MutableComponent dimText = formatDimText(dx, dy, dz);

                boolean previewing = BuildState.isFirstPositionSet();
                if (previewing) {
                    dimText.append(Component.literal(" "))
                            .append(Component.literal("▶").withStyle(ChatFormatting.YELLOW));
                }

                int dimColor = (a << 24) | 0xFFFFFF;
                graphics.text(mc.font, dimText, x, y, dimColor, false);
                y += lineHeight;

                int total = dx * dy * dz;
                MutableComponent totalLabel = Component.translatable(
                        isErase
                                ? "hud.twopointbuilder.hud.total_erase"
                                : "hud.twopointbuilder.hud.total",
                        total).withStyle(isErase ? ChatFormatting.RED : ChatFormatting.WHITE);
                int totalColor = (a << 24) | (isErase ? 0xFF4444 : 0xFFFFFF);
                graphics.text(mc.font, totalLabel, x, y, totalColor, false);
            }
        });
    }

    private static MutableComponent formatDimText(int dx, int dy, int dz) {
        if (dy == 1 && dz == 1) {
            return Component.translatable(dx == 1
                    ? "hud.twopointbuilder.dim.size_one"
                    : "hud.twopointbuilder.dim.size_plural", dx);
        }
        if (dy == 1) return Component.translatable("hud.twopointbuilder.dim.size_2d", dx, dz);
        if (dz == 1) return Component.translatable("hud.twopointbuilder.dim.size_2d", dx, dy);
        return Component.translatable("hud.twopointbuilder.dim.size_3d", dx, dy, dz);
    }
}
