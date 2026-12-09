package com.futuregadgets.pocket;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 蹦床喷雾的弹性状态：
 * - 被直接喷到的活体按 UUID 记录弹性到期时间，落地事件里取消摔伤并弹起；
 * - 被喷到的地面/墙面生成一个临时弹跳区，站在其中的活体会被持续弹起。
 * 全部状态只存在服务端内存，服务器停止时清空。
 */
public final class TrampolineManager {
    private static final Map<UUID, Long> BOUNCING_UNTIL = new HashMap<>();
    private static final Map<UUID, Long> LAST_BOUNCE = new HashMap<>();
    private static final List<Zone> ZONES = new ArrayList<>();

    private TrampolineManager() {
    }

    private record Zone(ResourceKey<Level> dimension, Vec3 center, double radius, long until) {
    }

    public static void apply(Entity entity, long until) {
        BOUNCING_UNTIL.put(entity.getUUID(), until);
    }

    /** 在命中点生成一个半径 2 格的临时弹跳区。 */
    public static void addZone(ServerLevel level, Vec3 center, long until) {
        ZONES.add(new Zone(level.dimension(), center, 2.0D, until));
        drawRing(level, center, 2.0D);
    }

    public static boolean isBouncing(Entity entity, long now) {
        UUID uuid = entity.getUUID();
        Long until = BOUNCING_UNTIL.get(uuid);
        if (until == null) {
            return false;
        }
        if (now >= until) {
            BOUNCING_UNTIL.remove(uuid);
            return false;
        }
        return true;
    }

    /** 每 tick 结算弹跳区：站在区内或正在下落的活体被弹起，不造成摔落伤害。 */
    public static void tickZones(ServerLevel level) {
        if (ZONES.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        Iterator<Zone> iterator = ZONES.iterator();
        while (iterator.hasNext()) {
            Zone zone = iterator.next();
            if (now >= zone.until()) {
                iterator.remove();
                continue;
            }
            if (!zone.dimension().equals(level.dimension())) {
                continue;
            }
            // 少量粒子勾出弹跳区范围，让玩家看得到“喷过的地面”。
            if (now % 10L == 0L) {
                drawRing(level, zone.center(), zone.radius());
            }
            AABB area = new AABB(
                    zone.center().x - zone.radius(), zone.center().y - 2.0D, zone.center().z - zone.radius(),
                    zone.center().x + zone.radius(), zone.center().y + 2.0D, zone.center().z + zone.radius());
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                    e -> e.isAlive() && (e.onGround() || e.getDeltaMovement().y < -0.1D))) {
                Long last = LAST_BOUNCE.get(entity.getUUID());
                if (last != null && now - last < 8L) {
                    continue;
                }
                LAST_BOUNCE.put(entity.getUUID(), now);
                Vec3 motion = entity.getDeltaMovement();
                entity.setDeltaMovement(motion.x, Math.max(motion.y, 0.9D), motion.z);
                entity.setOnGround(false);
                entity.hurtMarked = true;
                level.sendParticles(ParticleTypes.CLOUD,
                        entity.getX(), entity.getY() + 0.1D, entity.getZ(),
                        6, 0.3D, 0.05D, 0.3D, 0.02D);
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                        SoundEvents.SLIME_BLOCK_FALL, SoundSource.PLAYERS, 0.6F, 1.4F);
            }
        }
    }

    public static void clearPlayer(UUID uuid) {
        BOUNCING_UNTIL.remove(uuid);
        LAST_BOUNCE.remove(uuid);
    }

    private static void drawRing(ServerLevel level, Vec3 center, double radius) {
        for (int i = 0; i < 16; i++) {
            double angle = Math.PI * 2.0D * i / 16.0D;
            level.sendParticles(ParticleTypes.CLOUD,
                    center.x + Math.cos(angle) * radius,
                    center.y + 0.1D,
                    center.z + Math.sin(angle) * radius,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    public static void clearAll() {
        BOUNCING_UNTIL.clear();
        LAST_BOUNCE.clear();
        ZONES.clear();
    }
}
