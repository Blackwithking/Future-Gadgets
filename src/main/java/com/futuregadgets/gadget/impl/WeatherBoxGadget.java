package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 天气箱：在面前放置一个天气箱方块，玩家再用天气卡片右键方块决定天气。
 * MC 天气按维度全局结算，与原著“附近天气”的差异见 tooltip。
 */
public final class WeatherBoxGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.WEATHER_BOX;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = player.serverLevel();
        BlockPos target = placementTarget(player, level);
        if (target == null) {
            ctx.feedback("message.futuregadgets.weather_box_no_space", false);
            return false;
        }
        if (!ctx.spendEnergy()) {
            return false;
        }

        level.setBlockAndUpdate(target, ModBlocks.WEATHER_BOX_BLOCK.get().defaultBlockState());
        level.sendParticles(ParticleTypes.CLOUD,
                target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D,
                12, 0.4D, 0.4D, 0.4D, 0.02D);
        level.playSound(null, target, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.weather_box_placed"), true);
        return true;
    }

    /** 视线命中的方块面优先，否则放在玩家正前方 2 格（可向上让 1 格）。 */
    private static BlockPos placementTarget(ServerPlayer player, ServerLevel level) {
        HitResult hit = player.pick(6.0D, 0.0F, false);
        if (hit instanceof BlockHitResult blockHit) {
            BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
            if (level.getBlockState(pos).canBeReplaced()) {
                return pos;
            }
        }
        BlockPos front = player.blockPosition().relative(player.getDirection(), 2);
        for (int dy = 0; dy <= 1; dy++) {
            BlockPos candidate = front.above(dy);
            if (level.getBlockState(candidate).canBeReplaced()) {
                return candidate;
            }
        }
        return null;
    }
}
