package com.futuregadgets.gadget.impl;

import com.futuregadgets.Config;
import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetTargeting;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 空气炮:向视线方向发射冲击波,击退并造成少量伤害。
 * 迁移自 {@code GadgetUseHandler.airCannon},先扣能量再选取目标。
 */
public final class AirCannonGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.AIR_CANNON;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        if (!ctx.spendEnergy(ctx.type().energyCost())) {
            return false;
        }

        ServerLevel level = ctx.player().serverLevel();
        Vec3 eye = ctx.player().getEyePosition();
        Vec3 look = ctx.player().getLookAngle();
        HitResult hit = ctx.player().pick(10.0D, 0.0F, false);

        LivingEntity target = null;
        Vec3 hitPos = eye.add(look.scale(10.0D));

        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity living
                && living != ctx.player()) {
            target = living;
            hitPos = entityHit.getLocation();
        } else {
            LivingEntity candidate = GadgetTargeting.findLivingTarget(ctx.player(), 10.0D, 0.6D);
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
            target.hurt(ctx.player().damageSources().playerAttack(ctx.player()), 2.0F);
            target.setDeltaMovement(target.getDeltaMovement().add(look.x * 1.4D, 0.45D, look.z * 1.4D));
            target.hurtMarked = true;
            level.sendParticles(ParticleTypes.EXPLOSION,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.8F, 1.3F);
        if (!ctx.creative()) {
            ctx.data().setCooldown(ctx.type(), ctx.now() + Config.airCannonCooldown);
        }
        ctx.feedback("message.futuregadgets.air_cannon_fired", true);
        return true;
    }
}
