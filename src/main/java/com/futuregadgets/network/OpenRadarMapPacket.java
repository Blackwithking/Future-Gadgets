package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OpenRadarMapPacket() {
    public void encode(FriendlyByteBuf buf) {
    }

    public static OpenRadarMapPacket decode(FriendlyByteBuf buf) {
        return new OpenRadarMapPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleOpenRadarMap()));
        ctx.get().setPacketHandled(true);
    }
}
