package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BarrierRenderHandler {
    private static final double RADIUS = 2.5D;
    private static final int LATITUDE_RINGS = 9;
    private static final int LONGITUDE_RINGS = 18;
    private static final int SEGMENTS = 48;
    private static final float RED = 0.20F;
    private static final float GREEN = 0.62F;
    private static final float BLUE = 1.00F;
    private static final float ALPHA = 0.28F;

    private BarrierRenderHandler() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        /*
         * 0.2.3: temporarily disabled. The custom sphere shell did not match the
         * requested visual style; keep the class for a future renderer.
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS
                || !BarrierClientState.active()) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return;
        }

        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(
                player.getX() - cam.x,
                player.getY() + 1.0D - cam.y,
                player.getZ() - cam.z);

        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.lines());

        for (int lat = 1; lat < LATITUDE_RINGS; lat++) {
            double phi = -Math.PI / 2.0D + Math.PI * lat / LATITUDE_RINGS;
            double y = Math.sin(phi) * RADIUS;
            double ringRadius = Math.cos(phi) * RADIUS;
            for (int i = 0; i < SEGMENTS; i++) {
                double a1 = Math.PI * 2.0D * i / SEGMENTS;
                double a2 = Math.PI * 2.0D * (i + 1) / SEGMENTS;
                addLine(consumer, matrix, normal,
                        Math.cos(a1) * ringRadius, y, Math.sin(a1) * ringRadius,
                        Math.cos(a2) * ringRadius, y, Math.sin(a2) * ringRadius);
            }
        }

        for (int lon = 0; lon < LONGITUDE_RINGS; lon++) {
            double theta = Math.PI * lon / LONGITUDE_RINGS;
            for (int i = 0; i < SEGMENTS; i++) {
                double p1 = -Math.PI / 2.0D + Math.PI * i / SEGMENTS;
                double p2 = -Math.PI / 2.0D + Math.PI * (i + 1) / SEGMENTS;
                double x1 = Math.cos(p1) * Math.cos(theta) * RADIUS;
                double z1 = Math.cos(p1) * Math.sin(theta) * RADIUS;
                double y1 = Math.sin(p1) * RADIUS;
                double x2 = Math.cos(p2) * Math.cos(theta) * RADIUS;
                double z2 = Math.cos(p2) * Math.sin(theta) * RADIUS;
                double y2 = Math.sin(p2) * RADIUS;
                addLine(consumer, matrix, normal, x1, y1, z1, x2, y2, z2);
            }
        }

        poseStack.popPose();
        buffers.endBatch(RenderType.lines());
        */
    }

    private static void addLine(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal,
                                double x1, double y1, double z1,
                                double x2, double y2, double z2) {
        consumer.vertex(matrix, (float) x1, (float) y1, (float) z1)
                .color(RED, GREEN, BLUE, ALPHA)
                .normal(normal, (float) (x1 / RADIUS), (float) (y1 / RADIUS), (float) (z1 / RADIUS))
                .endVertex();
        consumer.vertex(matrix, (float) x2, (float) y2, (float) z2)
                .color(RED, GREEN, BLUE, ALPHA)
                .normal(normal, (float) (x2 / RADIUS), (float) (y2 / RADIUS), (float) (z2 / RADIUS))
                .endVertex();
    }
}
