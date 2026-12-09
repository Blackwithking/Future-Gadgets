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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

/**
 * 失物钓竿：只能在失物钓池旁使用；把钓池周围 64 格内的掉落物收进背包。
 * 对着钓池使用（视线 8 格内），否则会提示需要钓池。
 */
public final class LostItemRodGadget implements Gadget {
    private static final double POOL_REACH = 8.0D;
    private static final double COLLECT_RADIUS = 64.0D;

    @Override
    public GadgetType type() {
        return GadgetType.LOST_ITEM_ROD;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = player.serverLevel();
        BlockPos pool = findPool(player, level);
        if (pool == null) {
            ctx.feedback("message.futuregadgets.lost_item_rod_no_pool", false);
            return false;
        }

        AABB area = new AABB(pool.getX(), pool.getY(), pool.getZ(),
                pool.getX() + 1.0D, pool.getY() + 1.0D, pool.getZ() + 1.0D)
                .inflate(COLLECT_RADIUS);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, area,
                item -> item.isAlive() && !item.getItem().isEmpty());

        if (items.isEmpty()) {
            ctx.feedback("message.futuregadgets.lost_item_rod_fail", false);
            return false;
        }

        if (!ctx.spendEnergy()) {
            return false;
        }

        int collected = 0;
        for (ItemEntity item : items) {
            ItemStack stack = item.getItem().copy();
            int count = stack.getCount();
            player.getInventory().add(stack);
            if (!stack.isEmpty()) {
                player.drop(stack.copy(), false);
            }
            item.discard();
            collected += count;
        }

        level.sendParticles(ParticleTypes.SPLASH,
                pool.getX() + 0.5D, pool.getY() + 0.8D, pool.getZ() + 0.5D,
                18, 0.5D, 0.3D, 0.5D, 0.02D);
        level.playSound(null, pool, SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.9F, 1.2F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.lost_item_rod_collected", collected), true);
        return collected > 0;
    }

    private static BlockPos findPool(ServerPlayer player, ServerLevel level) {
        HitResult hit = player.pick(POOL_REACH, 0.0F, false);
        if (hit instanceof BlockHitResult blockHit
                && level.getBlockState(blockHit.getBlockPos()).is(ModBlocks.LOST_ITEM_POOL.get())) {
            return blockHit.getBlockPos();
        }
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-8, -4, -8), center.offset(8, 4, 8))) {
            if (level.getBlockState(pos).is(ModBlocks.LOST_ITEM_POOL.get())) {
                return pos.immutable();
            }
        }
        return null;
    }
}
