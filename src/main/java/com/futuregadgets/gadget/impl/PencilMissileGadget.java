package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetTargeting;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.Vec3;

/**
 * 铅笔飞弹：铅笔外形的可遥控导弹，命中目标会爆炸并使其焦黑。
 * MC 化：瞄准 32 格内的目标发射一枚小火球，命中造成火焰伤害并点燃；
 * 发射时附带爆炸粒子与音效。
 */
public final class PencilMissileGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.PENCIL_MISSILE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        LivingEntity target = GadgetTargeting.findLivingTarget(player, 32.0D, 0.85D);
        if (target == null) {
            ctx.feedback("message.futuregadgets.pencil_missile_miss", false);
            return false;
        }
        if (!ctx.spendEnergy()) {
            return false;
        }

        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 direction = target.getBoundingBox().getCenter().subtract(eye).normalize();
        SmallFireball missile = new SmallFireball(level, player, direction.x, direction.y, direction.z);
        missile.setPos(eye.x + direction.x * 0.6D, eye.y + direction.y * 0.6D - 0.1D,
                eye.z + direction.z * 0.6D);
        level.addFreshEntity(missile);

        level.sendParticles(ParticleTypes.EXPLOSION,
                eye.x + direction.x, eye.y + direction.y, eye.z + direction.z,
                3, 0.15D, 0.15D, 0.15D, 0.0D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.9F, 1.4F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.pencil_missile_fired", true);
        return true;
    }
}
