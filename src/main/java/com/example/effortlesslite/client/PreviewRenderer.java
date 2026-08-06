package com.example.effortlesslite.client;

import com.example.effortlesslite.build.BuildState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public class PreviewRenderer {

    // 26.1: RenderLevelStageEvent は abstract 化され Stage enum + getStage() が廃止。
    // AFTER_TRANSLUCENT_BLOCKS 相当は個別サブイベントクラス RenderLevelStageEvent.AfterTranslucentBlocks。
    public static void onRenderLevel(RenderLevelStageEvent.AfterTranslucentBlocks event) {
        // ClientBuildHandler が毎ティック計算したプレビューブロックリストを使う
        if (ClientBuildHandler.previewBlocks.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // 削除モード = 赤、配置モード = シアン
        boolean isErase = BuildState.mode.isErase();
        float r = isErase ? 1.0f : 0.0f;
        float g = isErase ? 0.0f : 1.0f;
        float b = isErase ? 0.0f : 1.0f;
        float alpha = 0.8f;

        // TODO 未確定: AfterTranslucentBlocks に getPoseStack() が存在する前提（AfterSkyの
        // コンストラクタ実装例から推測）。ビルドエラーが出たらIDEでコンストラクタ引数を
        // 確認し、正しいgetterに差し替えること。
        PoseStack poseStack = event.getPoseStack();

        // 26.1: event.getCamera() 廃止。Camera はレンダースレッド上で直接取得可能。
        Vec3 camPos = mc.gameRenderer.getMainCamera().position();

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderTypes.lines());

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        int color = ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);

        for (BlockPos pos : ClientBuildHandler.previewBlocks) {
            AABB box = new AABB(pos).inflate(0.002);
            // 26.1: ShapeRenderer.renderLineBox は廃止され、renderShape(VoxelShape) に置き換えられた。
            // AABB を VoxelShape に変換して描画する。
            ShapeRenderer.renderShape(poseStack, consumer, Shapes.create(box), 0, 0, 0, color, alpha);
        }

        poseStack.popPose();
        bufferSource.endBatch(RenderTypes.lines());
    }
}