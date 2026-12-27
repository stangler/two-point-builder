package com.example.twopointbuilder.client;

import com.example.twopointbuilder.build.BlockCalculator;
import com.example.twopointbuilder.build.BuildMode;
import com.example.twopointbuilder.build.BuildState;
import com.example.twopointbuilder.network.DeleteBlocksPacket;
import com.example.twopointbuilder.network.PlaceBlocksPacket;
import com.example.twopointbuilder.network.RedoPacket;
import com.example.twopointbuilder.network.SyncModePacket;
import com.example.twopointbuilder.network.UndoPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.List;

public class ClientBuildHandler {

    public static final double EXTENDED_REACH = 32.0;
    public static final double AIR_TARGET_DISTANCE = 6.0;

    /** Preview block list referenced by PreviewRenderer */
    public static List<BlockPos> previewBlocks = List.of();

    private record PlaceTarget(BlockPos pos, Direction dir) {}

    private static PlaceTarget resolvePlaceTarget(Minecraft mc, BuildMode mode) {
        HitResult hit = mc.player.pick(EXTENDED_REACH, 0.0f, false);
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            if (mode.isErase()) {
                return new PlaceTarget(blockHit.getBlockPos(), blockHit.getDirection());
            } else {
                return new PlaceTarget(
                    blockHit.getBlockPos().relative(blockHit.getDirection()),
                    blockHit.getDirection()
                );
            }
        }
        // air target for placement modes only
        if (!mode.isErase()) {
            Vec3 eye = mc.player.getEyePosition(0.0f);
            Vec3 view = mc.player.getViewVector(0.0f);
            Vec3 target = eye.add(view.x * AIR_TARGET_DISTANCE, view.y * AIR_TARGET_DISTANCE, view.z * AIR_TARGET_DISTANCE);
            BlockPos airPos = BlockPos.containing(target.x, target.y, target.z);
            Direction dir = mc.player.getDirection().getOpposite();
            return new PlaceTarget(airPos, dir);
        }
        return null;
    }

    public static void onClientTick(LevelTickEvent.Post event) {
        BuildState.tickCooldown();

        DimensionDisplayState.INSTANCE.tick();

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.screen() != null) {
            previewBlocks = List.of();
            return;
        }

        BuildMode mode = BuildState.mode;

        if (BuildState.isFirstPositionSet() && mode != BuildMode.NORMAL && mode != BuildMode.ERASE_NORMAL) {
            PlaceTarget target = resolvePlaceTarget(mc, mode);
            if (target != null) {
                BlockPos playerPos = mc.player.blockPosition();
                previewBlocks = BlockCalculator.calculate(
                        mode,
                        BuildState.firstPos,
                        target.pos,
                        BuildState.mirror,
                        playerPos);

                DimensionDisplayState.INSTANCE.updatePreview(BuildState.firstPos, target.pos);
            } else {
                previewBlocks = List.of();
            }
        } else {
            previewBlocks = List.of();
        }
    }

    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.screen() != null)
            return;

        if (ModKeyBindings.MODE_TOGGLE.consumeClick()) {
            BuildState.cycleMode();
            ClientPacketDistributor.sendToServer(new SyncModePacket(BuildState.mode.ordinal()));
            DimensionDisplayState.INSTANCE.clearPreview();
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.mode_changed",
                    Component.translatable(BuildState.mode.getTranslationKey()).withStyle(ChatFormatting.YELLOW))
                    .withStyle(ChatFormatting.WHITE));
        }

        if (ModKeyBindings.MIRROR_TOGGLE.consumeClick()) {
            BuildState.cycleMirror();
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.mirror_changed",
                    Component.translatable(BuildState.mirror.getTranslationKey()).withStyle(ChatFormatting.YELLOW))
                    .withStyle(ChatFormatting.WHITE));
        }

        if (ModKeyBindings.UNDO.consumeClick()) {
            ClientPacketDistributor.sendToServer(new UndoPacket());
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.undo")
                    .withStyle(ChatFormatting.YELLOW));
        }

        if (ModKeyBindings.REDO.consumeClick()) {
            ClientPacketDistributor.sendToServer(new RedoPacket());
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.redo")
                    .withStyle(ChatFormatting.YELLOW));
        }

        if (ModKeyBindings.CANCEL.consumeClick()) {
            if (BuildState.isFirstPositionSet()) {
                BuildState.reset();
                DimensionDisplayState.INSTANCE.clearPreview();
                sendHudMessage(mc, Component.translatable("message.twopointbuilder.cancelled")
                        .withStyle(ChatFormatting.RED));
            }
        }
    }

    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND)
            return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null)
            return;

        BuildMode mode = BuildState.mode;

        // ── Single block erase (ERASE_NORMAL) ──
        if (mode == BuildMode.ERASE_NORMAL) {
            event.setCanceled(true);
            event.setSwingHand(false);
            HitResult hit = mc.player.pick(EXTENDED_REACH, 0.0f, false);
            if (hit.getType() != HitResult.Type.BLOCK)
                return;
            BlockHitResult blockHit = (BlockHitResult) hit;
            BlockPos targetPos = blockHit.getBlockPos();
            ClientPacketDistributor.sendToServer(new DeleteBlocksPacket(List.of(targetPos)));
            DimensionDisplayState.INSTANCE.onPlaced(targetPos, targetPos);
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.erased_one")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        // ── Area erase (ERASE_BOX) ──
        if (mode.isErase()) {
            if (BuildState.clickCooldown > 0) return;
            event.setCanceled(true);
            event.setSwingHand(false);
            HitResult hit = mc.player.pick(EXTENDED_REACH, 0.0f, false);
            if (hit.getType() != HitResult.Type.BLOCK)
                return;
            BlockHitResult blockHit = (BlockHitResult) hit;
            BlockPos targetPos = blockHit.getBlockPos();
            processEraseClick(mc, targetPos);
            return;
        }

        // ── Placement handling below ──

        boolean holdingBlock = mc.player.getMainHandItem().getItem() instanceof BlockItem;

        if (mode == BuildMode.NORMAL) {
            if (!holdingBlock)
                return;
            event.setCanceled(true);
            event.setSwingHand(false);
            HitResult hit = mc.player.pick(EXTENDED_REACH, 0.0f, false);
            if (hit.getType() != HitResult.Type.BLOCK)
                return;
            BlockHitResult blockHit = (BlockHitResult) hit;
            BlockPos targetPos = blockHit.getBlockPos().relative(blockHit.getDirection());
            ClientPacketDistributor.sendToServer(new PlaceBlocksPacket(List.of(targetPos), blockHit.getDirection()));
            DimensionDisplayState.INSTANCE.onPlaced(targetPos, targetPos);
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.placed_one")
                    .withStyle(ChatFormatting.GREEN));
            return;
        }

        if (!holdingBlock)
            return;

        // Area placement (BOX)
        if (BuildState.clickCooldown > 0) return;
        event.setCanceled(true);
        event.setSwingHand(false);

        PlaceTarget target = resolvePlaceTarget(mc, mode);
        if (target == null)
            return;

        processBuildClick(mc, target.pos, target.dir);
    }

    /** Two-click handling for area erase */
    private static void processEraseClick(Minecraft mc, BlockPos targetPos) {
        if (!BuildState.isFirstPositionSet()) {
            BuildState.firstPos = targetPos;
            BuildState.clickCooldown = 5;
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.erase_start",
                    Component.literal(targetPos.toShortString()).withStyle(ChatFormatting.WHITE))
                    .withStyle(ChatFormatting.RED));
        } else {
            BlockPos playerPos = mc.player.blockPosition();
            List<BlockPos> positions = BlockCalculator.calculate(
                    BuildState.mode.toBaseMode(),
                    BuildState.firstPos,
                    targetPos,
                    BuildState.mirror,
                    playerPos);

            if (positions.isEmpty()) {
                sendHudMessage(mc, Component.translatable("message.twopointbuilder.no_blocks_erase")
                        .withStyle(ChatFormatting.RED));
                return;
            }

            ClientPacketDistributor.sendToServer(new DeleteBlocksPacket(positions));
            DimensionDisplayState.INSTANCE.onPlaced(BuildState.firstPos, targetPos);
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.erased_many", positions.size())
                    .withStyle(ChatFormatting.RED));

            BuildState.reset();
        }
    }

    /** Two-click handling for area placement */
    private static void processBuildClick(Minecraft mc, BlockPos targetPos, Direction direction) {
        if (!BuildState.isFirstPositionSet()) {
            BuildState.firstPos = targetPos;
            BuildState.clickCooldown = 5;
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.start",
                    Component.literal(targetPos.toShortString()).withStyle(ChatFormatting.WHITE))
                    .withStyle(ChatFormatting.GREEN));
        } else {
            BlockPos playerPos = mc.player.blockPosition();
            List<BlockPos> positions = BlockCalculator.calculate(
                    BuildState.mode,
                    BuildState.firstPos,
                    targetPos,
                    BuildState.mirror,
                    playerPos);

            if (positions.isEmpty()) {
                sendHudMessage(mc, Component.translatable("message.twopointbuilder.no_blocks_place")
                        .withStyle(ChatFormatting.RED));
                return;
            }

            ClientPacketDistributor.sendToServer(new PlaceBlocksPacket(positions, direction));
            DimensionDisplayState.INSTANCE.onPlaced(BuildState.firstPos, targetPos);
            sendHudMessage(mc, Component.translatable("message.twopointbuilder.placed_many", positions.size())
                    .withStyle(ChatFormatting.GREEN));

            BuildState.reset();
        }
    }

    private static void sendHudMessage(Minecraft mc, Component message) {
        if (mc.player != null) {
            mc.gui.hud.setOverlayMessage(message, false);
        }
    }
}