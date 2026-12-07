package com.futuregadgets.gadget;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 道具目标查找工具：从 GadgetUseHandler 抽出的纯静态目标筛选逻辑。
 */
public final class GadgetTargeting {
    private GadgetTargeting() {
    }

    public static List<Mob> findFeedTargets(ServerPlayer player, double range) {
        return player.serverLevel().getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(range),
                mob -> mob.isAlive() && (mob instanceof Animal || mob instanceof Enemy));
    }

    public static ItemEntity findItemEntity(ServerPlayer player, double range) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(range),
                item -> item.isAlive() && !item.getItem().isEmpty());

        ItemEntity best = null;
        double bestScore = -1.0D;
        for (ItemEntity item : items) {
            Vec3 to = item.position().add(0.0D, 0.2D, 0.0D).subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > range) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < 0.2D) {
                continue;
            }
            double score = dot - distance * 0.01D;
            if (score > bestScore) {
                bestScore = score;
                best = item;
            }
        }
        return best;
    }

    public static LivingEntity findTrackedTarget(ServerPlayer player, double range) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range),
                entity -> entity != player && entity.isAlive() && player.hasLineOfSight(entity));

        LivingEntity best = null;
        double bestScore = -1.0D;
        for (LivingEntity entity : entities) {
            Vec3 center = entity.getBoundingBox().getCenter();
            Vec3 to = center.subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > range) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < 0.75D) {
                continue;
            }
            double score = dot - distance * 0.005D;
            if (score > bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    public static LivingEntity findLivingTarget(ServerPlayer player, double range, double minDot) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range),
                entity -> entity != player && entity.isAlive() && !(entity instanceof Player));

        LivingEntity best = null;
        double bestScore = -1.0D;
        for (LivingEntity entity : entities) {
            Vec3 center = entity.getBoundingBox().getCenter();
            Vec3 to = center.subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > range) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < minDot) {
                continue;
            }
            double score = dot - distance * 0.01D;
            if (score > bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    public static AgeableMob findBabyAnimal(ServerPlayer player, double range) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<AgeableMob> babies = level.getEntitiesOfClass(AgeableMob.class,
                player.getBoundingBox().inflate(range),
                baby -> baby.isBaby() && baby.isAlive());

        AgeableMob best = null;
        double bestScore = -1.0D;
        for (AgeableMob baby : babies) {
            Vec3 center = baby.getBoundingBox().getCenter();
            Vec3 to = center.subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > range) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < 0.45D) {
                continue;
            }
            double score = dot - distance * 0.01D;
            if (score > bestScore) {
                bestScore = score;
                best = baby;
            }
        }
        return best;
    }
}
