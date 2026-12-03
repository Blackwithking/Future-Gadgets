package com.futuregadgets.network;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.BarrierManager;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RequestBarrierFilterPacket() {
    public void encode(FriendlyByteBuf buf) {
    }

    public static RequestBarrierFilterPacket decode(FriendlyByteBuf buf) {
        return new RequestBarrierFilterPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            ItemStack pocket = PocketHelper.findPocket(player);
            if (pocket.isEmpty()) {
                PocketHelper.feedback(player, "message.futuregadgets.no_pocket", false);
                return;
            }
            PocketData data = PocketData.get(pocket);
            if (!PocketHelper.isBoundTo(player, data)) {
                PocketHelper.feedback(player, "message.futuregadgets.not_owner", false);
                return;
            }
            if (!player.isCreative() && !player.isSpectator()
                    && !data.isUnlocked(GadgetType.BARRIER_BALL)) {
                PocketHelper.feedback(player, "message.futuregadgets.locked", false);
                return;
            }
            PocketHelper.selectGadget(player, GadgetType.BARRIER_BALL);
            ModNetwork.sendToPlayer(player,
                    new OpenBarrierFilterPacket(BarrierManager.getFilter(player)));
        });
        ctx.get().setPacketHandled(true);
    }
}
