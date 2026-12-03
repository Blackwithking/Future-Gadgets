package com.futuregadgets.network;

import com.futuregadgets.pocket.BarrierFilter;
import com.futuregadgets.pocket.BarrierManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UpdateBarrierFilterPacket(BarrierFilter filter) {
    public void encode(FriendlyByteBuf buf) {
        this.filter.encode(buf);
    }

    public static UpdateBarrierFilterPacket decode(FriendlyByteBuf buf) {
        return new UpdateBarrierFilterPacket(BarrierFilter.decode(buf));
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                BarrierManager.setFilter(player, this.filter);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
