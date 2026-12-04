package com.futuregadgets.pocket;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public record PortalRef(ResourceLocation dimension, BlockPos pos) {
    public ResourceKey<Level> dimensionKey() {
        return ResourceKey.create(Registries.DIMENSION, this.dimension);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Dimension", this.dimension.toString());
        tag.putInt("X", this.pos.getX());
        tag.putInt("Y", this.pos.getY());
        tag.putInt("Z", this.pos.getZ());
        return tag;
    }

    public static PortalRef load(CompoundTag tag) {
        ResourceLocation dimension = ResourceLocation.tryParse(tag.getString("Dimension"));
        if (dimension == null) {
            return null;
        }
        return new PortalRef(dimension, new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z")));
    }

    public boolean isSameBlock(PortalRef other) {
        return other != null && this.dimension.equals(other.dimension) && this.pos.equals(other.pos);
    }
}
