package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.pocket.BarrierManager;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 壁垒球球壳渲染：开启壁垒球的玩家会被一层薄薄的、淡蓝半透明的球面笼罩。
 *
 * 视觉上是一层“薄膜”而不是玻璃球：
 * - 正对视线的部分近乎全透明，不遮挡玩家自己的视野；
 * - 掠射方向的边缘微微发亮（Fresnel 边缘光），勾勒出球壳轮廓；
 * - 整体透明度随时间缓慢起伏，像能量场一样呼吸；
 * - 开启/关闭时球壳淡入淡出，而不是瞬间出现消失。
 *
 * 球壳画在 AFTER_TRANSLUCENT_BLOCKS 阶段：地形与实体已经画完，深度测试保证
 * 球壳被方块正确遮挡；不写入深度，叠加效果与玻璃一致。球心取玩家脚底上方
 * CENTER_Y_OFFSET 处，半径与服务端 BarrierManager.RADIUS 一致，让视觉球壳
 * 与排斥力场重合。
 */
@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BarrierRenderHandler {
    /**
     * 半径与球心直接引用服务端的判定球常量（BarrierManager.RADIUS / CENTER_Y_OFFSET），
     * 排斥、伤害拦截、渲染三者共用，保证视觉壳与实际防护范围逐格重合。
     */
    private static final double RADIUS = BarrierManager.RADIUS;
    private static final double CENTER_Y_OFFSET = BarrierManager.CENTER_Y_OFFSET;
    /** 球面细分：纬度带数与经度分段数，越大壳越圆润。 */
    private static final int LAT_BANDS = 14;
    private static final int LON_BANDS = 24;

    // 淡蓝配色。正面透明度很低（薄），边缘通过 Fresnel 提亮。
    private static final float RED = 0.35F;
    private static final float GREEN = 0.66F;
    private static final float BLUE = 1.00F;
    private static final float BASE_ALPHA = 0.14F;
    private static final float EDGE_ALPHA = 0.34F;
    /** 边缘发亮时颜色向白色偏移的比例。 */
    private static final float EDGE_WHITEN = 0.35F;
    /** 呼吸幅度与速度。 */
    private static final float BREATH_AMPLITUDE = 0.10F;
    private static final float BREATH_SPEED = 0.045F;
    /** 每渲染帧的淡入淡出步长，60 FPS 下约 0.3 秒完成过渡。 */
    private static final float FADE_STEP = 0.055F;

    /** 每个玩家球壳当前的显隐进度（0~1），开关时做平滑过渡。 */
    private static final Map<UUID, Float> SHELL_PROGRESS = new HashMap<>();

    private BarrierRenderHandler() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) {
            return;
        }

        List<? extends Player> players = level.players();
        pruneStaleStates(players);

        boolean drew = false;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer buffer = null;
        for (Player player : players) {
            float progress = updateProgress(player);
            if (progress <= 0.0F) {
                continue;
            }
            if (buffer == null) {
                buffer = buffers.getBuffer(ShellRenderType.BARRIER_SHELL);
            }
            renderShell(event, player, progress, buffer);
            drew = true;
        }
        if (drew) {
            buffers.endBatch(ShellRenderType.BARRIER_SHELL);
        }
    }

    /**
     * 掉线、走出视距或换维度的玩家不会再出现在 level.players() 里。
     * 他们的球壳进度就地清掉，避免残留的半透明残影；壁垒状态也一并撤销，
     * 玩家再次进入视野时服务端会通过 StartTrackingPlayer 重新同步。
     */
    private static void pruneStaleStates(List<? extends Player> players) {
        SHELL_PROGRESS.keySet().removeIf(uuid -> !isVisible(players, uuid));
        Set<UUID> activeIds = BarrierClientState.copyActiveIds();
        for (UUID uuid : activeIds) {
            if (!isVisible(players, uuid)) {
                BarrierClientState.setActive(uuid, false);
            }
        }
    }

    private static boolean isVisible(List<? extends Player> players, UUID uuid) {
        for (Player player : players) {
            if (player.getUUID().equals(uuid)) {
                return true;
            }
        }
        return false;
    }

    private static float updateProgress(Player player) {
        UUID uuid = player.getUUID();
        boolean active = BarrierClientState.isActive(uuid);
        float current = SHELL_PROGRESS.getOrDefault(uuid, 0.0F);
        float next = active
                ? Math.min(1.0F, current + FADE_STEP)
                : Math.max(0.0F, current - FADE_STEP);
        if (next <= 0.0F) {
            SHELL_PROGRESS.remove(uuid);
        } else {
            SHELL_PROGRESS.put(uuid, next);
        }
        return next;
    }

    private static void renderShell(RenderLevelStageEvent event, Player player,
                                    float progress, VertexConsumer buffer) {
        float partialTick = event.getPartialTick();
        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();

        // 插值后的球心位置，保证球壳平滑跟随移动中的玩家。
        double centerX = Mth.lerp(partialTick, player.xOld, player.getX());
        double centerY = Mth.lerp(partialTick, player.yOld, player.getY()) + CENTER_Y_OFFSET;
        double centerZ = Mth.lerp(partialTick, player.zOld, player.getZ());

        // 呼吸：整体透明度随时间缓慢起伏。
        float breath = 1.0F - BREATH_AMPLITUDE
                + BREATH_AMPLITUDE * Mth.sin((player.tickCount + partialTick) * BREATH_SPEED);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(centerX - camPos.x, centerY - camPos.y, centerZ - camPos.z);
        Matrix4f matrix = poseStack.last().pose();

        // 球心相对相机的偏移：顶点加上它就得到“顶点 - 相机”方向，用于 Fresnel。
        double offX = centerX - camPos.x;
        double offY = centerY - camPos.y;
        double offZ = centerZ - camPos.z;

        for (int i = 0; i < LAT_BANDS; i++) {
            double phi1 = Math.PI * i / LAT_BANDS;
            double phi2 = Math.PI * (i + 1) / LAT_BANDS;
            for (int j = 0; j < LON_BANDS; j++) {
                double theta1 = Math.PI * 2.0D * j / LON_BANDS;
                double theta2 = Math.PI * 2.0D * (j + 1) / LON_BANDS;
                emitQuad(buffer, matrix, offX, offY, offZ, breath, progress,
                        phi1, theta1, phi1, theta2,
                        phi2, theta2, phi2, theta1);
            }
        }

        poseStack.popPose();
    }

    /**
     * 画一个球面网格四边形。四个顶点由 (phi, theta) 给出，法线即顶点相对球心的
     * 单位方向。每顶点独立计算 Fresnel 边缘光：视线与法线夹角越接近 90°（掠射），
     * 顶点越亮越实，于是球壳正面像一层薄膜，轮廓边缘泛起淡蓝光。
     */
    private static void emitQuad(VertexConsumer buffer, Matrix4f matrix,
                                 double offX, double offY, double offZ,
                                 float breath, float progress,
                                 double p1, double t1,
                                 double p2, double t2,
                                 double p3, double t3,
                                 double p4, double t4) {
        emitVertex(buffer, matrix, offX, offY, offZ, breath, progress, p1, t1);
        emitVertex(buffer, matrix, offX, offY, offZ, breath, progress, p2, t2);
        emitVertex(buffer, matrix, offX, offY, offZ, breath, progress, p3, t3);
        emitVertex(buffer, matrix, offX, offY, offZ, breath, progress, p4, t4);
    }

    private static void emitVertex(VertexConsumer buffer, Matrix4f matrix,
                                   double offX, double offY, double offZ,
                                   float breath, float progress,
                                   double phi, double theta) {
        // 单位球法线（球心坐标系）。
        double nx = Math.sin(phi) * Math.cos(theta);
        double ny = Math.cos(phi);
        double nz = Math.sin(phi) * Math.sin(theta);
        double vx = nx * RADIUS;
        double vy = ny * RADIUS;
        double vz = nz * RADIUS;

        // 顶点相对相机的方向，相机在球内（第一人称）或球外（第三人称/旁观）都成立。
        double dx = vx + offX;
        double dy = vy + offY;
        double dz = vz + offZ;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4D) {
            len = 1.0E-4D;
        }
        dx /= len;
        dy /= len;
        dz /= len;

        // Fresnel：掠射（|n·view| 趋近 0）时发亮。
        float facing = (float) Math.abs(nx * dx + ny * dy + nz * dz);
        float rim = 1.0F - facing;
        rim *= rim;

        float alpha = (BASE_ALPHA + EDGE_ALPHA * rim) * breath * progress;
        float r = RED + (1.0F - RED) * rim * EDGE_WHITEN;
        float g = GREEN + (1.0F - GREEN) * rim * EDGE_WHITEN;
        float b = BLUE + (1.0F - BLUE) * rim * EDGE_WHITEN;

        buffer.vertex(matrix, (float) vx, (float) vy, (float) vz)
                .color(r, g, b, alpha)
                .endVertex();
    }

    /**
     * 壁垒球壳专用的 RenderType：
     * - POSITION_COLOR + position_color 着色器：不需要纹理与光照，顶点色直接上屏；
     * - TRANSLUCENT_TRANSPARENCY：常规半透明混合；
     * - NO_CULL：双面渲染，第一人称相机在球内时也能看到笼罩自己的内壳；
     * - LEQUAL 深度测试但不写深度：被地形正确遮挡，又不影响后续粒子、云、雨雪。
     */
    private static final class ShellRenderType extends RenderStateShard {
        private static final RenderType BARRIER_SHELL = RenderType.create(
                "futuregadgets_barrier_shell",
                DefaultVertexFormat.POSITION_COLOR,
                VertexFormat.Mode.QUADS,
                1 << 16,
                false,
                false,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setCullState(NO_CULL)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));

        private ShellRenderType() {
            super("futuregadgets_barrier_shell", () -> {
            }, () -> {
            });
        }
    }
}
