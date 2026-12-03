package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 告知客户端：你的适应灯现在是开启还是结束。
 *
 * 泡岩浆时客户端的 baseTick 会本地执行 igniteForSeconds(15)——服务端清火
 * 拦不住客户端自己点燃的火焰 overlay。客户端拿到激活状态后，每 tick 抹掉
 * 本地着火计时，玩家在岩浆里既不会受伤，屏幕上也不会烧起来。
 */
public record AdaptationStatePacket(boolean active) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.active);
    }

    public static AdaptationStatePacket decode(FriendlyByteBuf buf) {
        return new AdaptationStatePacket(buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleAdaptationState(this.active)));
        ctx.get().setPacketHandled(true);
    }
}
