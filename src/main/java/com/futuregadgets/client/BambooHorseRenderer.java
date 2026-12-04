package com.futuregadgets.client;

import com.futuregadgets.entity.BambooHorseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;

/**
 * 竹马外观（与 BambooHorseEntity 的骑乘布局对应）：
 * - 立竹在正面（本地 -Z 方向 0.5 格，即玩家面向的前方），共 3 格 + 半格竹叶，总高 3.5；
 * - 横向短竹竿踏板在玩家脚下（顶面高 0.5），玩家正好踩在这根竹竿上；
 * - 跳跃时按竖直速度轻微前后摇曳，落地回正，动画更自然。
 */
@OnlyIn(Dist.CLIENT)
public class BambooHorseRenderer extends EntityRenderer<BambooHorseEntity> {
    private static final BlockState STALK = Blocks.BAMBOO.defaultBlockState()
            .setValue(BambooStalkBlock.AGE, 1)
            .setValue(BambooStalkBlock.STAGE, 0)
            .setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE);
    private static final BlockState TOP = STALK.setValue(BambooStalkBlock.LEAVES, BambooLeaves.LARGE);

    public BambooHorseRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(BambooHorseEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        // 与原版 LivingEntityRenderer 相同的旋转惯例：模型本地 -Z 是正面。
        // 实体 yaw=0 朝南，模型默认面朝北，因此需要 180° - yaw，
        // 这样立竹（本地 -Z 一侧）才会转到玩家面向的前方。
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));

        // 空中按竖直速度轻微前倾/后仰，起跳前倾、下落后仰，落地回正。
        Vec3 motion = entity.getDeltaMovement();
        float lean = (float) -Mth.clamp(motion.y * 20.0D, -8.0D, 8.0D);
        if (lean != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(lean));
        }

        // 立竹：正面（本地 -Z）一根 3 格高的竹子（方块模型 [0,1]，平移到 x 居中、z 覆盖 [-1,0]）。
        for (int i = 0; i < 3; i++) {
            poseStack.pushPose();
            poseStack.translate(-0.5D, i, -1.0D);
            dispatcher.renderSingleBlock(STALK, poseStack, buffer, packedLight,
                    OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
            poseStack.popPose();
        }

        // 竹顶：半格高的竹叶封顶，总高 3.5，与碰撞箱一致。
        poseStack.pushPose();
        poseStack.translate(-0.5D, 3.0D, -1.0D);
        poseStack.scale(1.0F, 0.5F, 1.0F);
        dispatcher.renderSingleBlock(TOP, poseStack, buffer, packedLight,
                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
        poseStack.popPose();

        // 横向短竹竿踏板：竹子柱状模型绕 Z 轴横放（轴向从 Y 变成 X，即左右方向）。
        // 竹子模型的实际竹竿只占 16px 中的中间 3px（直径 3/16），
        // 因此横纵缩放 1.6 才能得到 0.3 直径的竹竿；轴向缩放 0.9 得到 0.9 的长度。
        // 中心 (0, 0.35, -0.2)：顶面高 0.5 与玩家脚底平齐，一端嵌进立竹，玩家正好踩在竹竿上。
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.35D, -0.2D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        poseStack.scale(1.6F, 0.9F, 1.6F);
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        dispatcher.renderSingleBlock(STALK, poseStack, buffer, packedLight,
                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
        poseStack.popPose();

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BambooHorseEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
