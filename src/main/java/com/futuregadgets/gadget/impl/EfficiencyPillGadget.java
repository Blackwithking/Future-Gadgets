package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.EfficiencyPillManager;
import com.futuregadgets.pocket.PocketData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * 提高效率丸：多次服用会叠加层数。第 1 次急迫 III + 速度 II / 60 秒，
 * 第 2 次急迫 IV + 速度 III / 120 秒，以此类推。
 * 到期时增益翻转成同等级的挖掘疲劳与缓慢，持续时间与增益相同。
 */
public final class EfficiencyPillGadget implements StatefulGadget {
    private static final int BASE_DURATION = 1200;

    @Override
    public GadgetType type() {
        return GadgetType.EFFICIENCY_PILL;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        long now = ctx.now();
        EfficiencyPillManager.State current = EfficiencyPillManager.get(player.getUUID());
        int stacks = (current != null && now < current.expiresAt()) ? current.stacks() + 1 : 1;
        int duration = BASE_DURATION * stacks;

        if (!ctx.spendEnergy()) {
            return false;
        }

        player.removeEffect(MobEffects.DIG_SPEED);
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        // 第 1 层：急迫 III(amplifier 2) + 速度 II(amplifier 1)。
        player.addEffect(new MobEffectInstance(
                MobEffects.DIG_SPEED, duration, stacks + 1, false, true, true));
        player.addEffect(new MobEffectInstance(
                MobEffects.MOVEMENT_SPEED, duration, stacks, false, true, true));
        EfficiencyPillManager.set(player.getUUID(),
                new EfficiencyPillManager.State(stacks, now + duration));

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                18, 0.5D, 0.6D, 0.5D, 0.02D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 1.2F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.efficiency_pill_stacks",
                        stacks, duration / 20), true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        EfficiencyPillManager.State state = EfficiencyPillManager.get(player.getUUID());
        if (state == null || now < state.expiresAt()) {
            return;
        }

        int duration = BASE_DURATION * state.stacks();
        int hasteAmplifier = state.stacks() + 1;
        int speedAmplifier = state.stacks();
        player.removeEffect(MobEffects.DIG_SPEED);
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        player.addEffect(new MobEffectInstance(
                MobEffects.DIG_SLOWDOWN, duration, hasteAmplifier, false, true, true));
        player.addEffect(new MobEffectInstance(
                MobEffects.MOVEMENT_SLOWDOWN, duration, speedAmplifier, false, true, true));
        EfficiencyPillManager.clear(player.getUUID());
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.efficiency_pill_crash",
                        state.stacks(), duration / 20), true);
    }

    @Override
    public int tickInterval() {
        return 5;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        EfficiencyPillManager.clear(player.getUUID());
    }

    @Override
    public void onServerStop() {
        EfficiencyPillManager.clearAll();
    }
}
