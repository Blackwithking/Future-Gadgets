package com.futuregadgets.network;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.BarrierManager;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UseGadgetPacket(String gadgetId) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(this.gadgetId);
    }

    public static UseGadgetPacket decode(FriendlyByteBuf buf) {
        return new UseGadgetPacket(buf.readUtf());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            GadgetType type = GadgetType.byId(this.gadgetId);
            if (player != null && type != null) {
                if (type == GadgetType.BARRIER_BALL && player.isShiftKeyDown()) {
                    PocketHelper.selectGadget(player, type);
                    ModNetwork.sendToPlayer(player, new OpenBarrierFilterPacket(BarrierManager.getFilter(player)));
                    return;
                }
                PocketHelper.useGadget(player, type);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
