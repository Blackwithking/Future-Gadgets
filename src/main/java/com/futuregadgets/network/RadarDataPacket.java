package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record RadarDataPacket(List<RadarTarget> targets) {
    public record RadarTarget(
            String name,
            String dimension,
            int x,
            int y,
            int z,
            int style,
            double distance,
            boolean sameDimension,
            long remainingTicks
    ) {
        public void encode(FriendlyByteBuf buf) {
            buf.writeUtf(this.name);
            buf.writeUtf(this.dimension);
            buf.writeVarInt(this.x);
            buf.writeVarInt(this.y);
            buf.writeVarInt(this.z);
            buf.writeVarInt(this.style);
            buf.writeDouble(this.distance);
            buf.writeBoolean(this.sameDimension);
            buf.writeVarLong(this.remainingTicks);
        }

        public static RadarTarget decode(FriendlyByteBuf buf) {
            return new RadarTarget(
                    buf.readUtf(),
                    buf.readUtf(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readDouble(),
                    buf.readBoolean(),
                    buf.readVarLong()
            );
        }
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.targets.size());
        for (RadarTarget target : this.targets) {
            target.encode(buf);
        }
    }

    public static RadarDataPacket decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<RadarTarget> targets = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            targets.add(RadarTarget.decode(buf));
        }
        return new RadarDataPacket(targets);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleRadarData(this)));
        ctx.get().setPacketHandled(true);
    }
}
