package com.example.twopointbuilder.build;

import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;

/**
 * Holds the client-side build state
 * Managed as static fields, singleton-style
 */
public class BuildState {

    /** Current build mode */
    public static BuildMode mode = BuildMode.NORMAL;

    /** Current mirror axis */
    public static MirrorAxis mirror = MirrorAxis.NONE;

    /** Start point (null = not set yet) */
    @Nullable
    public static BlockPos firstPos = null;

    /** Click cooldown to prevent double-fire from InteractionKeyMappingTriggered */
    public static int clickCooldown = 0;

    /** Whether the start point has been set */
    public static boolean isFirstPositionSet() {
        return firstPos != null;
    }

    /** Resets the start point (when a mode is interrupted) */
    public static void reset() {
        firstPos = null;
    }

    /** Ticks the click cooldown; call once per client tick */
    public static void tickCooldown() {
        if (clickCooldown > 0) {
            clickCooldown--;
        }
    }

    /** Switches to the next build mode */
    public static void cycleMode() {
        mode = mode.next();
        reset(); // Also reset the start point
    }

    /** Switches to the next mirror axis */
    public static void cycleMirror() {
        mirror = mirror.next();
    }

    /** Builds the status string shown on the HUD */
    public static String getStatusText() {
        if (mode == BuildMode.NORMAL) {
            return "§7[Two Point Builder] §fNormal Mode";
        }
        String mirrorStr = mirror == MirrorAxis.NONE ? "" : " §e| Mirror: " + mirror.getDisplayName();
        String posStr = isFirstPositionSet()
                ? " §a| Start: " + firstPos.toShortString() + " → §bRight-click to set the end point"
                : " §7| §bRight-click to set the start point";
        return "§7[Two Point Builder] §f" + mode.getDisplayName() + mirrorStr + posStr;
    }
}