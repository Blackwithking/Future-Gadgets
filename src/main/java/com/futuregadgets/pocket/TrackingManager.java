package com.futuregadgets.pocket;

import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.RadarDataPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TrackingManager {
    private static final int DURATION_TICKS = 1200;
    private static final int MAX_TARGETS = 8;
    private static final Map<UUID, LinkedHashMap<UUID, Target>> TARGETS = new LinkedHashMap<>();

    private record Target(UUID entityId, int style, long expiresAt) {
    }

    private TrackingManager() {
    }

    public static int mark(ServerPlayer player, LivingEntity target, long now) {
        if (target == player || !target.isAlive()) {
            return -1;
        }
        LinkedHashMap<UUID, Target> targets = TARGETS.computeIfAbsent(
                player.getUUID(), key -> new LinkedHashMap<>());
        Target existing = targets.remove(target.getUUID());
        int style = existing == null ? nextStyle(targets.values(), target) : existing.style();
        targets.put(target.getUUID(), new Target(target.getUUID(), style, now + DURATION_TICKS));
        while (targets.size() > MAX_TARGETS) {
            UUID oldest = targets.keySet().iterator().next();
            targets.remove(oldest);
        }
        player.serverLevel().sendParticles(player, ParticleTypes.GLOW, true,
                target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                12, 0.35D, 0.45D, 0.35D, 0.01D);
        return targets.size();
    }

    private static int nextStyle(Collection<Target> existing, LivingEntity target) {
        Set<Integer> used = new HashSet<>();
        for (Target value : existing) {
            used.add(value.style());
        }
        for (int style = 0; style < 6; style++) {
            if (!used.contains(style)) {
                return style;
            }
        }
        int hash = target.getType().toString().hashCode() * 31 + target.getUUID().hashCode();
        return Math.floorMod(hash, 6);
    }

    public static void tick(ServerPlayer player, long now) {
        LinkedHashMap<UUID, Target> targets = TARGETS.get(player.getUUID());
        if (targets == null || targets.isEmpty()) {
            return;
        }
        targets.entrySet().removeIf(entry ->
                now >= entry.getValue().expiresAt() || !isAlive(player, entry.getKey()));
        if (targets.isEmpty()) {
            TARGETS.remove(player.getUUID());
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        for (UUID targetId : targets.keySet()) {
            Entity entity = findEntity(player, targetId);
            if (entity != null && entity.level() == player.level()) {
                player.serverLevel().sendParticles(player, ParticleTypes.GLOW, true,
                        entity.getX(), entity.getY() + entity.getBbHeight() * 0.6D, entity.getZ(),
                        2, 0.2D, 0.3D, 0.2D, 0.01D);
            }
        }
    }

    public static List<RadarDataPacket.RadarTarget> getTargets(ServerPlayer player) {
        LinkedHashMap<UUID, Target> targets = TARGETS.get(player.getUUID());
        if (targets == null || targets.isEmpty()) {
            return List.of();
        }
        long now = player.serverLevel().getGameTime();
        List<RadarDataPacket.RadarTarget> result = new ArrayList<>();
        for (Map.Entry<UUID, Target> entry : targets.entrySet()) {
            Entity entity = findEntity(player, entry.getKey());
            if (entity == null || !entity.isAlive()) {
                continue;
            }
            Target target = entry.getValue();
            boolean sameDimension = entity.level() == player.level();
            double distance = sameDimension
                    ? player.position().distanceTo(entity.position())
                    : -1.0D;
            result.add(new RadarDataPacket.RadarTarget(
                    entity.getName().getString(),
                    entity.level().dimension().location().toString(),
                    entity.getBlockX(),
                    entity.getBlockY(),
                    entity.getBlockZ(),
                    target.style(),
                    distance,
                    sameDimension,
                    Math.max(0L, target.expiresAt() - now)
            ));
        }
        return result;
    }

    public static void sendRadarData(ServerPlayer player) {
        ModNetwork.sendToPlayer(player, new RadarDataPacket(getTargets(player)));
    }

    private static boolean isAlive(ServerPlayer player, UUID targetId) {
        Entity entity = findEntity(player, targetId);
        return entity != null && entity.isAlive();
    }

    private static Entity findEntity(ServerPlayer player, UUID targetId) {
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
    }

    public static void clear(UUID playerId) {
        TARGETS.remove(playerId);
    }

    public static void clearAll() {
        TARGETS.clear();
    }
}
