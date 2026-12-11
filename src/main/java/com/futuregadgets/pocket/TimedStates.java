package com.futuregadgets.pocket;

import com.futuregadgets.gadget.GadgetType;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 定时道具状态：按玩家 + 道具类型记录到期时间（游戏刻）。
 * 适用于「使用一次、维持一段时间」的道具（变色龙茶、怪物帽、护身符、报警天线等）。
 * 与 {@link PocketData#isActive} 的开关状态区分：这里的状态不进背包 NBT，退出即失效。
 */
public final class TimedStates {
    private static final Map<UUID, Map<GadgetType, Long>> UNTIL = new HashMap<>();

    private TimedStates() {
    }

    public static void start(ServerPlayer player, GadgetType type, long until) {
        UNTIL.computeIfAbsent(player.getUUID(), key -> new HashMap<>()).put(type, until);
    }

    public static boolean isActive(ServerPlayer player, GadgetType type) {
        Map<GadgetType, Long> states = UNTIL.get(player.getUUID());
        if (states == null) {
            return false;
        }
        Long until = states.get(type);
        if (until == null) {
            return false;
        }
        if (player.level().getGameTime() >= until) {
            states.remove(type);
            return false;
        }
        return true;
    }

    public static long remaining(ServerPlayer player, GadgetType type) {
        Map<GadgetType, Long> states = UNTIL.get(player.getUUID());
        if (states == null) {
            return 0L;
        }
        Long until = states.get(type);
        if (until == null) {
            return 0L;
        }
        return Math.max(0L, until - player.level().getGameTime());
    }

    /**
     * 取出并消费一次到期事件：状态存在且已到期时移除并返回 true。
     * 用于在 tick 中只播报一次「效果结束」。
     */
    public static boolean consumeExpiry(ServerPlayer player, GadgetType type) {
        Map<GadgetType, Long> states = UNTIL.get(player.getUUID());
        if (states == null) {
            return false;
        }
        Long until = states.get(type);
        if (until == null) {
            return false;
        }
        if (player.level().getGameTime() < until) {
            return false;
        }
        states.remove(type);
        return true;
    }

    public static void clear(ServerPlayer player, GadgetType type) {
        Map<GadgetType, Long> states = UNTIL.get(player.getUUID());
        if (states != null) {
            states.remove(type);
        }
    }

    public static void clearAll(ServerPlayer player) {
        UNTIL.remove(player.getUUID());
    }

    public static void clearAllGlobal() {
        UNTIL.clear();
    }
}
