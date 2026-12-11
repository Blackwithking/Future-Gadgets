package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetTargeting;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;

/**
 * 健忘棒：设定时间后敲对方头部，抹掉该时段的记忆。
 * MC 化：敲击视线内的生物，清空它当前的全部药水效果并让它短暂眩晕；
 * 潜行使用则敲自己。
 */
public final class ForgetStickGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.FORGET_STICK;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        LivingEntity target = GadgetTargeting.findLivingTarget(player, 4.0D, 0.4D);
        if (target == null && player.isShiftKeyDown()) {
            target = player;
        }
        if (target == null) {
            ctx.feedback("message.futuregadgets.forget_stick_miss", false);
            return false;
        }
        if (!ctx.spendEnergy()) {
            return false;
        }

        for (MobEffectInstance effect : new ArrayList<>(target.getActiveEffects())) {
            target.removeEffect(effect.getEffect());
        }
        if (target != player) {
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, false, true, true));
        }

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.WITCH,
                target.getX(), target.getY() + 1.2D, target.getZ(),
                18, 0.4D, 0.5D, 0.4D, 0.02D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 0.7F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.forget_stick_used", target.getDisplayName()), true);
        return true;
    }
}
