package com.futuregadgets.pocket;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CharmedMobs {
    private static final Map<UUID, UUID> OWNER_BY_MOB = new HashMap<>();

    private CharmedMobs() {
    }

    public static void charm(Mob mob, ServerPlayer owner) {
        OWNER_BY_MOB.put(mob.getUUID(), owner.getUUID());
        mob.setPersistenceRequired();
        mob.setTarget(null);
        mob.setLastHurtByMob(null);
    }

    public static boolean isCharmed(Entity entity) {
        return entity instanceof Mob mob && OWNER_BY_MOB.containsKey(mob.getUUID());
    }

    public static boolean isCharmedBy(Entity entity, Player player) {
        return entity instanceof Mob mob
                && player.getUUID().equals(OWNER_BY_MOB.get(mob.getUUID()));
    }

    public static void tick(ServerPlayer owner) {
        Iterator<Map.Entry<UUID, UUID>> iterator = OWNER_BY_MOB.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, UUID> entry = iterator.next();
            if (!entry.getValue().equals(owner.getUUID())) {
                continue;
            }

            Entity entity = owner.serverLevel().getEntity(entry.getKey());
            if (!(entity instanceof Mob mob) || !mob.isAlive() || mob.isRemoved()) {
                iterator.remove();
                continue;
            }

            if (mob.getTarget() == owner || (mob.getTarget() != null && isCharmed(mob.getTarget()))) {
                mob.setTarget(null);
            }

            LivingEntity attacker = owner.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && attacker != mob && !isCharmed(attacker)) {
                mob.setTarget(attacker);
            } else if (mob.getTarget() == null || !mob.getTarget().isAlive()) {
                LivingEntity enemy = findEnemyTargetingOwner(owner);
                if (enemy != null && enemy != mob) {
                    mob.setTarget(enemy);
                }
            }

            if (mob.distanceTo(owner) > 12.0F && mob.getNavigation().isDone()) {
                mob.getNavigation().moveTo(owner, 1.2D);
            }
        }
    }

    public static void onOwnerAttacked(ServerPlayer owner, LivingEntity attacker) {
        if (attacker == null || attacker == owner || isCharmed(attacker)) {
            return;
        }
        for (Map.Entry<UUID, UUID> entry : OWNER_BY_MOB.entrySet()) {
            if (!entry.getValue().equals(owner.getUUID())) {
                continue;
            }
            Entity entity = owner.serverLevel().getEntity(entry.getKey());
            if (entity instanceof Mob mob && mob.isAlive() && mob != attacker) {
                mob.setTarget(attacker);
            }
        }
    }

    public static void onOwnerAttack(ServerPlayer owner, LivingEntity target) {
        if (target == null || target == owner || isCharmed(target)) {
            return;
        }
        for (Map.Entry<UUID, UUID> entry : OWNER_BY_MOB.entrySet()) {
            if (!entry.getValue().equals(owner.getUUID())) {
                continue;
            }
            Entity entity = owner.serverLevel().getEntity(entry.getKey());
            if (entity instanceof Mob mob && mob.isAlive() && mob != target) {
                mob.setTarget(target);
            }
        }
    }

    private static LivingEntity findEnemyTargetingOwner(ServerPlayer owner) {
        ServerLevel level = owner.serverLevel();
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class,
                owner.getBoundingBox().inflate(16.0D),
                mob -> mob instanceof Enemy
                        && mob.isAlive()
                        && mob.getTarget() == owner
                        && !isCharmed(mob));
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Mob mob : mobs) {
            double distance = mob.distanceToSqr(owner);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = mob;
            }
        }
        return best;
    }

    public static void clear(UUID owner) {
        OWNER_BY_MOB.values().removeIf(owner::equals);
    }

    public static void clearAll() {
        OWNER_BY_MOB.clear();
    }
}
