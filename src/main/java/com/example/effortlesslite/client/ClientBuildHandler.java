package com.example.effortlesslite.client;

import com.example.effortlesslite.build.BlockCalculator;
import com.example.effortlesslite.build.BuildMode;
import com.example.effortlesslite.build.BuildState;
import com.example.effortlesslite.network.DeleteBlocksPacket;
import com.example.effortlesslite.network.PlaceBlocksPacket;
import com.example.effortlesslite.network.RedoPacket;
import com.example.effortlesslite.network.SyncModePacket;
import com.example.effortlesslite.network.UndoPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.List;

public class ClientBuildHandler {

    public static final double EXTENDED_REACH = 32.0;

    /** PreviewRenderer から参照するプレビューブロックリスト */
    public static List<BlockPos> previewBlocks = List.of();

    public static void onClientTick(LevelTickEvent.Post event) {
        DimensionDisplayState.INSTANCE.tick();

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            previewBlocks = List.of();
            return;
        }

        BuildMode mode = BuildState.mode;

        if (BuildState.isFirstPositionSet() && mode != BuildMode.NORMAL && mode != BuildMode.ERASE_NORMAL) {
            HitResult hit = mc.player.pick(EXTENDED_REACH, 0.0f, false);
            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockHitResult blockHit = (BlockHitResult) hit;

                // 削除モード: クリックしたブロック自体を対象にする
                // 配置モード: クリックした面の隣（空気の位置）を対象にする
                BlockPos cursorPos = mode.isErase()
                        ? blockHit.getBlockPos()
                        : blockHit.getBlockPos().relative(blockHit.getDirection());

                BlockPos playerPos = mc.player.blockPosition();
                previewBlocks = BlockCalculator.calculate(
                        mode.toBaseMode(),
                        BuildState.firstPos,
                        cursorPos,
                        BuildState.mirror,
                        playerPos);

                DimensionDisplayState.INSTANCE.updatePreview(BuildState.firstPos, cursorPos);
            }
        } else {
            previewBlocks = List.of();
        }
    }

    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null)
            return;

        if (ModKeyBindings.MODE_TOGGLE.consumeClick()) {
            BuildState.cycleMode();
            ClientPacketDistributor.sendToServer(new SyncModePacket(BuildState.mode.ordinal()));
            DimensionDisplayState.INSTANCE.clearPreview();
            sendHudMessage(mc, "§fBuild Mode: §e" + BuildState.mode.getDisplayName());
        }

        if (ModKeyBindings.MIRROR_TOGGLE.consumeClick()) {
            BuildState.cycleMirror();
            sendHudMessage(mc, "§fMirror: §e" + BuildState.mirror.getDisplayName());
        }

        if (ModKeyBindings.UNDO.consumeClick()) {
            ClientPacketDistributor.sendToServer(new UndoPacket());
            sendHudMessage(mc, "§eUndo");
        }

        if (ModKeyBindings.REDO.consumeClick()) {
            ClientPacketDistributor.sendToServer(new RedoPacket());
            sendHudMessage(mc, "§eRedo");
        }

        if (ModKeyBindings.CANCEL.consumeClick()) {
            if (BuildState.isFirstPositionSet()) {
                BuildState.reset();
                DimensionDisplayState.INSTANCE.clearPreview();
                sendHudMessage(mc, "§cBuild cancelled");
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

        // ── 単一ブロック削除（ERASE_NORMAL）──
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
            sendHudMessage(mc, "§c1 ブロックを削除しました");
            return;
        }

        // ── 範囲削除（ERASE_LINE / WALL / FLOOR / CUBE）──
        if (mode.isErase()) {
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

        // ── 以下は配置処理 ──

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
            sendHudMessage(mc, "§a1 ブロックを配置しました");
            return;
        }

        if (!holdingBlock)
            return;
        event.setCanceled(true);
        event.setSwingHand(false);

        HitResult hit = mc.player.pick(EXTENDED_REACH, 0.0f, false);
        if (hit.getType() != HitResult.Type.BLOCK)
            return;

        BlockHitResult blockHit = (BlockHitResult) hit;
        BlockPos targetPos = blockHit.getBlockPos().relative(blockHit.getDirection());
        processBuildClick(mc, targetPos, blockHit.getDirection());
    }

    /** 範囲削除の2クリック処理 */
    private static void processEraseClick(Minecraft mc, BlockPos targetPos) {
        if (!BuildState.isFirstPositionSet()) {
            BuildState.firstPos = targetPos;
            sendHudMessage(mc, "§c削除始点: §f" + targetPos.toShortString()
                    + " §7| 次のクリックで終点を設定");
        } else {
            BlockPos playerPos = mc.player.blockPosition();
            List<BlockPos> positions = BlockCalculator.calculate(
                    BuildState.mode.toBaseMode(),
                    BuildState.firstPos,
                    targetPos,
                    BuildState.mirror,
                    playerPos);

            if (positions.isEmpty()) {
                sendHudMessage(mc, "§c削除するブロックがありません");
                return;
            }

            ClientPacketDistributor.sendToServer(new DeleteBlocksPacket(positions));
            DimensionDisplayState.INSTANCE.onPlaced(BuildState.firstPos, targetPos);
            sendHudMessage(mc, "§c" + positions.size() + " ブロックを削除しました");

            BuildState.reset();
        }
    }

    /** 範囲配置の2クリック処理 */
    private static void processBuildClick(Minecraft mc, BlockPos targetPos, Direction direction) {
        if (!BuildState.isFirstPositionSet()) {
            BuildState.firstPos = targetPos;
            sendHudMessage(mc, "§aStart: §f" + targetPos.toShortString()
                    + " §7| 次のクリックで終点を設定");
        } else {
            BlockPos playerPos = mc.player.blockPosition();
            List<BlockPos> positions = BlockCalculator.calculate(
                    BuildState.mode,
                    BuildState.firstPos,
                    targetPos,
                    BuildState.mirror,
                    playerPos);

            if (positions.isEmpty()) {
                sendHudMessage(mc, "§c配置するブロックがありません");
                return;
            }

            ClientPacketDistributor.sendToServer(new PlaceBlocksPacket(positions, direction));
            DimensionDisplayState.INSTANCE.onPlaced(BuildState.firstPos, targetPos);
            sendHudMessage(mc, "§a" + positions.size() + " ブロックを配置しました");

            BuildState.reset();
        }
    }

    private static void sendHudMessage(Minecraft mc, String message) {
        if (mc.player != null) {
            // TODO 未確定: displayClientMessage(Component, boolean) が LocalPlayer から見つからない。
            // 26.1で action bar 表示APIが Player から Gui 側に移動した可能性が高い。
            // 手元のIDEで LocalPlayer / Player を「実装を検索」し、旧 displayClientMessage(component, true)
            // 相当（アクションバー表示）が今どこに行ったか確認して以下を修正すること。
            // 暫定: Gui#setOverlayMessage が現存する場合はこちらに置き換え。
            mc.gui.setOverlayMessage(Component.literal(message), false);
        }
    }
}