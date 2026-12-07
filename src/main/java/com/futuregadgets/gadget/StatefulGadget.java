package com.futuregadgets.gadget;

import com.futuregadgets.pocket.PocketData;
import net.minecraft.server.level.ServerPlayer;

/**
 * 有持续状态的道具:除一次性使用外,还需要按 tick 推进逻辑并响应玩家生命周期事件。
 * 生命周期钩子均提供默认空操作,实现类按需覆写。
 */
public interface StatefulGadget extends Gadget {
    /**
     * 服务端玩家 tick 回调,由公共事件按 {@link #tickInterval()} 节流后调用。
     *
     * @param now 当前游戏时间(毫秒),用于冷却/到期判断
     */
    void onPlayerTick(ServerPlayer player, PocketData data, long now);

    /** tick 回调节流间隔(tick),默认每 tick 执行一次。 */
    default int tickInterval() {
        return 1;
    }

    /** 玩家退出服务器时清理该道具相关状态,默认空操作。 */
    default void onLogout(ServerPlayer player) {
    }

    /** 玩家死亡/克隆重建时迁移该道具相关状态,默认空操作。 */
    default void onClone(ServerPlayer player) {
    }

    /** 玩家切换维度时迁移该道具相关状态,默认空操作。 */
    default void onDimensionChange(ServerPlayer player) {
    }

    /** 服务器停止时清理该道具的全局状态,默认空操作。 */
    default void onServerStop() {
    }

    /** 目标玩家进入观察者的同步范围时,向观察者推送该道具的可见状态,默认空操作。 */
    default void onStartTracking(ServerPlayer viewer, ServerPlayer target) {
    }
}
