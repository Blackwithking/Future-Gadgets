package com.futuregadgets.pocket;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 修复贴状态：记录被完全修复物品的旧耐久与到期时间，到期后把耐久还原。
 * 对应原作「蓝色创可贴贴上去修复、撕下则恢复损坏状态」的可逆修复。
 */
public final class RepairBandManager {
    public record State(int slot, Item item, int oldDamage, long expiresAt) {
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private RepairBandManager() {
    }

    public static void start(ServerPlayer player, int slot, Item item, int oldDamage, long expiresAt) {
        STATES.put(player.getUUID(), new State(slot, item, oldDamage, expiresAt));
    }

    public static State get(ServerPlayer player) {
        return STATES.get(player.getUUID());
    }

    /** 到期还原：物品仍在原槽位且仍是同一物品时，把耐久改回记录值。 */
    public static boolean restore(ServerPlayer player) {
        State state = STATES.remove(player.getUUID());
        if (state == null) {
            return false;
        }
        ItemStack stack = player.getInventory().getItem(state.slot());
        if (!stack.isEmpty() && stack.is(state.item())) {
            stack.setDamageValue(Math.min(state.oldDamage(), Math.max(0, stack.getMaxDamage() - 1)));
        }
        return true;
    }

    public static void clear(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }

    public static void clearAll() {
        STATES.clear();
    }
}
