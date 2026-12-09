package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 取物皮包：心里想好物品再伸手进包，无论多远都能拿到。
 * MC 化：手持样品，从周围 64 格内已加载区块的容器里抽取同类物品，
 * 每次最多取出一组（64 个）；背包放不下就掉在脚边。
 */
public final class FetchingBagGadget implements Gadget {
    private static final double RANGE = 64.0D;
    private static final int MAX_ITEMS = 64;
    private static final int CHUNK_RADIUS = 5;

    @Override
    public GadgetType type() {
        return GadgetType.FETCHING_BAG;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ItemStack wanted = player.getMainHandItem();
        if (wanted.isEmpty()) {
            wanted = player.getOffhandItem();
        }
        if (wanted.isEmpty()) {
            ctx.feedback("message.futuregadgets.fetching_bag_no_sample", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        List<Found> found = new ArrayList<>();
        for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
            for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(
                        player.chunkPosition().x + dx, player.chunkPosition().z + dz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof Container container)) {
                        continue;
                    }
                    BlockPos pos = blockEntity.getBlockPos();
                    if (player.position().distanceToSqr(Vec3.atCenterOf(pos)) > RANGE * RANGE) {
                        continue;
                    }
                    for (int slot = 0; slot < container.getContainerSize(); slot++) {
                        ItemStack stack = container.getItem(slot);
                        if (!stack.isEmpty() && ItemStack.isSameItemSameTags(stack, wanted)) {
                            found.add(new Found(container, slot, pos.immutable()));
                        }
                    }
                }
            }
        }

        if (found.isEmpty()) {
            ctx.feedback("message.futuregadgets.fetching_bag_fail", false);
            return false;
        }

        if (!ctx.spendEnergy()) {
            return false;
        }

        int remaining = MAX_ITEMS;
        int pulled = 0;
        for (Found entry : found) {
            if (remaining <= 0) {
                break;
            }
            ItemStack stack = entry.container().getItem(entry.slot());
            if (stack.isEmpty() || !ItemStack.isSameItemSameTags(stack, wanted)) {
                continue;
            }
            int take = Math.min(remaining, stack.getCount());
            ItemStack moving = stack.copy();
            moving.setCount(take);
            player.getInventory().add(moving);
            if (!moving.isEmpty()) {
                // 背包放不下就掉在脚边，仍然算从容器里取出来了。
                player.drop(moving.copy(), false);
            }

            int left = stack.getCount() - take;
            if (left <= 0) {
                entry.container().setItem(entry.slot(), ItemStack.EMPTY);
            } else {
                ItemStack remainder = stack.copy();
                remainder.setCount(left);
                entry.container().setItem(entry.slot(), remainder);
            }
            entry.container().setChanged();
            pulled += take;
            remaining -= take;

            level.sendParticles(ParticleTypes.PORTAL,
                    entry.pos().getX() + 0.5D, entry.pos().getY() + 0.8D, entry.pos().getZ() + 0.5D,
                    6, 0.3D, 0.3D, 0.3D, 0.05D);
        }

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                12, 0.4D, 0.4D, 0.4D, 0.01D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.25F);
        ctx.setCooldown();
        player.displayClientMessage(
                net.minecraft.network.chat.Component.translatable(
                        "message.futuregadgets.fetching_bag_used_count", pulled), true);
        return pulled > 0;
    }

    private record Found(Container container, int slot, BlockPos pos) {
    }
}
