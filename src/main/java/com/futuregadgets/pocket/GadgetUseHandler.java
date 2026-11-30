package com.futuregadgets.pocket;

import com.futuregadgets.Config;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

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
            PocketHelper.feedback(player, type == GadgetType.BAMBOO_COPTER
                    ? "message.futuregadgets.copter_on"
                    : "message.futuregadgets.stone_on", true);
        }
        return true;
    }

    public static boolean airCannon(ServerPlayer player, PocketData data, long now) {
        if (!data.spendEnergy(20)) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(8.0D));
        HitResult hit = player.pick(8.0D, 0.0F, false);

        for (int i = 0; i <= 16; i++) {
            double t = i / 16.0D;
            double x = eye.x + (end.x - eye.x) * t;
            double y = eye.y + (end.y - eye.y) * t;
            double z = eye.z + (end.z - eye.z) * t;
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.01D);
        }

        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity living
                && living != player) {
            living.hurt(player.damageSources().playerAttack(player), 2.0F);
            living.setDeltaMovement(living.getDeltaMovement().add(look.x * 1.2D, 0.35D, look.z * 1.2D));
            living.hurtMarked = true;
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.7F, 1.6F);
        data.setCooldown(GadgetType.AIR_CANNON, now + Config.airCannonCooldown);
        return true;
    }

    public static boolean timeCloth(ServerPlayer player, PocketData data, long now) {
        if (!data.spendEnergy(100)) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        HitResult hit = player.pick(5.0D, 0.0F, false);
        boolean success = false;

        if (hit instanceof BlockHitResult blockHit) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = level.getBlockState(pos);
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
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                        12, 0.3D, 0.3D, 0.3D, 0.0D);
                success = true;
            }
        } else if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof AgeableMob ageable
                && ageable.isBaby()) {
            ageable.setBaby(false);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    ageable.getX(), ageable.getY() + 0.5D, ageable.getZ(),
                    12, 0.3D, 0.3D, 0.3D, 0.0D);
            success = true;
        } else {
            ItemStack offhand = player.getOffhandItem();
            if (offhand.isDamageableItem() && offhand.getDamageValue() > 0) {
                int repair = Math.max(1, offhand.getMaxDamage() / 4);
                offhand.setDamageValue(Math.max(0, offhand.getDamageValue() - repair));
                success = true;
            }
        }

        if (success) {
            data.setCooldown(GadgetType.TIME_CLOTH, now + Config.timeClothCooldown);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.2F);
            PocketHelper.feedback(player, "message.futuregadgets.time_cloth_used", true);
        } else {
            PocketHelper.feedback(player, "message.futuregadgets.time_cloth_fail", false);
        }
        return success;
    }
}
