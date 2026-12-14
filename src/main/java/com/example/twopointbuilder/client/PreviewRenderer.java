package com.example.twopointbuilder.client;

import com.example.twopointbuilder.build.BuildState;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

public class PreviewRenderer {

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        if (ClientBuildHandler.previewBlocks.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        boolean isErase = BuildState.mode.isErase();
        float r = isErase ? 1.0f : 0.0f;
        float g = isErase ? 0.0f : 1.0f;
        float b = isErase ? 0.0f : 1.0f;
        float alpha = 0.8f;

        Vec3 camPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        Matrix4f matrix = poseStack.last().pose();

        for (BlockPos pos : ClientBuildHandler.previewBlocks) {
            AABB box = new AABB(pos).inflate(0.002);
            renderLineBox(matrix, buffer, box, r, g, b, alpha);
        }

        tesselator.end();

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    private static void renderLineBox(Matrix4f matrix, BufferBuilder buffer, AABB box, float r, float g, float b, float a) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        // Bottom face
        line(matrix, buffer, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(matrix, buffer, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(matrix, buffer, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(matrix, buffer, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
        // Top face
        line(matrix, buffer, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(matrix, buffer, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(matrix, buffer, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(matrix, buffer, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
        // Vertical edges
        line(matrix, buffer, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(matrix, buffer, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(matrix, buffer, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        line(matrix, buffer, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
    }

    private static void line(Matrix4f matrix, BufferBuilder buffer, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a).endVertex();
    }
}
