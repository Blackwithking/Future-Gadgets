package com.futuregadgets.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 客户端记录哪些玩家当前开着壁垒球。服务端通过 BarrierStatePacket 广播，
 * 本地与远程玩家一视同仁，渲染器据此为每个玩家画球壳。
 */
@OnlyIn(Dist.CLIENT)
public final class BarrierClientState {
    private static final Set<UUID> ACTIVE_IDS = ConcurrentHashMap.newKeySet();

    private BarrierClientState() {
    }

    public static void setActive(UUID playerId, boolean active) {
        if (active) {
            ACTIVE_IDS.add(playerId);
        } else {
            ACTIVE_IDS.remove(playerId);
        }
    }

    public static boolean isActive(UUID playerId) {
        return ACTIVE_IDS.contains(playerId);
    }

    /** 渲染线程会遍历并清理这份快照，返回副本避免并发修改。 */
    public static Set<UUID> copyActiveIds() {
        return new HashSet<>(ACTIVE_IDS);
    }

    public static void clear() {
        ACTIVE_IDS.clear();
    }
}
