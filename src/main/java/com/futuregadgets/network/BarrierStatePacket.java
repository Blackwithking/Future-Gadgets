package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record BarrierStatePacket(boolean active) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.active);
    }

    public static BarrierStatePacket decode(FriendlyByteBuf buf) {
        return new BarrierStatePacket(buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleBarrierState(this.active)));
        ctx.get().setPacketHandled(true);
    }
}
