package com.example.twopointbuilder.client;

import com.example.twopointbuilder.build.BuildMode;
import com.example.twopointbuilder.build.BuildState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class HudRenderer {

    @SubscribeEvent
    public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.options.hideGui) return;

        GuiGraphics guiGraphics = event.getGuiGraphics();
        BuildMode mode = BuildState.mode;
        boolean isErase = mode.isErase();

        int x = 6;
        int y = 6;
        int lineHeight = 10;

        String modeText = isErase
                ? "§c" + mode.getDisplayName()
                : "§b" + mode.getDisplayName();
        String mirrorText = "§7| Mirror: " + BuildState.mirror.getDisplayName();
        guiGraphics.drawString(mc.font, "§f[TPB] " + modeText + " " + mirrorText,
                x, y, 0xFFFFFFFF, false);
        y += lineHeight;

        if (!BuildState.isFirstPositionSet()) {
            String action = (mode == BuildMode.NORMAL || mode == BuildMode.ERASE_NORMAL)
                    ? (isErase ? "Right-click to erase 1 block" : "Right-click to place 1 block")
                    : "Right-click to set the start point";
            guiGraphics.drawString(mc.font,
                    "§7" + action + "  §8[Escape: Cancel]",
                    x, y, 0xFFFFFFFF, false);
        } else {
            guiGraphics.drawString(mc.font,
                    "§7Right-click to set the end point" + (isErase ? " (confirm erase)" : "") + "  §8[Escape: Cancel]",
                    x, y, 0xFFFFFFFF, false);
        }
        y += lineHeight;

        int lineColor = isErase ? 0xFFCC0000 : 0xFF00CCCC;
        guiGraphics.fill(x, y, x + 140, y + 1, lineColor);
        y += 4;

        DimensionDisplayState dim = DimensionDisplayState.INSTANCE;
        if (dim.shouldDisplay()) {
            float alpha = dim.getFadeAlpha();
            int a = Math.max(1, (int) (alpha * 255));

            int dx = dim.getSizeX();
            int dy = dim.getSizeY();
            int dz = dim.getSizeZ();
            String dimText = formatDimText(dx, dy, dz);

            boolean previewing = BuildState.isFirstPositionSet();
            String arrow = previewing ? " §e>" : "";

            int dimColor = (a << 24) | 0xFFFFFF;
            guiGraphics.drawString(mc.font, dimText + arrow, x, y, dimColor, false);
            y += lineHeight;

            int total = dx * dy * dz;
            String totalLabel = isErase
                    ? "§cTotal: " + total + " blocks to erase"
                    : "§fTotal: " + total + " blocks";
            int totalColor = (a << 24) | (isErase ? 0xFF4444 : 0xFFFFFF);
            guiGraphics.drawString(mc.font, totalLabel, x, y, totalColor, false);
        }
    }

    private static String formatDimText(int dx, int dy, int dz) {
        if (dy == 1 && dz == 1) return dx + (dx == 1 ? " block" : " blocks");
        if (dy == 1)             return dx + " blocks x " + dz + " blocks";
        if (dz == 1)             return dx + " blocks x " + dy + " blocks";
        return dx + " x " + dy + " x " + dz + " blocks";
    }
}
