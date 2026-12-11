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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * 能力磁带：录有马拉松选手、数学家、歌手等能力的卡带，贴到身上 1 小时发挥该能力。
 * MC 化：随机加载一种职业能力 10 分钟（矿工急迫 / 跑者速度 / 医生再生 / 力士力量）。
 */
public final class AbilityCassetteGadget implements Gadget {
    private static final int DURATION = 12000;

    @Override
    public GadgetType type() {
        return GadgetType.ABILITY_CASSETTE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (!ctx.spendEnergy()) {
            return false;
        }
        int pick = player.getRandom().nextInt(4);
        String abilityKey;
        switch (pick) {
            case 0 -> {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, DURATION, 3, false, true, true));
                abilityKey = "message.futuregadgets.ability_cassette_miner";
            }
            case 1 -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, DURATION, 3, false, true, true));
                abilityKey = "message.futuregadgets.ability_cassette_runner";
            }
            case 2 -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, DURATION, 1, false, true, true));
                abilityKey = "message.futuregadgets.ability_cassette_doctor";
            }
            default -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, DURATION, 3, false, true, true));
                abilityKey = "message.futuregadgets.ability_cassette_wrestler";
            }
        }
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.NOTE,
                player.getX(), player.getY() + 1.4D, player.getZ(),
                12, 0.5D, 0.4D, 0.5D, 1.0D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARMOR_EQUIP_CHAIN, SoundSource.PLAYERS, 0.8F, 1.2F);
        ctx.setCooldown();
        player.displayClientMessage(Component.translatable(abilityKey), true);
        return true;
    }
}
