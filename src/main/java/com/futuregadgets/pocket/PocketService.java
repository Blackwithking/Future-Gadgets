package com.futuregadgets.pocket;

import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.SyncPocketPacket;
import com.futuregadgets.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Keeps the server-side pocket data for an online player coherent and avoids
 * parsing the same pocket NBT from every tick/manager call.
 */
public final class PocketService {
    private static final Map<UUID, PocketSession> SESSIONS = new HashMap<>();

    private PocketService() {
    }

    @Nullable
    public static PocketData getData(Player player) {
        PocketSession session = SESSIONS.get(player.getUUID());
        if (session != null && isStillCarried(player, session.pocket)) {
            return session.data;
        }
        SESSIONS.remove(player.getUUID());

        ItemStack pocket = PocketHelper.findPocket(player);
        if (pocket.isEmpty()) {
            return null;
        }

        PocketData data = PocketData.get(pocket);
        SESSIONS.put(player.getUUID(), new PocketSession(pocket, data));
        return data;
    }

    @Nullable
    public static PocketData getData(Player player, ItemStack pocket) {
        if (!pocket.is(ModItems.FOUR_DIMENSIONAL_POCKET.get())) {
            return getData(player);
        }

        PocketSession session = SESSIONS.get(player.getUUID());
        if (session != null && session.pocket == pocket && isStillCarried(player, pocket)) {
            return session.data;
        }

        SESSIONS.remove(player.getUUID());
        PocketData data = PocketData.get(pocket);
        SESSIONS.put(player.getUUID(), new PocketSession(pocket, data));
        return data;
    }

    public static void save(Player player, PocketData data) {
        PocketSession session = SESSIONS.get(player.getUUID());
        if (session != null && session.data == data) {
            if (isStillCarried(player, session.pocket)) {
                data.save(session.pocket);
            } else {
                SESSIONS.remove(player.getUUID());
            }
            return;
        }

        ItemStack pocket = PocketHelper.findPocket(player);
        if (!pocket.isEmpty()) {
            data.save(pocket);
        }
    }

    public static void sync(ServerPlayer player) {
        PocketData data = getData(player);
        if (data == null) {
            return;
        }
        ModNetwork.sendToPlayer(player, SyncPocketPacket.from(data, player.serverLevel().getGameTime()));
    }

    public static void clear(Player player) {
        SESSIONS.remove(player.getUUID());
    }

    public static void clearAll() {
        SESSIONS.clear();
    }

    private static boolean isStillCarried(Player player, ItemStack pocket) {
        if (pocket.isEmpty()) {
            return false;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack == pocket) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack == pocket) {
                return true;
            }
        }
        return false;
    }

    private static final class PocketSession {
        private final ItemStack pocket;
        private final PocketData data;

        private PocketSession(ItemStack pocket, PocketData data) {
            this.pocket = pocket;
            this.data = data;
        }
    }
}
