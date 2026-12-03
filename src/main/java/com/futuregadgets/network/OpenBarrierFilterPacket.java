package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import com.futuregadgets.pocket.BarrierFilter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OpenBarrierFilterPacket(BarrierFilter filter) {
    public void encode(FriendlyByteBuf buf) {
        this.filter.encode(buf);
    }

    public static OpenBarrierFilterPacket decode(FriendlyByteBuf buf) {
        return new OpenBarrierFilterPacket(BarrierFilter.decode(buf));
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleOpenBarrierFilter(this.filter)));
        ctx.get().setPacketHandled(true);
    }
}
