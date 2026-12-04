package com.futuregadgets.network;

import com.futuregadgets.block.entity.AnywhereDoorBlockEntity;
import com.futuregadgets.pocket.AnywhereDoorManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record DoorTeleportToPacket(BlockPos doorPos, String dimension, int x, int y, int z) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.doorPos);
        buf.writeUtf(this.dimension);
        buf.writeVarInt(this.x);
        buf.writeVarInt(this.y);
        buf.writeVarInt(this.z);
    }

    public static DoorTeleportToPacket decode(FriendlyByteBuf buf) {
        return new DoorTeleportToPacket(
                buf.readBlockPos(),
                buf.readUtf(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt()
        );
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            if (player.distanceToSqr(this.doorPos.getX() + 0.5D, this.doorPos.getY() + 0.5D,
                    this.doorPos.getZ() + 0.5D) > 100.0D) {
                return;
            }
            BlockEntity blockEntity = player.serverLevel().getBlockEntity(this.doorPos);
            if (blockEntity instanceof AnywhereDoorBlockEntity door) {
                AnywhereDoorManager.teleportTo(player, door, this.dimension, this.x, this.y, this.z);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
