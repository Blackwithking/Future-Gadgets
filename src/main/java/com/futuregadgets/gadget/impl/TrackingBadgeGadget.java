package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetTargeting;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.TrackingManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * 追踪徽章:标记视线内的生物/玩家,最多同时标记 8 个。
 * 迁移自 {@code GadgetUseHandler.trackingBadge}。
 */
public final class TrackingBadgeGadget implements StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.TRACKING_BADGE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        LivingEntity target = GadgetTargeting.findTrackedTarget(ctx.player(), 32.0D);
        if (target == null) {
            ctx.feedback("message.futuregadgets.tracking_badge_fail", false);
            return false;
        }
        if (!ctx.spendEnergy(ctx.type().energyCost())) {
            return false;
        }
        int count = TrackingManager.mark(ctx.player(), target, ctx.now());
        if (count < 0) {
            ctx.feedback("message.futuregadgets.tracking_badge_fail", false);
            return false;
        }
        ctx.player().displayClientMessage(
                Component.translatable("message.futuregadgets.tracking_badge_marked", count), true);
        ctx.setCooldown();
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        TrackingManager.tick(player, now);
    }

    @Override
    public void onLogout(ServerPlayer player) {
        TrackingManager.clear(player.getUUID());
    }

    @Override
    public void onServerStop() {
        TrackingManager.clearAll();
    }
}
