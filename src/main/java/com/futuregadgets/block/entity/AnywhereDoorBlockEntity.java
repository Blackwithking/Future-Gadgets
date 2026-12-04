package com.futuregadgets.block.entity;

import com.futuregadgets.pocket.PortalRef;
import com.futuregadgets.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public class AnywhereDoorBlockEntity extends BlockEntity {
    public static final int CAPACITY = 4000;
    public static final int TELEPORT_COST = 500;

    private int energy = CAPACITY;
    @Nullable
    private UUID owner;
    @Nullable
    private PortalRef partner;

    public AnywhereDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANYWHERE_DOOR.get(), pos, state);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.energy = tag.contains("Energy") ? tag.getInt("Energy") : CAPACITY;
        this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        this.partner = tag.contains("Partner") ? PortalRef.load(tag.getCompound("Partner")) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Energy", this.energy);
        if (this.owner != null) {
            tag.putUUID("Owner", this.owner);
        }
        if (this.partner != null) {
            tag.put("Partner", this.partner.save());
        }
    }

    public int getEnergy() {
        return this.energy;
    }

    public void setEnergy(int energy) {
        this.energy = Math.max(0, Math.min(CAPACITY, energy));
        this.setChanged();
    }

    public void addEnergy(int amount) {
        this.setEnergy(this.energy + amount);
    }

    public boolean spendEnergy(int amount) {
        if (this.energy < amount) {
            return false;
        }
        this.setEnergy(this.energy - amount);
        return true;
    }

    @Nullable
    public UUID getOwner() {
        return this.owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        this.setChanged();
    }

    public boolean isOwner(Player player) {
        return this.owner == null || this.owner.equals(player.getUUID());
    }

    @Nullable
    public PortalRef getPartner() {
        return this.partner;
    }

    public boolean hasPartner() {
        return this.partner != null;
    }

    public void setPartner(@Nullable PortalRef partner) {
        this.partner = partner;
        this.setChanged();
    }

    /**
     * 先清掉对方的 partner 再移除对方方块，避免 onRemove 递归地互相删除。
     */
    public void removePartnerAndSelfLink() {
        PortalRef link = this.partner;
        this.partner = null;
        this.setChanged();

        if (link == null || !(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        ServerLevel partnerLevel = serverLevel.getServer().getLevel(link.dimensionKey());
        if (partnerLevel == null) {
            return;
        }
        BlockEntity blockEntity = partnerLevel.getBlockEntity(link.pos());
        if (blockEntity instanceof AnywhereDoorBlockEntity partnerDoor) {
            partnerDoor.partner = null;
            partnerDoor.setChanged();
            BlockState partnerState = partnerLevel.getBlockState(link.pos());
            if (partnerState.getBlock() instanceof com.futuregadgets.block.AnywhereDoorBlock) {
                partnerLevel.removeBlock(link.pos(), false);
                partnerLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                        link.pos().getX() + 0.5D, link.pos().getY() + 1.0D, link.pos().getZ() + 0.5D,
                        24, 0.35D, 0.8D, 0.35D, 0.08D);
            }
        }
    }
}
