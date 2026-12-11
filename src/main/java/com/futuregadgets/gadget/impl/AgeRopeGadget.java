package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 年龄泉绳：绳子围圈后按下按钮，圈内涌出泉水；红水增寿一岁，蓝水减龄一岁。
 * MC 化：对视线内的幼年/成年动物使用——直接使用让幼崽长大，潜行使用让它变回幼崽。
 */
public final class AgeRopeGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.AGE_ROPE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<AgeableMob> mobs = level.getEntitiesOfClass(AgeableMob.class,
                player.getBoundingBox().inflate(8.0D),
                mob -> mob.isAlive());

        AgeableMob best = null;
        double bestScore = -1.0D;
        for (AgeableMob mob : mobs) {
            Vec3 to = mob.getBoundingBox().getCenter().subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > 8.0D) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < 0.3D) {
                continue;
            }
            double score = dot - distance * 0.02D;
            if (score > bestScore) {
                bestScore = score;
                best = mob;
            }
        }
        if (best == null) {
            ctx.feedback("message.futuregadgets.age_rope_miss", false);
            return false;
        }
        if (!ctx.spendEnergy()) {
            return false;
        }

        boolean agingDown = player.isShiftKeyDown();
        if (agingDown) {
            best.setAge(-24000);
        } else {
            best.setAge(0);
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                best.getX(), best.getY() + 0.8D, best.getZ(),
                16, 0.35D, 0.5D, 0.35D, 0.02D);
        level.playSound(null, best.getX(), best.getY(), best.getZ(),
                SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.PLAYERS, 0.7F, 1.2F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable(agingDown
                                ? "message.futuregadgets.age_rope_younger"
                                : "message.futuregadgets.age_rope_older",
                        best.getDisplayName()), true);
        return true;
    }
}
