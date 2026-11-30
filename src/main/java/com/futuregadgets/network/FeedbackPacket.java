package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record FeedbackPacket(String messageKey, boolean success) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(this.messageKey);
        buf.writeBoolean(this.success);
    }

    public static FeedbackPacket decode(FriendlyByteBuf buf) {
        return new FeedbackPacket(buf.readUtf(), buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleFeedback(this)));
        ctx.get().setPacketHandled(true);
    }
}
