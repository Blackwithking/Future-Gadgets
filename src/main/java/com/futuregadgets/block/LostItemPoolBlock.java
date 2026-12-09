package com.futuregadgets.block;

import com.futuregadgets.registry.ModBlocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

/**
 * 失物钓池：失物钓竿只能对着这个方块使用，收集钓池周围 64 格内的掉落物。
 * 方块本身只是标记物，没有 tick 逻辑。
 */
public final class LostItemPoolBlock extends Block {
    public LostItemPoolBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(ModBlocks.LOST_ITEM_POOL.get()));
    }
}
