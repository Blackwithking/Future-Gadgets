package com.futuregadgets.network;

import com.futuregadgets.block.entity.AnywhereDoorBlockEntity;
import com.futuregadgets.pocket.AnywhereDoorManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record DoorTeleportPacket(BlockPos doorPos) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.doorPos);
    }

    public static DoorTeleportPacket decode(FriendlyByteBuf buf) {
        return new DoorTeleportPacket(buf.readBlockPos());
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
                AnywhereDoorManager.teleport(player, door);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
