package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.FlightHelper;
import com.futuregadgets.pocket.PocketData;
import net.minecraft.server.level.ServerPlayer;

/**
 * 竹蜻蜓:头部开关类道具,启用后获得类似创造模式的飞行,
 * 飞行期间的能量消耗与失效判定由 {@link FlightHelper#tick} 每 tick 结算。
 * 逻辑迁自 GadgetUseHandler.toggleHead 的 BAMBOO_COPTER 分支,原方法保留至 Wave 3 接线删除。
 * 无能量/冷却(与原实现一致)。
 */
public final class BambooCopterGadget implements Gadget, StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.BAMBOO_COPTER;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        PocketData data = ctx.data();
        boolean enabling = !data.isActive(type());
        if (enabling) {
            data.setActive(type());
            ctx.feedback("message.futuregadgets.copter_on", true);
        } else {
            data.clearActive(type());
            FlightHelper.revoke(player);
            ctx.feedback("message.futuregadgets.copter_off", true);
        }
        FlightHelper.setEnabled(player, enabling);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        FlightHelper.tick(player);
    }

    @Override
    public void onLogout(ServerPlayer player) {
        FlightHelper.revoke(player);
    }

    @Override
    public void onServerStop() {
        FlightHelper.clearAll();
    }
}
