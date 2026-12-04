package com.futuregadgets.pocket;

import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.TrackingUpdatePacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TrackingManager {
    private static final int DURATION_TICKS = 1200;
    private static final Map<UUID, Target> TARGETS = new HashMap<>();

    private record Target(UUID targetId, long expiresAt) {
    }

    private TrackingManager() {
    }

    public static boolean mark(ServerPlayer player, LivingEntity target, long now) {
        if (target == player || !target.isAlive()) {
            PocketHelper.feedback(player, "message.futuregadgets.tracking_badge_fail", false);
            return false;
        }
        TARGETS.put(player.getUUID(), new Target(target.getUUID(), now + DURATION_TICKS));
        sendUpdate(player, now);
        player.serverLevel().sendParticles(player, ParticleTypes.GLOW, true,
                target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                12, 0.35D, 0.45D, 0.35D, 0.01D);
        PocketHelper.feedback(player, "message.futuregadgets.tracking_badge_marked", true);
        return true;
    }

    public static void tick(ServerPlayer player, long now) {
        Target target = TARGETS.get(player.getUUID());
        if (target == null) {
            return;
        }
        if (now >= target.expiresAt()) {
            clear(player);
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        Entity entity = findTarget(player, target.targetId());
        if (entity == null || !entity.isAlive()) {
            clear(player);
            return;
        }
        sendUpdate(player, now);
        if (entity.level() == player.level()) {
            player.serverLevel().sendParticles(player, ParticleTypes.GLOW,
                    true, entity.getX(), entity.getY() + entity.getBbHeight() * 0.6D, entity.getZ(),
                    3, 0.25D, 0.35D, 0.25D, 0.01D);
        }
    }

    private static void sendUpdate(ServerPlayer player, long now) {
        Target target = TARGETS.get(player.getUUID());
        if (target == null) {
            ModNetwork.sendToPlayer(player, TrackingUpdatePacket.clear());
            return;
        }
        Entity entity = findTarget(player, target.targetId());
        if (entity == null) {
            TARGETS.remove(player.getUUID());
            ModNetwork.sendToPlayer(player, TrackingUpdatePacket.clear());
            return;
        }
        boolean sameDimension = entity.level() == player.level();
        double distance = sameDimension
                ? player.position().distanceTo(entity.position())
                : -1.0D;
        ModNetwork.sendToPlayer(player, new TrackingUpdatePacket(
                true,
                entity.getName().getString(),
                entity.level().dimension().location().toString(),
                entity.getBlockX(),
                entity.getBlockY(),
                entity.getBlockZ(),
                distance,
                sameDimension,
                Math.max(0L, target.expiresAt() - now)
        ));
    }

    private static Entity findTarget(ServerPlayer player, UUID targetId) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return null;
        }
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(targetId);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }

    public static void clear(ServerPlayer player) {
        TARGETS.remove(player.getUUID());
        ModNetwork.sendToPlayer(player, TrackingUpdatePacket.clear());
    }

    public static void clear(UUID playerId) {
        TARGETS.remove(playerId);
    }

    public static void clearAll() {
        TARGETS.clear();
    }
}
