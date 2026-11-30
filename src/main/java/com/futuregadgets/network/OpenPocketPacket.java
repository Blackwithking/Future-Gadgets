package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OpenPocketPacket(boolean radial) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.radial);
    }

    public static OpenPocketPacket decode(FriendlyByteBuf buf) {
        return new OpenPocketPacket(buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleOpen(this.radial)));
        ctx.get().setPacketHandled(true);
    }
}
