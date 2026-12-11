package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.TimedStates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * 爱斯基摩奶瓶：喝下后说一声「好热」，体感温度就降 3℃，药效结束前降不回去，最坏会冻住。
 * MC 化：5 分钟内免疫火焰与岩浆；在寒冷群系或细雪中会反而挨冻（缓慢并积累冻结）。
 */
public final class EskimoExtractGadget implements StatefulGadget {
    private static final int DURATION = 6000;

    @Override
    public GadgetType type() {
        return GadgetType.ESKIMO_EXTRACT;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (!ctx.spendEnergy()) {
            return false;
        }
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, DURATION, 0, false, true, true));
        TimedStates.start(player, type(), ctx.now() + DURATION);
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                20, 0.4D, 0.6D, 0.4D, 0.02D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 0.8F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.eskimo_extract_used", true);
        if (isCold(player)) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.eskimo_extract_freeze"), true);
        }
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (TimedStates.consumeExpiry(player, type())) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.eskimo_extract_end"), true);
            return;
        }
        if (!TimedStates.isActive(player, type())) {
            return;
        }
        if (isCold(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false, false));
            player.setTicksFrozen(Math.max(player.getTicksFrozen(), 100));
            ServerLevel level = player.serverLevel();
            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    4, 0.3D, 0.4D, 0.3D, 0.01D);
        }
    }

    @Override
    public int tickInterval() {
        return 40;
    }

    private static boolean isCold(ServerPlayer player) {
        return player.isInPowderSnow
                || player.serverLevel().getBiome(player.blockPosition()).value().getBaseTemperature() < 0.15F;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        TimedStates.clear(player, type());
    }
}
