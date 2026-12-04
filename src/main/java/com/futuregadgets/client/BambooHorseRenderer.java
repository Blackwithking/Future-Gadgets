package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.entity.BambooHorseEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BambooHorseRenderer extends MobRenderer<BambooHorseEntity, BambooHorseModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FutureGadgets.MOD_ID, "textures/entity/bamboo_horse.png");

    public BambooHorseRenderer(EntityRendererProvider.Context context) {
        super(context, new BambooHorseModel(context.bakeLayer(BambooHorseModel.LAYER)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(BambooHorseEntity entity) {
        return TEXTURE;
    }
}
