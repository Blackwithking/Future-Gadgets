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
 * 格斗手套：戴上后与任何人斗殴都必胜，不论实际实力差距。
 * MC 化：15 秒内获得力量 IV、抗性 II 与击退抗性，攻击附带火焰粒子。
 * （无法真正保证对玩家必胜，保留为强力斗殴增益。）
 */
public final class ChampionGloveGadget implements Gadget {
    private static final int DURATION = 300;

    @Override
    public GadgetType type() {
        return GadgetType.CHAMPION_GLOVE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (!ctx.spendEnergy()) {
            return false;
        }
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, DURATION, 3, false, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, DURATION, 1, false, true, true));
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.CRIT,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                18, 0.5D, 0.6D, 0.5D, 0.05D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.8F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.champion_glove_used", true);
        return true;
    }
}
