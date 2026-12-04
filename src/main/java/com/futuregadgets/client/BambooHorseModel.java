package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.entity.BambooHorseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BambooHorseModel extends EntityModel<BambooHorseEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation(FutureGadgets.MOD_ID, "bamboo_horse"), "main");

    private final ModelPart root;
    private final ModelPart stalk;

    public BambooHorseModel(ModelPart root) {
        this.root = root;
        this.stalk = root.getChild("stalk");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition stalk = root.addOrReplaceChild("stalk",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 32.0F, 4.0F),
                PartPose.ZERO);
        stalk.addOrReplaceChild("seat",
                CubeListBuilder.create()
                        .texOffs(24, 24).addBox(-3.0F, 30.0F, -3.0F, 6.0F, 1.0F, 6.0F),
                PartPose.ZERO);
        stalk.addOrReplaceChild("leaf1",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-8.0F, 30.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.ZERO);
        stalk.addOrReplaceChild("leaf2",
                CubeListBuilder.create()
                        .texOffs(24, 7).addBox(0.0F, 27.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.ZERO);
        stalk.addOrReplaceChild("leaf3",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-1.0F, 31.0F, -8.0F, 2.0F, 2.0F, 8.0F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BambooHorseEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.stalk.xRot = Mth.sin(ageInTicks * 0.2F) * 0.035F;
        this.stalk.zRot = Mth.cos(ageInTicks * 0.17F) * 0.035F;
        float speed = (float) entity.getDeltaMovement().horizontalDistance();
        this.stalk.xRot += Math.min(0.18F, speed * 0.4F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
