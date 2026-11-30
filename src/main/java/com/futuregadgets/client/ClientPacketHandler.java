package com.futuregadgets.client;

import com.futuregadgets.network.FeedbackPacket;
import com.futuregadgets.network.SyncPocketPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPacketHandler {
    private ClientPacketHandler() {
    }

    public static void handleSync(SyncPocketPacket packet) {
        PocketClientData.update(packet);
    }

    public static void handleOpen(boolean radial) {
        if (radial) {
            Minecraft.getInstance().setScreen(new RadialMenuScreen());
        } else {
            Minecraft.getInstance().setScreen(new PocketScreen());
        }
    }

    public static void handleFeedback(FeedbackPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.translatable(packet.messageKey()), true);
        }
    }
}
