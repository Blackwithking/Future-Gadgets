package com.futuregadgets.network;

import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RequestPocketPacket(boolean radial) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.radial);
    }

    public static RequestPocketPacket decode(FriendlyByteBuf buf) {
        return new RequestPocketPacket(buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) {
                return;
            }

            PocketData data = PocketHelper.getData(player);
            if (data == null) {
                PocketHelper.feedback(player, "message.futuregadgets.no_pocket", false);
                return;
            }
            if (!PocketHelper.isBoundTo(player, data)) {
                PocketHelper.feedback(player, "message.futuregadgets.not_owner", false);
                return;
            }

            PocketHelper.save(player, data);
            PocketHelper.sync(player);
            ModNetwork.sendToPlayer(player, new OpenPocketPacket(this.radial));
        });
        ctx.get().setPacketHandled(true);
    }
}
