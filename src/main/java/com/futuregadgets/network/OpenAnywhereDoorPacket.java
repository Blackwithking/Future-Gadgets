package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OpenAnywhereDoorPacket(
        BlockPos doorPos,
        int energy,
        String partnerDimension,
        BlockPos partnerPos,
        boolean linked
) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.doorPos);
        buf.writeVarInt(this.energy);
        buf.writeUtf(this.partnerDimension);
        buf.writeBlockPos(this.partnerPos);
        buf.writeBoolean(this.linked);
    }

    public static OpenAnywhereDoorPacket decode(FriendlyByteBuf buf) {
        return new OpenAnywhereDoorPacket(
                buf.readBlockPos(),
                buf.readVarInt(),
                buf.readUtf(),
                buf.readBlockPos(),
                buf.readBoolean()
        );
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleOpenAnywhereDoor(this)));
        ctx.get().setPacketHandled(true);
    }
}
