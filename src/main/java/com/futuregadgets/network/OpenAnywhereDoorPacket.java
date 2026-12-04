package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record OpenAnywhereDoorPacket(
        BlockPos doorPos,
        int energy,
        String partnerDimension,
        BlockPos partnerPos,
        boolean linked,
        List<String> dimensions
) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.doorPos);
        buf.writeVarInt(this.energy);
        buf.writeUtf(this.partnerDimension);
        buf.writeBlockPos(this.partnerPos);
        buf.writeBoolean(this.linked);
        buf.writeVarInt(this.dimensions.size());
        for (String dimension : this.dimensions) {
            buf.writeUtf(dimension);
        }
    }

    public static OpenAnywhereDoorPacket decode(FriendlyByteBuf buf) {
        BlockPos doorPos = buf.readBlockPos();
        int energy = buf.readVarInt();
        String partnerDimension = buf.readUtf();
        BlockPos partnerPos = buf.readBlockPos();
        boolean linked = buf.readBoolean();
        int size = buf.readVarInt();
        List<String> dimensions = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            dimensions.add(buf.readUtf());
        }
        return new OpenAnywhereDoorPacket(doorPos, energy, partnerDimension, partnerPos, linked, dimensions);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleOpenAnywhereDoor(this)));
        ctx.get().setPacketHandled(true);
    }
}
