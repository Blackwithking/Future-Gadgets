package com.futuregadgets.pocket;

import com.futuregadgets.gadget.GadgetConfig;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.PlayerGadgetStatePacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class BarrierManager {
    /**
     * 壁垒判定球半径。排斥、伤害拦截与客户端渲染共用同一组常量，
     * 保证玩家看到的球壳就是实际防护范围。
     */
    public static final double RADIUS = 2.5D;
    /** 判定球球心相对玩家脚底的高度，与渲染球心一致，让壳对称笼罩全身。 */
    public static final double CENTER_Y_OFFSET = 1.0D;
    private static final int ENERGY_PER_TICK = 2;
    private static final int MAX_BREAKS_PER_TICK = 8;

    private static final Map<UUID, BarrierFilter> FILTERS = new HashMap<>();
    private static final Set<UUID> ACTIVE = new HashSet<>();

    private BarrierManager() {
    }

    public static BarrierFilter getFilter(ServerPlayer player) {
        return FILTERS.getOrDefault(player.getUUID(), BarrierFilter.defaults());
    }

    public static void setFilter(ServerPlayer player, BarrierFilter filter) {
        FILTERS.put(player.getUUID(), filter);
    }

    public static boolean isActive(ServerPlayer player) {
        return ACTIVE.contains(player.getUUID());
    }

    public static boolean toggle(ServerPlayer player, PocketData data) {
        if (ACTIVE.remove(player.getUUID())) {
            broadcastState(player, false);
            PocketHelper.feedback(player, "message.futuregadgets.barrier_off", true);
            return true;
        }

        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetConfig.resolvedEnergy(GadgetType.BARRIER_BALL))) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        if (!creative) {
            data.setSelected(GadgetType.BARRIER_BALL);
            PocketHelper.save(player, data);
            PocketHelper.sync(player);
        }
        ACTIVE.add(player.getUUID());
        broadcastState(player, true);
        PocketHelper.feedback(player, "message.futuregadgets.barrier_on", true);
        return true;
    }

    public static void tick(ServerPlayer player) {
        if (!ACTIVE.contains(player.getUUID())) {
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            deactivate(player, "message.futuregadgets.barrier_off", false);
            return;
        }

        PocketData data = PocketHelper.getData(player);
        if (data == null) {
            deactivate(player, "message.futuregadgets.no_pocket", false);
            return;
        }

        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative) {
            if (!data.spendEnergy(ENERGY_PER_TICK)) {
                deactivate(player, "message.futuregadgets.barrier_empty", false);
                return;
            }
            // Persist every tick's drain before the next getData() reloads NBT.
            PocketHelper.save(player, data);
            if (player.tickCount % 20 == 0) {
                PocketHelper.sync(player);
            }
        }

        BarrierFilter filter = getFilter(player);
        repelEntities(player, filter);
        if (filter.breakBlocks()) {
            breakBlocks(player);
        }
    }

    private static void deactivate(ServerPlayer player, String messageKey, boolean success) {
        if (ACTIVE.remove(player.getUUID())) {
            broadcastState(player, false);
            PocketHelper.feedback(player, messageKey, success);
        }
    }

    /**
     * 壁垒球状态按视野广播：开着盾的玩家周围的每个人（以及他自己）都要知道，
     * 这样其他客户端才能渲染球壳，玩家被力场弹开时也不会面对一堵看不见的墙。
     */
    private static void broadcastState(ServerPlayer player, boolean active) {
        ModNetwork.sendToTrackingAndSelf(player,
                new PlayerGadgetStatePacket(player.getUUID(), GadgetType.BARRIER_BALL.id(), active));
    }

    private static void repelEntities(ServerPlayer player, BarrierFilter filter) {
        ServerLevel level = player.serverLevel();
        List<Entity> entities = level.getEntities(player, player.getBoundingBox().inflate(RADIUS),
                entity -> entity != player
                        && entity.isAlive()
                        && !entity.isSpectator()
                        && filter.shouldRepel(entity, player));

        Vec3 center = player.position().add(0.0D, CENTER_Y_OFFSET, 0.0D);
        for (Entity entity : entities) {
            // 判定球与渲染球壳同球心（脚底上方 CENTER_Y_OFFSET），实体的位置距离球心超过半径才算出壳。
            double distance = entity.position().distanceTo(center);
            if (distance >= RADIUS) {
                continue;
            }

            Vec3 direction = entity.position().subtract(player.position());
            if (direction.lengthSqr() < 1.0E-6D) {
                direction = player.getLookAngle();
            }
            Vec3 horizontal = new Vec3(direction.x, 0.0D, direction.z);
            if (horizontal.lengthSqr() < 1.0E-6D) {
                horizontal = new Vec3(1.0D, 0.0D, 0.0D);
            }
            horizontal = horizontal.normalize();

            double targetX = player.getX() + horizontal.x * RADIUS;
            double targetZ = player.getZ() + horizontal.z * RADIUS;
            entity.setPos(targetX, entity.getY(), targetZ);
            if (entity instanceof Projectile) {
                entity.setDeltaMovement(horizontal.x * 0.8D, 0.1D, horizontal.z * 0.8D);
            } else {
                entity.setDeltaMovement(horizontal.x * 0.6D, entity.getDeltaMovement().y, horizontal.z * 0.6D);
            }
            entity.hurtMarked = true;

            if (entity instanceof ServerPlayer other) {
                other.connection.teleport(targetX, other.getY(), targetZ, other.getYRot(), other.getXRot());
            }
        }
    }

    private static void breakBlocks(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        List<BlockPos> candidates = new ArrayList<>();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (distance < 1.5D || distance > 3.4D) {
                        continue;
                    }
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (pos.equals(center.below()) || pos.equals(center) || pos.equals(center.above())) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || !state.getFluidState().isEmpty()) {
                        continue;
                    }
                    if (state.getDestroySpeed(level, pos) < 0.0F) {
                        continue;
                    }
                    candidates.add(pos);
                }
            }
        }

        candidates.sort(Comparator.comparingDouble(pos -> pos.distSqr(center)));
        int broken = 0;
        for (BlockPos pos : candidates) {
            if (broken >= MAX_BREAKS_PER_TICK) {
                break;
            }
            if (level.destroyBlock(pos, true, player)) {
                broken++;
            }
        }
        if (broken > 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.35F, 1.6F);
        }
    }

    public static void clear(UUID uuid) {
        ACTIVE.remove(uuid);
        FILTERS.remove(uuid);
    }

    public static void clearAll() {
        ACTIVE.clear();
        FILTERS.clear();
    }
}
