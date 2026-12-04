package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.entity.BambooHorseEntity;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BambooHorseRenderer extends AbstractHorseRenderer<BambooHorseEntity, HorseModel<BambooHorseEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FutureGadgets.MOD_ID, "textures/entity/bamboo_horse.png");

    public BambooHorseRenderer(EntityRendererProvider.Context context) {
        super(context, new HorseModel<>(context.bakeLayer(ModelLayers.HORSE)), 1.0F);
        this.shadowRadius = 0.8F;
    }

    @Override
    public ResourceLocation getTextureLocation(BambooHorseEntity entity) {
        return TEXTURE;
    }
}
