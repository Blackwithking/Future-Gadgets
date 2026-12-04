package com.futuregadgets.network;

import com.futuregadgets.FutureGadgets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "8";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(FutureGadgets.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private ModNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, SyncPocketPacket.class,
                SyncPocketPacket::encode, SyncPocketPacket::decode, SyncPocketPacket::handle);
        CHANNEL.registerMessage(id++, OpenPocketPacket.class,
                OpenPocketPacket::encode, OpenPocketPacket::decode, OpenPocketPacket::handle);
        CHANNEL.registerMessage(id++, UseGadgetPacket.class,
                UseGadgetPacket::encode, UseGadgetPacket::decode, UseGadgetPacket::handle);
        CHANNEL.registerMessage(id++, ToggleFavoritePacket.class,
                ToggleFavoritePacket::encode, ToggleFavoritePacket::decode, ToggleFavoritePacket::handle);
        CHANNEL.registerMessage(id++, RequestPocketPacket.class,
                RequestPocketPacket::encode, RequestPocketPacket::decode, RequestPocketPacket::handle);
        CHANNEL.registerMessage(id++, FeedbackPacket.class,
                FeedbackPacket::encode, FeedbackPacket::decode, FeedbackPacket::handle);
        CHANNEL.registerMessage(id++, UseSelectedGadgetPacket.class,
                UseSelectedGadgetPacket::encode, UseSelectedGadgetPacket::decode, UseSelectedGadgetPacket::handle);
        CHANNEL.registerMessage(id++, OpenBarrierFilterPacket.class,
                OpenBarrierFilterPacket::encode, OpenBarrierFilterPacket::decode, OpenBarrierFilterPacket::handle);
        CHANNEL.registerMessage(id++, UpdateBarrierFilterPacket.class,
                UpdateBarrierFilterPacket::encode, UpdateBarrierFilterPacket::decode, UpdateBarrierFilterPacket::handle);
        CHANNEL.registerMessage(id++, BarrierStatePacket.class,
                BarrierStatePacket::encode, BarrierStatePacket::decode, BarrierStatePacket::handle);
        CHANNEL.registerMessage(id++, AdaptationStatePacket.class,
                AdaptationStatePacket::encode, AdaptationStatePacket::decode, AdaptationStatePacket::handle);
        CHANNEL.registerMessage(id++, RequestBarrierFilterPacket.class,
                RequestBarrierFilterPacket::encode, RequestBarrierFilterPacket::decode, RequestBarrierFilterPacket::handle);
        CHANNEL.registerMessage(id++, CloakStatePacket.class,
                CloakStatePacket::encode, CloakStatePacket::decode, CloakStatePacket::handle);
        CHANNEL.registerMessage(id++, OpenAnywhereDoorPacket.class,
                OpenAnywhereDoorPacket::encode, OpenAnywhereDoorPacket::decode, OpenAnywhereDoorPacket::handle);
        CHANNEL.registerMessage(id++, DoorTeleportPacket.class,
                DoorTeleportPacket::encode, DoorTeleportPacket::decode, DoorTeleportPacket::handle);
        CHANNEL.registerMessage(id++, DoorTeleportToPacket.class,
                DoorTeleportToPacket::encode, DoorTeleportToPacket::decode, DoorTeleportToPacket::handle);
        CHANNEL.registerMessage(id++, OpenRadarMapPacket.class,
                OpenRadarMapPacket::encode, OpenRadarMapPacket::decode, OpenRadarMapPacket::handle);
        CHANNEL.registerMessage(id++, RequestRadarPacket.class,
                RequestRadarPacket::encode, RequestRadarPacket::decode, RequestRadarPacket::handle);
        CHANNEL.registerMessage(id++, RadarDataPacket.class,
                RadarDataPacket::encode, RadarDataPacket::decode, RadarDataPacket::handle);
    }

    public static <T> void sendToPlayer(ServerPlayer player, T packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    /**
     * 发给正在跟踪 player 的所有客户端以及 player 自己。
     * 用于壁垒球这类“所有旁观者都该看到”的按视野广播状态。
     */
    public static <T> void sendToTrackingAndSelf(ServerPlayer player, T packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), packet);
    }

    public static <T> void sendToServer(T packet) {
        CHANNEL.sendToServer(packet);
    }
}
