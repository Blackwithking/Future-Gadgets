package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.UtilityStates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * 飘飘药:每次使用增加 1 格悬浮高度,持续 90 秒,悬浮时无法移动。
 * 迁移自 {@code GadgetUseHandler.floatingPill}。
 */
public final class FloatingPillGadget implements StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.FLOATING_PILL;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        if (UtilityStates.isAtMaxFloat(ctx.player())) {
            ctx.player().displayClientMessage(
                    Component.translatable("message.futuregadgets.floating_pill_max"), true);
            return false;
        }

        if (!ctx.spendEnergy(ctx.type().energyCost())) {
            return false;
        }

        UtilityStates.startFloat(ctx.player(), ctx.now());

        ServerLevel level = ctx.player().serverLevel();
        level.sendParticles(ParticleTypes.END_ROD,
                ctx.player().getX(), ctx.player().getY() + 0.6D, ctx.player().getZ(),
                28, 0.4D, 0.9D, 0.4D, 0.02D);
        level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.4F);

        ctx.setCooldown();
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        UtilityStates.tickFloat(player, now);
    }

    @Override
    public void onLogout(ServerPlayer player) {
        // 适应灯共用此清理,幂等双调用可接受
        UtilityStates.clear(player);
    }

    @Override
    public void onServerStop() {
        UtilityStates.clearAll();
    }
}
