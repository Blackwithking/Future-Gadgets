package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import com.futuregadgets.pocket.TimedStates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * 有效果护身符：贴在肚子上可挡掉一切灾祸，但灾祸只是被转移。
 * MC 化：60 秒内下一次受伤被完全免除，代价是 8 秒饥饿与缓慢。
 */
public final class LuckyCharmGadget implements StatefulGadget {
    private static final int DURATION = 1200;

    @Override
    public GadgetType type() {
        return GadgetType.LUCKY_CHARM;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        if (!ctx.spendEnergy()) {
            return false;
        }
        TimedStates.start(ctx.player(), type(), ctx.now() + DURATION);
        ServerLevel level = ctx.player().serverLevel();
        level.sendParticles(ParticleTypes.ENCHANT,
                ctx.player().getX(), ctx.player().getY() + 1.0D, ctx.player().getZ(),
                18, 0.5D, 0.6D, 0.5D, 0.03D);
        level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.6F, 1.4F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.lucky_charm_used", true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (TimedStates.consumeExpiry(player, type())) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.lucky_charm_end"), true);
        }
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        TimedStates.clear(player, type());
    }
}
