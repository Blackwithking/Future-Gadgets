package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 微型雨云：目测约 2 米的小型云，可控制其下雨，用来灭火、浇灌作物。
 * MC 化：在面前降下一片小雨，催熟范围内作物并浇灭火焰；附带落水粒子。
 */
public final class MiniRainCloudGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.MINI_RAIN_CLOUD;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = player.serverLevel();
        HitResult hit = player.pick(6.0D, 0.0F, false);
        BlockPos center = hit instanceof BlockHitResult blockHit
                ? blockHit.getBlockPos().above()
                : player.blockPosition().above();

        if (!ctx.spendEnergy()) {
            return false;
        }

        int watered = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, -2, -4), center.offset(4, 3, 4))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) {
                level.removeBlock(pos, false);
                continue;
            }
            if (state.getBlock() instanceof CropBlock crop
                    && crop.isValidBonemealTarget(level, pos, state, false)
                    && crop.isBonemealSuccess(level, level.random, pos, state)) {
                crop.performBonemeal(level, level.random, pos, state);
                watered++;
            }
        }

        level.sendParticles(ParticleTypes.DRIPPING_WATER,
                center.getX() + 0.5D, center.getY() + 2.5D, center.getZ() + 0.5D,
                40, 2.5D, 0.6D, 2.5D, 0.0D);
        level.sendParticles(ParticleTypes.SPLASH,
                center.getX() + 0.5D, center.getY() + 0.2D, center.getZ() + 0.5D,
                24, 2.2D, 0.2D, 2.2D, 0.05D);
        level.playSound(null, center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D,
                SoundEvents.SPLASH_POTION_BREAK, SoundSource.PLAYERS, 0.7F, 1.3F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.mini_rain_cloud_used", watered), true);
        return true;
    }
}
