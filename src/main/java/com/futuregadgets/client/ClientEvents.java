package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.RequestBarrierFilterPacket;
import com.futuregadgets.network.RequestPocketPacket;
import com.futuregadgets.network.UseSelectedGadgetPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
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
        /*
         * 适应灯激活期间，抹掉客户端本地的着火计时。
         *
         * 泡岩浆时客户端的 baseTick 会本地执行 lavaHurt 的 igniteForSeconds(15)，
         * 服务端的清火包根本压不住客户端每 tick 重新点燃的火焰 overlay——
         * 这正是“服务端明明在清火、屏幕却一直烧”的原因。在客户端本地
         * 同步清掉，玩家才真正看不到火。
         */
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (AdaptationClientState.active() && localPlayer != null
                && localPlayer.getRemainingFireTicks() > 0) {
            localPlayer.setRemainingFireTicks(0);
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
        BarrierClientState.clear();
        AdaptationClientState.setActive(false);
        CloakClientState.clear();
        TrackingClientData.clear();
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        BarrierClientState.clear();
        AdaptationClientState.setActive(false);
        CloakClientState.clear();
        TrackingClientData.clear();
    }
}
