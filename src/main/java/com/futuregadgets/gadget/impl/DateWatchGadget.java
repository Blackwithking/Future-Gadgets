package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * 转变日期手表：转动发条改变显示日期后，周围的日期就变成所设日期。
 * MC 化：直接使用把日期拨到明天，潜行使用拨回昨天；月相也随之改变。
 */
public final class DateWatchGadget implements Gadget {
    private static final long DAY_TICKS = 24000L;

    @Override
    public GadgetType type() {
        return GadgetType.DATE_WATCH;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (!ctx.spendEnergy()) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        long current = level.getDayTime();
        long next = player.isShiftKeyDown() ? current - DAY_TICKS : current + DAY_TICKS;
        while (next < 0L) {
            next += DAY_TICKS * 1000L;
        }
        level.setDayTime(next);

        level.sendParticles(ParticleTypes.ENCHANT,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                20, 0.5D, 0.6D, 0.5D, 0.03D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.7F, 1.2F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.date_watch_used", next / DAY_TICKS), true);
        return true;
    }
}
