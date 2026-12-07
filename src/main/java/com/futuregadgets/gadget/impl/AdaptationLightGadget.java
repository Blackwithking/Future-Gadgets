package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.UtilityStates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * 适应灯:持续期间反复清除玩家全部效果并保持水下/防火安全。
 * 持续状态记录在 {@link UtilityStates},本类负责使用入口与 tick/生命周期钩子。
 * 逻辑迁自 GadgetUseHandler.adaptationLight,语句顺序保持一致。
 */
public class AdaptationLightGadget implements StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.ADAPTATION_LIGHT;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (!ctx.spendEnergy(ctx.type().energyCost())) {
            return false;
        }

        // 状态包与提示文案保留在 UtilityStates.startAdaptation 内部,不在此搬动。
        UtilityStates.startAdaptation(player, ctx.now());

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.ENCHANT,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                24, 0.6D, 0.8D, 0.6D, 0.05D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.25F);

        ctx.setCooldown();
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        UtilityStates.tickAdaptation(player, now);
    }

    @Override
    public void onLogout(ServerPlayer player) {
        // 飘飘药共用此清理,幂等双调用可接受
        UtilityStates.clear(player);
    }

    @Override
    public void onServerStop() {
        UtilityStates.clearAll();
    }
}
