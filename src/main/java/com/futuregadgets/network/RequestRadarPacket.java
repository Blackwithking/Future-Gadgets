package com.futuregadgets.network;

import com.futuregadgets.pocket.TrackingManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RequestRadarPacket() {
    public void encode(FriendlyByteBuf buf) {
    }

    public static RequestRadarPacket decode(FriendlyByteBuf buf) {
        return new RequestRadarPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                TrackingManager.sendRadarData(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
