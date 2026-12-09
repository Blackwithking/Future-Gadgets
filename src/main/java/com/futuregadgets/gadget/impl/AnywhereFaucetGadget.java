package com.futuregadgets.gadget.impl;

import com.futuregadgets.block.FaucetBlock;
import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 万能水龙头：在面前放置一个水龙头方块。
 * 空手右键方块循环选择任意已注册流体，潜行右键放出一格；手持流体桶右键可直接选定该流体。
 */
public final class AnywhereFaucetGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.ANYWHERE_FAUCET;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = player.serverLevel();
        Placement placement = placement(player, level);
        if (placement == null) {
            ctx.feedback("message.futuregadgets.anywhere_faucet_fail", false);
            return false;
        }
        if (!ctx.spendEnergy()) {
            return false;
        }

        BlockState state = ModBlocks.FAUCET_BLOCK.get().defaultBlockState()
                .setValue(FaucetBlock.FACING, placement.facing());
        BlockPos target = placement.pos();
        level.setBlockAndUpdate(target, state);
        level.sendParticles(ParticleTypes.SPLASH,
                target.getX() + 0.5D, target.getY() + 0.9D, target.getZ() + 0.5D,
                10, 0.3D, 0.2D, 0.3D, 0.02D);
        level.playSound(null, target, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.1F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.faucet_placed"), true);
        return true;
    }

    private record Placement(BlockPos pos, Direction facing) {
    }

    private static Placement placement(ServerPlayer player, ServerLevel level) {
        HitResult hit = player.pick(6.0D, 0.0F, false);
        if (hit instanceof BlockHitResult blockHit) {
            BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
            if (level.getBlockState(pos).canBeReplaced()) {
                Direction face = blockHit.getDirection();
                // 贴墙时出水口朝墙外；放地面/天花板时朝玩家正前方。
                Direction facing = face.getAxis().isHorizontal() ? face : player.getDirection();
                return new Placement(pos, facing);
            }
        }
        BlockPos front = player.blockPosition().relative(player.getDirection(), 2);
        for (int dy = 0; dy <= 1; dy++) {
            BlockPos candidate = front.above(dy);
            if (level.getBlockState(candidate).canBeReplaced()) {
                return new Placement(candidate, player.getDirection());
            }
        }
        return null;
    }
}
