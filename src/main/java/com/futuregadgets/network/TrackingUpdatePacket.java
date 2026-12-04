package com.futuregadgets.network;

import com.futuregadgets.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record TrackingUpdatePacket(
        boolean active,
        String name,
        String dimension,
        int x,
        int y,
        int z,
        double distance,
        boolean sameDimension,
        long remainingTicks
) {
    public static TrackingUpdatePacket clear() {
        return new TrackingUpdatePacket(false, "", "", 0, 0, 0, -1.0D, false, 0L);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.active);
        if (!this.active) {
            return;
        }
        buf.writeUtf(this.name);
        buf.writeUtf(this.dimension);
        buf.writeVarInt(this.x);
        buf.writeVarInt(this.y);
        buf.writeVarInt(this.z);
        buf.writeDouble(this.distance);
        buf.writeBoolean(this.sameDimension);
        buf.writeVarLong(this.remainingTicks);
    }

    public static TrackingUpdatePacket decode(FriendlyByteBuf buf) {
        boolean active = buf.readBoolean();
        if (!active) {
            return clear();
        }
        return new TrackingUpdatePacket(
                true,
                buf.readUtf(),
                buf.readUtf(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readDouble(),
                buf.readBoolean(),
                buf.readVarLong()
        );
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleTracking(this)));
        ctx.get().setPacketHandled(true);
    }
}
