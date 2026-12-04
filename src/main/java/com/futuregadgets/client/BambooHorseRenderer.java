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
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;

@OnlyIn(Dist.CLIENT)
public class BambooHorseRenderer extends EntityRenderer<BambooHorseEntity> {
    private static final BlockState STALK = Blocks.BAMBOO.defaultBlockState()
            .setValue(BambooStalkBlock.AGE, 1)
            .setValue(BambooStalkBlock.STAGE, 0)
            .setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE);
    private static final BlockState TOP = STALK.setValue(BambooStalkBlock.LEAVES, BambooLeaves.LARGE);
    private static final BlockState FOOTREST = Blocks.BAMBOO_BLOCK.defaultBlockState();

    public BambooHorseRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(BambooHorseEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
        poseStack.translate(-0.5D, 0.0D, -0.5D);

        for (int i = 0; i < 3; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0D, i, 0.0D);
            dispatcher.renderSingleBlock(STALK, poseStack, buffer, packedLight,
                    OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
            poseStack.popPose();
        }

        poseStack.pushPose();
        poseStack.translate(0.0D, 3.0D, 0.0D);
        poseStack.scale(1.0F, 0.5F, 1.0F);
        dispatcher.renderSingleBlock(TOP, poseStack, buffer, packedLight,
                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(-0.4D, 0.35D, 0.0D);
        poseStack.scale(0.8F, 0.15F, 1.0F);
        dispatcher.renderSingleBlock(FOOTREST, poseStack, buffer, packedLight,
                OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.solid());
        poseStack.popPose();

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BambooHorseEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
