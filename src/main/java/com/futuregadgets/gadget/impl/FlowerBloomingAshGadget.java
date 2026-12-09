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
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * 开花粉：撒出后让附近草地/泥土上长出花，枯灌木直接变成花。
 * 只生成花，不生成草、不催熟作物。优先使用当前生物群系的花卉 feature，
 * 因此整合包通过群系或花标签注册的花也能长出来；找不到时退回原版花列表。
 */
public final class FlowerBloomingAshGadget implements Gadget {
    private static final int MAX_FLOWERS = 32;
    private static final List<Block> VANILLA_FLOWERS = List.of(
            Blocks.DANDELION, Blocks.POPPY, Blocks.CORNFLOWER,
            Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY);

    @Override
    public GadgetType type() {
        return GadgetType.FLOWER_BLOOMING_ASH;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = player.serverLevel();
        HitResult hit = player.pick(8.0D, 0.0F, false);
        BlockPos center = hit instanceof BlockHitResult blockHit
                ? blockHit.getBlockPos()
                : player.blockPosition();

        List<BlockPos> spots = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-4, -2, -4), center.offset(4, 2, 4))) {
            BlockState ground = level.getBlockState(pos);
            if (ground.is(Blocks.DEAD_BUSH)) {
                spots.add(pos.immutable());
                continue;
            }
            if ((ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.DIRT))
                    && level.getBlockState(pos.above()).isAir()) {
                spots.add(pos.above().immutable());
            }
        }
        if (spots.isEmpty()) {
            ctx.feedback("message.futuregadgets.flower_blooming_ash_fail", false);
            return false;
        }

        if (!ctx.spendEnergy()) {
            return false;
        }

        int placed = 0;
        for (BlockPos spot : spots) {
            if (placed >= MAX_FLOWERS) {
                break;
            }
            if (placeFlower(level, spot)) {
                placed++;
            }
        }

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                center.getX() + 0.5D, center.getY() + 0.8D, center.getZ() + 0.5D,
                28, 2.0D, 1.2D, 2.0D, 0.01D);
        level.playSound(null, center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D,
                SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 0.9F, 1.1F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.flower_blooming_ash_used", placed), true);
        return placed > 0;
    }

    /** 优先用群系花卉 feature 生成；失败再用花标签里的方块（含模组花）。 */
    private static boolean placeFlower(ServerLevel level, BlockPos pos) {
        List<ConfiguredFeature<?, ?>> flowerFeatures =
                level.getBiome(pos).value().getGenerationSettings().getFlowerFeatures();
        if (!flowerFeatures.isEmpty()) {
            ConfiguredFeature<?, ?> feature = flowerFeatures.get(level.random.nextInt(flowerFeatures.size()));
            try {
                if (feature.config() instanceof RandomPatchConfiguration patch
                        && patch.feature().value().place(level, level.getChunkSource().getGenerator(),
                        level.random, pos)) {
                    return true;
                }
            } catch (RuntimeException ignored) {
                // 某些模组花卉 feature 依赖世界生成上下文；失败时回退到花标签列表。
            }
        }
        return placeTaggedFlower(level, pos);
    }

    private static boolean placeTaggedFlower(ServerLevel level, BlockPos pos) {
        List<Block> candidates = new ArrayList<>();
        for (Block block : ForgeRegistries.BLOCKS.getValues()) {
            BlockState state = block.defaultBlockState();
            if (state.is(BlockTags.FLOWERS) && !state.is(BlockTags.TALL_FLOWERS)) {
                candidates.add(block);
            }
        }
        if (candidates.isEmpty()) {
            candidates.addAll(VANILLA_FLOWERS);
        }
        for (int attempt = 0; attempt < 6; attempt++) {
            Block block = candidates.get(level.random.nextInt(candidates.size()));
            BlockState state = block.defaultBlockState();
            if (state.canSurvive(level, pos)) {
                level.setBlockAndUpdate(pos, state);
                return true;
            }
        }
        return false;
    }
}
