package com.futuregadgets.pocket;

import com.futuregadgets.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Time Cloth acceleration is deliberately allowlisted. Unknown block entities
 * are never ticked, and configured work is spread across server ticks.
 */
public final class TimeClothManager {
    private static final Map<UUID, Job> JOBS = new HashMap<>();

    private TimeClothManager() {
    }

    public static boolean canAccelerate(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (isAllowedCrop(state)) {
            return true;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof AbstractFurnaceBlockEntity furnace
                && isAllowedFurnace(furnace.getType());
    }

    public static boolean hasActiveJob(ServerPlayer player) {
        return JOBS.containsKey(player.getUUID());
    }

    public static boolean start(ServerPlayer player, ServerLevel level, BlockPos pos, int totalSteps) {
        if (totalSteps <= 0 || hasActiveJob(player) || !canAccelerate(level, pos)) {
            return false;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }

        Job job = new Job(player.getUUID(), level.dimension(), pos.immutable(), totalSteps);
        JOBS.put(job.playerId, job);
        schedule(server, job);
        return true;
    }

    public static void clear(UUID playerId) {
        JOBS.remove(playerId);
    }

    public static void clearAll() {
        JOBS.clear();
    }

    private static void schedule(MinecraftServer server, Job job) {
        server.tell(new TickTask(1, () -> tick(server, job)));
    }

    private static void tick(MinecraftServer server, Job job) {
        if (JOBS.get(job.playerId) != job) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(job.playerId);
        ServerLevel level = server.getLevel(job.dimension);
        if (player == null || level == null || !level.hasChunkAt(job.pos)) {
            JOBS.remove(job.playerId);
            return;
        }

        int batch = Math.min(job.remaining, Math.max(1, Config.timeClothStepsPerTick));
        for (int i = 0; i < batch; i++) {
            if (!accelerateOne(level, job.pos)) {
                JOBS.remove(job.playerId);
                return;
            }
        }

        job.remaining -= batch;
        if (job.remaining > 0) {
            schedule(server, job);
        } else {
            JOBS.remove(job.playerId);
        }
    }

    private static boolean accelerateOne(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (isAllowedCrop(state)) {
            state.randomTick(level, pos, level.random);
            return true;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof AbstractFurnaceBlockEntity furnace
                && isAllowedFurnace(furnace.getType())) {
            AbstractFurnaceBlockEntity.serverTick(level, pos, state, furnace);
            return true;
        }
        return false;
    }

    private static boolean isAllowedCrop(BlockState state) {
        return state.is(Blocks.WHEAT)
                || state.is(Blocks.CARROTS)
                || state.is(Blocks.POTATOES)
                || state.is(Blocks.BEETROOTS);
    }

    private static boolean isAllowedFurnace(BlockEntityType<?> type) {
        return type == BlockEntityType.FURNACE
                || type == BlockEntityType.BLAST_FURNACE
                || type == BlockEntityType.SMOKER;
    }

    private static final class Job {
        private final UUID playerId;
        private final ResourceKey<Level> dimension;
        private final BlockPos pos;
        private int remaining;

        private Job(UUID playerId, ResourceKey<Level> dimension, BlockPos pos, int remaining) {
            this.playerId = playerId;
            this.dimension = dimension;
            this.pos = pos;
            this.remaining = remaining;
        }
    }
}
