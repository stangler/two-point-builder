package com.example.twopointbuilder.build;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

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

    /** Builds the status text shown on the HUD */
    public static Component getStatusText() {
        MutableComponent prefix = Component.literal("[Two Point Builder] ")
                .withStyle(ChatFormatting.GRAY);
        if (mode == BuildMode.NORMAL) {
            return prefix.append(Component.translatable("status.twopointbuilder.normal_mode")
                    .withStyle(ChatFormatting.WHITE));
        }
        MutableComponent text = prefix.append(Component.translatable(mode.getTranslationKey())
                .withStyle(ChatFormatting.WHITE));
        if (mirror != MirrorAxis.NONE) {
            text.append(Component.translatable("status.twopointbuilder.mirror",
                    Component.translatable(mirror.getTranslationKey()).withStyle(ChatFormatting.YELLOW))
                    .withStyle(ChatFormatting.YELLOW));
        }
        text.append(isFirstPositionSet()
                ? Component.translatable("status.twopointbuilder.start_set", firstPos.toShortString())
                        .withStyle(ChatFormatting.GREEN)
                : Component.translatable("status.twopointbuilder.start_unset")
                        .withStyle(ChatFormatting.GRAY));
        return text;
    }
}
