package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.RequestBarrierFilterPacket;
import com.futuregadgets.network.RequestPocketPacket;
import com.futuregadgets.network.UseSelectedGadgetPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (ClientSetup.RADIAL_KEY.consumeClick()) {
            if (Minecraft.getInstance().screen == null) {
                ModNetwork.sendToServer(new RequestPocketPacket(true));
            }
        }
        while (ClientSetup.QUICK_USE_KEY.consumeClick()) {
            if (Minecraft.getInstance().screen == null) {
                ModNetwork.sendToServer(new UseSelectedGadgetPacket());
            }
        }
        while (ClientSetup.BARRIER_FILTER_KEY.consumeClick()) {
            if (Minecraft.getInstance().screen == null) {
                ModNetwork.sendToServer(new RequestBarrierFilterPacket());
            }
        }
    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        BarrierClientState.setActive(false);
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        BarrierClientState.setActive(false);
    }
}
