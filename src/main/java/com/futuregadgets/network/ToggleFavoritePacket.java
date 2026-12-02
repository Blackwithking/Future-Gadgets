package com.futuregadgets.network;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ToggleFavoritePacket(String gadgetId) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(this.gadgetId);
    }

    public static ToggleFavoritePacket decode(FriendlyByteBuf buf) {
        return new ToggleFavoritePacket(buf.readUtf());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            GadgetType type = GadgetType.byId(this.gadgetId);
            if (player == null || type == null) {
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
            boolean creative = player.isCreative() || player.isSpectator();
            if (!creative && !data.isUnlocked(type)) {
                PocketHelper.feedback(player, "message.futuregadgets.locked", false);
                return;
            }

            data.toggleFavorite(type);
            data.save(pocket);
            PocketHelper.sync(player);
        });
        ctx.get().setPacketHandled(true);
    }
}
