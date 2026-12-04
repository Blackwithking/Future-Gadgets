package com.futuregadgets.client;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.SyncPocketPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
public final class PocketClientData {
    private static int energy;
    private static int capacity = 10000;
    private static final Set<String> UNLOCKED = new HashSet<>();
    private static final Set<String> FAVORITES = new HashSet<>();
    private static final Map<String, Long> COOLDOWNS = new HashMap<>();
    private static final Set<String> ACTIVE = new HashSet<>();
    private static String selected = "";

    private PocketClientData() {
    }

    public static void update(SyncPocketPacket packet) {
        energy = packet.energy();
        capacity = Math.max(1, packet.capacity());
        UNLOCKED.clear();
        UNLOCKED.addAll(packet.unlocked());
        FAVORITES.clear();
        FAVORITES.addAll(packet.favorites());
        COOLDOWNS.clear();
        COOLDOWNS.putAll(packet.cooldowns());
        ACTIVE.clear();
        ACTIVE.addAll(packet.active());
        selected = packet.selected();
    }

    public static int energy() {
        return energy;
    }

    public static int capacity() {
        return capacity;
    }

    public static boolean isUnlocked(GadgetType type) {
        var player = Minecraft.getInstance().player;
        if (player != null && (player.isCreative() || player.isSpectator())) {
            return true;
        }
        return UNLOCKED.contains(type.id());
    }

    public static boolean isFavorite(GadgetType type) {
        return FAVORITES.contains(type.id());
    }

    public static boolean isActive(GadgetType type) {
        return ACTIVE.contains(type.id());
    }

    public static boolean isSelected(GadgetType type) {
        return type.id().equals(selected);
    }

    public static GadgetType selectedType() {
        return GadgetType.byId(selected);
    }

    public static long cooldownRemaining(GadgetType type) {
        var player = Minecraft.getInstance().player;
        if (player != null && (player.isCreative() || player.isSpectator())) {
            return 0L;
        }
        Level level = Minecraft.getInstance().level;
        long now = level == null ? 0L : level.getGameTime();
        return Math.max(0L, COOLDOWNS.getOrDefault(type.id(), 0L) - now);
    }
}
