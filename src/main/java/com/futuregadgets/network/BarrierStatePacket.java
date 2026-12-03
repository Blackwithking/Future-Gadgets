package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 告知客户端：playerId 对应玩家的壁垒球现在是开启（active）还是关闭。
 * 服务端按 TRACKING_ENTITY_AND_SELF 广播，所有能看到该玩家的客户端都会收到，
 * 这样远程玩家被排斥力场弹开时也能看到球壳，而不是撞上一堵看不见的墙。
 */
public record BarrierStatePacket(UUID playerId, boolean active) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(this.playerId);
        buf.writeBoolean(this.active);
    }

    public static BarrierStatePacket decode(FriendlyByteBuf buf) {
        return new BarrierStatePacket(buf.readUUID(), buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleBarrierState(this.playerId, this.active)));
        ctx.get().setPacketHandled(true);
    }
}
