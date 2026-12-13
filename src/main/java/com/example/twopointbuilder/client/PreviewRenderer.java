package com.example.twopointbuilder.client;

import com.example.twopointbuilder.build.BuildState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

public class PreviewRenderer {

    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        if (ClientBuildHandler.previewBlocks.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        boolean isErase = BuildState.mode.isErase();
        float r = isErase ? 1.0f : 0.0f;
        float g = isErase ? 0.0f : 1.0f;
        float b = isErase ? 0.0f : 1.0f;
        float alpha = 0.8f;

        Vec3 camPos = event.getLevelRenderState().cameraRenderState.pos;
        PoseStack poseStack = event.getPoseStack();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        event.getSubmitNodeCollector().submitCustomGeometry(
            poseStack,
            RenderTypes.lines(),
            (pose, buffer) -> {
                for (BlockPos pos : ClientBuildHandler.previewBlocks) {
                    AABB box = new AABB(pos).inflate(0.002);
                    renderLineBox(pose, buffer, box, r, g, b, alpha);
                }
            }
        );

        poseStack.popPose();
    }

    private static void renderLineBox(PoseStack.Pose pose, VertexConsumer consumer, AABB box, float r, float g, float b, float alpha) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        // Bottom face
        line(consumer, pose, minX, minY, minZ, maxX, minY, minZ, r, g, b, alpha);
        line(consumer, pose, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, alpha);
        line(consumer, pose, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, alpha);
        line(consumer, pose, minX, minY, maxZ, minX, minY, minZ, r, g, b, alpha);
        // Top face
        line(consumer, pose, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, alpha);
        line(consumer, pose, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, alpha);
        line(consumer, pose, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, alpha);
        line(consumer, pose, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, alpha);
        // Vertical edges
        line(consumer, pose, minX, minY, minZ, minX, maxY, minZ, r, g, b, alpha);
        line(consumer, pose, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, alpha);
        line(consumer, pose, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, alpha);
        line(consumer, pose, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, alpha);
    }

    private static void line(VertexConsumer consumer, PoseStack.Pose pose, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = dx / len;
        float ny = dy / len;
        float nz = dz / len;
        consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setNormal(pose, nx, ny, nz).setLineWidth(2.0f);
        consumer.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setNormal(pose, nx, ny, nz).setLineWidth(2.0f);
    }
}
