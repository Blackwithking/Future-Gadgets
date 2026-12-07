package com.futuregadgets.gadget.impl;

import com.futuregadgets.block.CloudBlock;
import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 云朵制造机:在近处生成 3x3 可站立云朵平台,20 秒后消散。
 * 迁移自 {@code GadgetUseHandler.cloudMaker}。
 */
public final class CloudMakerGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.CLOUD_MAKER;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerLevel level = ctx.player().serverLevel();
        HitResult hit = ctx.player().pick(5.0D, 1.0F, false);
        BlockPos center;
        if (hit instanceof BlockHitResult blockHit) {
            center = blockHit.getBlockPos().relative(blockHit.getDirection());
        } else {
            center = ctx.player().blockPosition().relative(ctx.player().getDirection(), 1);
        }

        if (CloudBlock.countPlaceable(level, center) <= 0) {
            ctx.feedback("message.futuregadgets.cloud_maker_no_space", false);
            return false;
        }

        if (!ctx.spendEnergy(ctx.type().energyCost())) {
            return false;
        }

        int placed = CloudBlock.placePlatform(level, center);
        if (placed <= 0) {
            ctx.feedback("message.futuregadgets.cloud_maker_no_space", false);
            return false;
        }
        level.playSound(null, center, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.9F, 1.25F);
        ctx.setCooldown();
        ctx.player().displayClientMessage(
                Component.translatable("message.futuregadgets.cloud_maker_used", placed), true);
        return true;
    }
}
