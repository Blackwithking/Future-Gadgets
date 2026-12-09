package com.futuregadgets.block;

import com.futuregadgets.block.entity.FaucetBlockEntity;
import com.futuregadgets.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.registries.ForgeRegistries;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 万能水龙头方块：空手右键循环选择流体（含整合包注册的所有可放置流体），
 * 潜行右键从出水口方向放出一格该流体；手持任意流体桶右键可直接选定该流体。
 */
public final class FaucetBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public FaucetBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FaucetBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        Direction facing = face.getAxis().isHorizontal()
                ? face
                : context.getHorizontalDirection();
        return this.defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof FaucetBlockEntity faucet)
                || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);
        FluidStack contained = FluidUtil.getFluidContained(held).orElse(FluidStack.EMPTY);
        if (!contained.isEmpty()) {
            Fluid fluid = contained.getFluid();
            faucet.setFluid(fluid);
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.faucet_fluid_set",
                            fluid.getFluidType().getDescription()), true);
            return InteractionResult.SUCCESS;
        }

        if (player.isShiftKeyDown()) {
            return pour(serverLevel, pos, state, faucet, player);
        }

        Fluid next = nextFluid(faucet.getFluid());
        faucet.setFluid(next);
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.faucet_fluid",
                        next.getFluidType().getDescription()), true);
        serverLevel.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5F, 1.4F);
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult pour(ServerLevel level, BlockPos pos, BlockState state,
                                          FaucetBlockEntity faucet, Player player) {
        Fluid fluid = faucet.getFluid();
        BlockPos target = pos.relative(state.getValue(FACING));
        if (!level.getBlockState(target).canBeReplaced()) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.faucet_no_space"), true);
            return InteractionResult.FAIL;
        }
        BlockState fluidState = fluid.defaultFluidState().createLegacyBlock();
        if (fluidState.isAir()) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.faucet_no_fluid"), true);
            return InteractionResult.FAIL;
        }

        level.setBlockAndUpdate(target, fluidState);
        level.sendParticles(ParticleTypes.SPLASH,
                target.getX() + 0.5D, target.getY() + 0.8D, target.getZ() + 0.5D,
                12, 0.3D, 0.2D, 0.3D, 0.02D);
        level.playSound(null, target, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.1F);
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.faucet_poured",
                        fluid.getFluidType().getDescription()), true);
        return InteractionResult.SUCCESS;
    }

    /** 在 Forge 流体注册表里循环到下一个有可放置源方块的流体。 */
    private static Fluid nextFluid(Fluid current) {
        List<Fluid> fluids = new ArrayList<>(ForgeRegistries.FLUIDS.getValues());
        int start = Math.max(0, fluids.indexOf(current));
        for (int i = 1; i <= fluids.size(); i++) {
            Fluid candidate = fluids.get((start + i) % fluids.size());
            if (isPlaceable(candidate)) {
                return candidate;
            }
        }
        return Fluids.WATER;
    }

    private static boolean isPlaceable(Fluid fluid) {
        if (fluid == Fluids.EMPTY) {
            return false;
        }
        try {
            FluidState state = fluid.defaultFluidState();
            return fluid.isSource(state) && !state.createLegacyBlock().isAir();
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(ModBlocks.FAUCET_BLOCK.get()));
    }
}
