package com.futuregadgets.block.entity;

import com.futuregadgets.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;

import org.jetbrains.annotations.Nullable;

/** 万能水龙头方块实体：只保存当前选择的流体 id，默认水。 */
public final class FaucetBlockEntity extends BlockEntity {
    @Nullable
    private ResourceLocation fluidId;

    public FaucetBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FAUCET.get(), pos, state);
    }

    public Fluid getFluid() {
        if (this.fluidId == null) {
            return Fluids.WATER;
        }
        Fluid fluid = ForgeRegistries.FLUIDS.getValue(this.fluidId);
        return fluid == null ? Fluids.WATER : fluid;
    }

    public void setFluid(Fluid fluid) {
        this.fluidId = ForgeRegistries.FLUIDS.getKey(fluid);
        this.setChanged();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Fluid")) {
            this.fluidId = ResourceLocation.tryParse(tag.getString("Fluid"));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (this.fluidId != null) {
            tag.putString("Fluid", this.fluidId.toString());
        }
    }
}
