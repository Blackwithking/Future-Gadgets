package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 玩家道具状态泛化包,按 gadgetId 分发到对应客户端状态。
 *
 * <p>本包只负责携带 {@code (playerId, gadgetId, active)} 三元组,
 * 不包含任何分发范围逻辑。发给谁由调用点决定:壁垒球、隐身斗篷使用
 * {@code sendToTrackingAndSelf} 广播给所有能看到该玩家的客户端;
 * 适应灯使用 {@code sendToPlayer} 只发给本人。
 */
public record PlayerGadgetStatePacket(UUID playerId, String gadgetId, boolean active) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(this.playerId);
        buf.writeUtf(this.gadgetId);
        buf.writeBoolean(this.active);
    }

    public static PlayerGadgetStatePacket decode(FriendlyByteBuf buf) {
        return new PlayerGadgetStatePacket(buf.readUUID(), buf.readUtf(), buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handlePlayerGadgetState(
                        this.playerId, this.gadgetId, this.active)));
        ctx.get().setPacketHandled(true);
    }
}
