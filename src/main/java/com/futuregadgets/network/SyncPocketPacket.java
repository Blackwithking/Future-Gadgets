package com.futuregadgets.network;

import com.futuregadgets.Config;
import com.futuregadgets.client.ClientPacketHandler;
import com.futuregadgets.pocket.PocketData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public record SyncPocketPacket(
        int energy,
        int capacity,
        List<String> unlocked,
        List<String> favorites,
        Map<String, Long> cooldowns,
        List<String> active,
        String selected
) {
    public static SyncPocketPacket from(PocketData data, long gameTime) {
        return new SyncPocketPacket(
                data.getEnergy(),
                Config.pocketCapacity,
                new ArrayList<>(data.getUnlocked()),
                new ArrayList<>(data.getFavorites()),
                new HashMap<>(data.getCooldowns()),
                new ArrayList<>(data.getActive()),
                data.getSelectedId()
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.energy);
        buf.writeVarInt(this.capacity);

        buf.writeVarInt(this.unlocked.size());
        for (String value : this.unlocked) {
            buf.writeUtf(value);
        }

        buf.writeVarInt(this.favorites.size());
        for (String value : this.favorites) {
            buf.writeUtf(value);
        }

        buf.writeVarInt(this.cooldowns.size());
        for (Map.Entry<String, Long> entry : this.cooldowns.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeVarLong(entry.getValue());
        }

        buf.writeVarInt(this.active.size());
        for (String value : this.active) {
            buf.writeUtf(value);
        }

        buf.writeUtf(this.selected);
    }

    public static SyncPocketPacket decode(FriendlyByteBuf buf) {
        int energy = buf.readVarInt();
        int capacity = buf.readVarInt();

        int unlockedSize = buf.readVarInt();
        List<String> unlocked = new ArrayList<>(unlockedSize);
        for (int i = 0; i < unlockedSize; i++) {
            unlocked.add(buf.readUtf());
        }

        int favoriteSize = buf.readVarInt();
        List<String> favorites = new ArrayList<>(favoriteSize);
        for (int i = 0; i < favoriteSize; i++) {
            favorites.add(buf.readUtf());
        }

        int cooldownSize = buf.readVarInt();
        Map<String, Long> cooldowns = new HashMap<>();
        for (int i = 0; i < cooldownSize; i++) {
            cooldowns.put(buf.readUtf(), buf.readVarLong());
        }

        int activeSize = buf.readVarInt();
        List<String> active = new ArrayList<>(activeSize);
        for (int i = 0; i < activeSize; i++) {
            active.add(buf.readUtf());
        }

        String selected = buf.readUtf();
        return new SyncPocketPacket(energy, capacity, unlocked, favorites, cooldowns, active, selected);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleSync(this)));
        ctx.get().setPacketHandled(true);
    }
}
