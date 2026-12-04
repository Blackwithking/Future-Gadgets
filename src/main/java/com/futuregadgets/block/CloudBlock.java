package com.futuregadgets.block;

import com.futuregadgets.pocket.PocketHelper;
import com.futuregadgets.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;
import java.util.List;

public class CloudBlock extends Block {
    public static final int LIFETIME_TICKS = 400;
    public static final int DARK_TICKS = 5;
    public static final BooleanProperty DARK = BooleanProperty.create("dark");

    public CloudBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(DARK, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DARK);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, LIFETIME_TICKS);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (state.getValue(DARK)) {
            return held.is(ModItems.FUTURE_BATTERY.get())
                    ? InteractionResult.FAIL
                    : InteractionResult.PASS;
        }
        if (!held.is(ModItems.FUTURE_BATTERY.get())) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        BlockPos target = findLightningTarget(serverLevel, pos);
        if (target == null) {
            if (player instanceof ServerPlayer serverPlayer) {
                PocketHelper.feedback(serverPlayer, "message.futuregadgets.cloud_maker_no_target", false);
            }
            return InteractionResult.FAIL;
        }
        if (!player.isCreative()) {
            held.shrink(1);
        }
        level.setBlock(pos, state.setValue(DARK, true), 3);
        // onPlace 已经为该位置调度过寿命 tick（400 tick），而 LevelChunkTicks 按
        // (pos, type) 去重：再调度 5 tick 的劈雷 tick 会被直接丢弃，导致只响雷声不劈雷。
        // 先用 clearArea 取消已有的寿命 tick，再调度 DARK_TICKS，保证充能后必定落雷。
        serverLevel.getBlockTicks().clearArea(new net.minecraft.world.level.levelgen.structure.BoundingBox(pos));
        level.scheduleTick(pos, this, DARK_TICKS);
        level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.7F, 1.3F);
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D,
                20, 0.35D, 0.15D, 0.35D, 0.02D);
        if (player instanceof ServerPlayer serverPlayer) {
            PocketHelper.feedback(serverPlayer, "message.futuregadgets.cloud_maker_charged", true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(DARK)) {
            strikeLightning(level, pos);
            removeConnectedClouds(level, pos);
            return;
        }
        level.removeBlock(pos, false);
        level.sendParticles(ParticleTypes.CLOUD,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                8, 0.35D, 0.25D, 0.35D, 0.02D);
    }

    @Nullable
    private static BlockPos findLightningTarget(ServerLevel level, BlockPos cloudPos) {
        for (int y = cloudPos.getY() - 1; y >= level.getMinBuildHeight(); y--) {
            BlockPos candidate = new BlockPos(cloudPos.getX(), y, cloudPos.getZ());
            BlockState state = level.getBlockState(candidate);
            if (state.isAir() || state.getBlock() instanceof CloudBlock
                    || !state.getFluidState().isEmpty()) {
                continue;
            }
            return candidate;
        }
        return null;
    }

    private static void strikeLightning(ServerLevel level, BlockPos cloudPos) {
        BlockPos target = findLightningTarget(level, cloudPos);
        if (target == null) {
            return;
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            // 一次且只一次：直接在云块 x/z 正下方的第一个方块上落雷。
            bolt.moveTo(target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(ParticleTypes.EXPLOSION,
                target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D,
                2, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private static void removeConnectedClouds(ServerLevel level, BlockPos start) {
        java.util.Set<BlockPos> visited = new java.util.HashSet<>();
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty() && visited.size() < 128) {
            BlockPos pos = queue.poll();
            if (!visited.add(pos) || !(level.getBlockState(pos).getBlock() instanceof CloudBlock)) {
                continue;
            }
            level.removeBlock(pos, false);
            level.sendParticles(ParticleTypes.CLOUD,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    4, 0.3D, 0.2D, 0.3D, 0.02D);
            queue.add(pos.above());
            queue.add(pos.below());
            queue.add(pos.north());
            queue.add(pos.south());
            queue.add(pos.east());
            queue.add(pos.west());
        }
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        // 云朵是软的：落到上面不摔伤。
        entity.resetFallDistance();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.getDeltaMovement().y < -0.4D) {
            entity.resetFallDistance();
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of();
    }

    public static int countPlaceable(ServerLevel level, BlockPos center) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(center.offset(dx, 0, dz)).canBeReplaced()) {
                    count++;
                }
            }
        }
        return count;
    }

    public static int placePlatform(ServerLevel level, BlockPos center) {
        int placed = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                if (!level.getBlockState(pos).canBeReplaced()) {
                    continue;
                }
                level.setBlock(pos, com.futuregadgets.registry.ModBlocks.CLOUD.get().defaultBlockState(), 3);
                level.sendParticles(ParticleTypes.CLOUD,
                        pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D,
                        5, 0.4D, 0.05D, 0.4D, 0.01D);
                placed++;
            }
        }
        return placed;
    }
}
