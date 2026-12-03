package com.futuregadgets.network;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import com.futuregadgets.pocket.UtilityStates;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UseSelectedGadgetPacket() {
    public void encode(FriendlyByteBuf buf) {
    }

    public static UseSelectedGadgetPacket decode(FriendlyByteBuf buf) {
        return new UseSelectedGadgetPacket();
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
            GadgetType type = GadgetType.byId(data.getSelectedId());
            if (type == null) {
                PocketHelper.feedback(player, "message.futuregadgets.no_selected", false);
                return;
            }
            if (type == GadgetType.FLOATING_PILL && player.isShiftKeyDown()) {
                UtilityStates.removeFloatLayer(player);
                return;
            }
            PocketHelper.useGadget(player, type);
        });
        ctx.get().setPacketHandled(true);
    }
}
