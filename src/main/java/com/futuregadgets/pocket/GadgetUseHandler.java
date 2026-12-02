package com.futuregadgets.pocket;

import com.futuregadgets.Config;
import com.futuregadgets.event.CommonEvents;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class GadgetUseHandler {
    private GadgetUseHandler() {
    }

    public static boolean toggleHead(ServerPlayer player, PocketData data, GadgetType type) {
        if (data.isActive(type)) {
            data.clearActiveHead();
            if (type == GadgetType.BAMBOO_COPTER) {
                FlightHelper.revoke(player);
            }
            PocketHelper.feedback(player, type == GadgetType.BAMBOO_COPTER
                    ? "message.futuregadgets.copter_off"
                    : "message.futuregadgets.stone_off", true);
        } else {
            data.setActiveHead(type);
            if (type == GadgetType.STONE_HAT) {
                CommonEvents.clearStoneHatAggro(player);
            }
            PocketHelper.feedback(player, type == GadgetType.BAMBOO_COPTER
                    ? "message.futuregadgets.copter_on"
                    : "message.futuregadgets.stone_on", true);
        }
        return true;
    }

    public static boolean airCannon(ServerPlayer player, PocketData data, long now) {
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.AIR_CANNON.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        HitResult hit = player.pick(10.0D, 0.0F, false);

        LivingEntity target = null;
        Vec3 hitPos = eye.add(look.scale(10.0D));

        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity living
                && living != player) {
            target = living;
            hitPos = entityHit.getLocation();
        } else {
            LivingEntity candidate = findLivingTarget(player, 10.0D, 0.6D);
            if (candidate != null) {
                double candidateDistance = candidate.getEyePosition().distanceTo(eye);
                if (!(hit instanceof BlockHitResult blockHit)
                        || candidateDistance < blockHit.getLocation().distanceTo(eye)) {
                    target = candidate;
                    hitPos = candidate.getEyePosition();
                } else {
                    hitPos = blockHit.getLocation();
                }
            } else if (hit instanceof BlockHitResult blockHit) {
                hitPos = blockHit.getLocation();
            }
        }

        Vec3 delta = hitPos.subtract(eye);
        for (int i = 0; i <= 20; i++) {
            double t = i / 20.0D;
            double x = eye.x + delta.x * t;
            double y = eye.y + delta.y * t;
            double z = eye.z + delta.z * t;
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 2, 0.03D, 0.03D, 0.03D, 0.01D);
        }
        level.sendParticles(ParticleTypes.POOF, hitPos.x, hitPos.y, hitPos.z,
                12, 0.25D, 0.25D, 0.25D, 0.02D);

        if (target != null) {
            target.hurt(player.damageSources().playerAttack(player), 2.0F);
            target.setDeltaMovement(target.getDeltaMovement().add(look.x * 1.4D, 0.45D, look.z * 1.4D));
            target.hurtMarked = true;
            level.sendParticles(ParticleTypes.EXPLOSION,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.8F, 1.3F);
        if (!creative) {
            data.setCooldown(GadgetType.AIR_CANNON, now + Config.airCannonCooldown);
        }
        PocketHelper.feedback(player, "message.futuregadgets.air_cannon_fired", true);
        return true;
    }

    public static boolean timeCloth(ServerPlayer player, PocketData data, long now) {
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.TIME_CLOTH.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        HitResult hit = player.pick(6.0D, 0.0F, false);

        AgeableMob baby = null;
        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof AgeableMob ageable
                && ageable.isBaby()) {
            baby = ageable;
        }
        if (baby == null) {
            baby = findBabyAnimal(player, 5.0D);
        }

        boolean success = false;
        Vec3 effectPos = null;

        if (baby != null) {
            baby.setBaby(false);
            effectPos = baby.getBoundingBox().getCenter();
            success = true;
        } else if (hit instanceof BlockHitResult blockHit) {
            BlockPos pos = blockHit.getBlockPos();
            if (accelerateBlock(level, pos, Config.timeClothTicks)) {
                effectPos = Vec3.atCenterOf(pos);
                success = true;
            }
        } else {
            ItemStack offhand = player.getOffhandItem();
            if (offhand.isDamageableItem() && offhand.getDamageValue() > 0) {
                int repair = Math.max(1, offhand.getMaxDamage() / 4);
                offhand.setDamageValue(Math.max(0, offhand.getDamageValue() - repair));
                effectPos = player.position().add(0.0D, 1.0D, 0.0D);
                success = true;
            }
        }

        if (success) {
            if (!creative) {
                data.setCooldown(GadgetType.TIME_CLOTH, now + Config.timeClothCooldown);
            }
            if (effectPos != null) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        effectPos.x, effectPos.y, effectPos.z,
                        12, 0.3D, 0.3D, 0.3D, 0.0D);
                spawnTimeRipple(player, level, effectPos);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.2F);
            PocketHelper.feedback(player, "message.futuregadgets.time_cloth_used", true);
        } else {
            PocketHelper.feedback(player, "message.futuregadgets.time_cloth_fail", false);
        }
        return success;
    }

    private static void spawnTimeRipple(ServerPlayer player, ServerLevel level, Vec3 center) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }

        for (int tick = 0; tick < 20; tick++) {
            final int delay = tick;
            server.tell(new TickTask(delay, () -> {
                double baseAngle = delay * 0.35D;
                double radius = 0.75D + 0.15D * Math.sin(delay * 0.4D);
                for (int i = 0; i < 10; i++) {
                    double angle = baseAngle + Math.PI * 2.0D * i / 10.0D;
                    double x = center.x + Math.cos(angle) * radius;
                    double z = center.z + Math.sin(angle) * radius;
                    double y = center.y + 0.1D + (delay % 10) * 0.12D;
                    level.sendParticles(ParticleTypes.END_ROD, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    level.sendParticles(ParticleTypes.ENCHANT, x, y + 0.15D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                level.sendParticles(ParticleTypes.END_ROD,
                        center.x, center.y + 0.5D, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                if (delay % 4 == 0) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            center.x, center.y + 1.0D, center.z,
                            3, 0.3D, 0.3D, 0.3D, 0.0D);
                }
            }));
        }
    }

    private static LivingEntity findLivingTarget(ServerPlayer player, double range, double minDot) {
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

    private static AgeableMob findBabyAnimal(ServerPlayer player, double range) {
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

    @SuppressWarnings("unchecked")
    private static boolean accelerateBlock(ServerLevel level, BlockPos pos, int ticks) {
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        BlockEntityTicker<BlockEntity> ticker = null;
        if (blockEntity != null) {
            ticker = state.getTicker(level, (BlockEntityType<BlockEntity>) blockEntity.getType());
        }

        if (ticker == null && !state.isRandomlyTicking()) {
            if (state.getBlock() instanceof BonemealableBlock bonemeal
                    && bonemeal.isValidBonemealTarget(level, pos, state, false)) {
                for (int i = 0; i < 3; i++) {
                    if (bonemeal.isBonemealSuccess(level, level.random, pos, state)) {
                        bonemeal.performBonemeal(level, level.random, pos, state);
                    }
                    state = level.getBlockState(pos);
                    if (!(state.getBlock() instanceof BonemealableBlock)) {
                        break;
                    }
                }
                return true;
            }
            return false;
        }

        for (int i = 0; i < ticks; i++) {
            if (ticker != null) {
                ticker.tick(level, pos, state, blockEntity);
            } else {
                state.randomTick(level, pos, level.random);
            }

            if (i % 20 == 19) {
                BlockState newState = level.getBlockState(pos);
                if (newState != state) {
                    state = newState;
                    blockEntity = level.getBlockEntity(pos);
                    ticker = blockEntity == null
                            ? null
                            : state.getTicker(level, (BlockEntityType<BlockEntity>) blockEntity.getType());
                    if (ticker == null && !state.isRandomlyTicking()) {
                        break;
                    }
                }
            }
        }
        return true;
    }
}
