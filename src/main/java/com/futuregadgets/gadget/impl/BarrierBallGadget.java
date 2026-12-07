package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.PlayerGadgetStatePacket;
import com.futuregadgets.pocket.BarrierManager;
import com.futuregadgets.pocket.PocketData;
import net.minecraft.server.level.ServerPlayer;

/**
 * 壁垒球:开关/能量消耗/排斥/破坏逻辑全部在 {@link BarrierManager} 内部,
 * 本类负责使用入口与 tick/生命周期/可见性同步钩子。
 * 逻辑迁自 GadgetUseHandler 的壁垒球分支与 CommonEvents 的壁垒球结算/跟踪补发块,原代码保留至 Wave 3 接线删除。
 */
public final class BarrierBallGadget implements Gadget, StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.BARRIER_BALL;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        return BarrierManager.toggle(ctx.player(), ctx.data());
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        BarrierManager.tick(player);
    }

    @Override
    public void onLogout(ServerPlayer player) {
        BarrierManager.clear(player.getUUID());
    }

    @Override
    public void onServerStop() {
        BarrierManager.clearAll();
    }

    @Override
    public void onStartTracking(ServerPlayer viewer, ServerPlayer target) {
        if (BarrierManager.isActive(target)) {
            ModNetwork.sendToPlayer(viewer,
                    new PlayerGadgetStatePacket(target.getUUID(), type().id(), true));
        }
    }
}
