package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetTargeting;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.StunManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 休克枪：光线枪，命中只会让对方昏厥、暂时失去行动能力，不造成伤口或死亡。
 * MC 化：命中 LivingEntity 施加短暂减益；命中 Mob 时额外关闭 AI、清空目标/导航，
 * 并强制向下坠落——蝙蝠、幻翼等飞行生物会直接掉到地上，效果结束才恢复 AI。
 */
public final class ShockGunGadget implements Gadget {
    private static final int STUN_TICKS = 100;

    @Override
    public GadgetType type() {
        return GadgetType.SHOCK_GUN;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        HitResult hit = ctx.player().pick(16.0D, 0.0F, true);
        LivingEntity target = null;
        Vec3 hitPos = null;
        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity living
                && living != ctx.player()
                && living.isAlive()) {
            target = living;
            hitPos = entityHit.getLocation();
        } else {
            // pick 没命中实体时，再按视线锥形找最近活体，避免“明明对着目标仍提示没目标”。
            target = GadgetTargeting.findLivingTarget(ctx.player(), 16.0D, 0.9D);
            if (target != null) {
                hitPos = target.getBoundingBox().getCenter();
            }
        }
        if (target == null || hitPos == null) {
            ctx.feedback("message.futuregadgets.shock_gun_miss", false);
            return false;
        }

        if (!ctx.spendEnergy()) {
            return false;
        }

        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, STUN_TICKS, 6, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, STUN_TICKS, 2, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, STUN_TICKS, 0, false, true, true));
        if (target instanceof Mob mob) {
            // 真定身：NoAI + 清目标 + 强制坠落；到期由 StunManager 恢复。
            StunManager.apply(mob, ctx.now() + STUN_TICKS);
        } else {
            target.setDeltaMovement(target.getDeltaMovement().scale(0.15D));
        }
        target.hurtMarked = true;

        ServerLevel level = ctx.player().serverLevel();
        Vec3 eye = ctx.player().getEyePosition();
        Vec3 delta = hitPos.subtract(eye);
        for (int i = 0; i <= 16; i++) {
            double t = i / 16.0D;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    eye.x + delta.x * t, eye.y + delta.y * t, eye.z + delta.z * t,
                    1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        level.sendParticles(ParticleTypes.CRIT,
                hitPos.x, hitPos.y, hitPos.z,
                12, 0.25D, 0.25D, 0.25D, 0.05D);
        level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 0.8F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.shock_gun_hit", true);
        return true;
    }
}
