package com.futuregadgets.gadget.impl;

import com.futuregadgets.event.CommonEvents;
import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.List;

/**
 * 石头帽:头部开关类道具,启用后怪物不会主动锁定玩家(攻击后短暂失效)。
 * 使用逻辑迁自 GadgetUseHandler.toggleHead 的 STONE_HAT 分支,
 * tick 逻辑迁自 CommonEvents.onPlayerTick 的每 20 tick 石头帽结算块,
 * 两处原代码均保留至 Wave 3 接线删除。
 */
public final class StoneHatGadget implements Gadget, StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.STONE_HAT;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        PocketData data = ctx.data();
        boolean enabling = !data.isActive(type());
        if (enabling) {
            data.setActive(type());
            CommonEvents.clearStoneHatAggro(player);
            ctx.feedback("message.futuregadgets.stone_on", true);
        } else {
            data.clearActive(type());
            ctx.feedback("message.futuregadgets.stone_off", true);
        }
        return true;
    }

    /**
     * 每 20 tick 结算一次(tickInterval 节流):
     * 非创造/旁观时扣 5 点能量,能量不足则自动关闭并提示;
     * 仍然生效时清一次周围怪物的锁定。
     * 与 CommonEvents.onPlayerTick 中的原结算块逐行对应。
     */
    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        // 口袋数据缺失时跳过,与原版 data != null 守卫一致。
        if (data == null) {
            return;
        }
        if (data.isActive(GadgetType.STONE_HAT)) {
            boolean active = true;
            if (!player.isCreative() && !player.isSpectator()) {
                if (!data.spendEnergy(5)) {
                    data.clearActive(GadgetType.STONE_HAT);
                    PocketHelper.save(player, data);
                    PocketHelper.sync(player);
                    PocketHelper.feedback(player, "message.futuregadgets.stone_empty", false);
                    active = false;
                } else {
                    PocketHelper.save(player, data);
                    PocketHelper.sync(player);
                }
            }
            if (active) {
                clearStoneHatAggro(player);
            }
        }
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    /**
     * CommonEvents 原方法保留至 Wave 3 接线删除。
     */
    public static void clearStoneHatAggro(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(32.0D),
                mob -> mob.getTarget() == player);
        for (Mob mob : mobs) {
            if (CommonEvents.isBoss(mob) || CommonEvents.isProvoked(player, mob)) {
                continue;
            }
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
    }

    /** 石头帽状态保存在口袋 NBT(PocketData)中,无静态全局状态,默认空操作即可。 */
    @Override
    public void onLogout(ServerPlayer player) {
    }

    /** 同上:无全局静态状态需要清理,默认空操作。 */
    @Override
    public void onServerStop() {
    }
}
