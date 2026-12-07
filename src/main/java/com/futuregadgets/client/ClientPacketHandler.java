package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.network.FeedbackPacket;
import com.futuregadgets.network.OpenAnywhereDoorPacket;
import com.futuregadgets.network.RadarDataPacket;
import com.futuregadgets.network.SyncPocketPacket;
import com.futuregadgets.pocket.BarrierFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.UUID;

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

    public static void handleOpenBarrierFilter(BarrierFilter filter) {
        Minecraft.getInstance().setScreen(new BarrierFilterScreen(filter));
    }

    /**
     * 玩家道具状态泛化包的服务端→客户端入口,按 gadgetId 分发到对应的客户端状态。
     * 未知 id 只记警告并忽略,避免旧/新客户端混用时崩溃。
     */
    public static void handlePlayerGadgetState(UUID playerId, String gadgetId, boolean active) {
        switch (gadgetId) {
            case "barrier_ball" -> BarrierClientState.setActive(playerId, active);
            case "invisibility_cloak" -> CloakClientState.set(playerId, active);
            case "adaptation_light" -> AdaptationClientState.setActive(active);
            default -> FutureGadgets.LOGGER.warn("收到未知的道具状态 gadgetId: {}", gadgetId);
        }
    }

    public static void handleRadarData(RadarDataPacket packet) {
        RadarClientData.update(packet.targets());
        if (Minecraft.getInstance().screen instanceof RadarMapScreen screen) {
            screen.setTargets(packet.targets());
        }
    }

    public static void handleOpenRadarMap() {
        Minecraft.getInstance().setScreen(new RadarMapScreen());
    }

    public static void handleOpenAnywhereDoor(OpenAnywhereDoorPacket packet) {
        Minecraft.getInstance().setScreen(new AnywhereDoorScreen(
                packet.doorPos(),
                packet.energy(),
                packet.partnerDimension(),
                packet.partnerPos(),
                packet.linked(),
                packet.dimensions()
        ));
    }

    public static void handleFeedback(FeedbackPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.translatable(packet.messageKey()), true);
        }
    }
}
