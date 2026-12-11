package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * 力量铁镐：鹤嘴镐，把使用者施加的微小力气放大 100 倍，挖掘毫不费力。
 * MC 化：60 秒内获得急迫 V，大幅提升挖掘速度。
 */
public final class PowerPickaxeGadget implements Gadget {
    private static final int DURATION = 1200;

    @Override
    public GadgetType type() {
        return GadgetType.POWER_PICKAXE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (!ctx.spendEnergy()) {
            return false;
        }
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, DURATION, 4, false, true, true));
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.CRIT,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                14, 0.4D, 0.5D, 0.4D, 0.03D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.4F, 1.8F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.power_pickaxe_used", true);
        return true;
    }
}
