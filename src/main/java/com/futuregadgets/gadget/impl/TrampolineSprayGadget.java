package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.TrampolineManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 蹦床喷雾：喷过的地方变成蹦床，喷在人身上则人会弹来弹去、撞到地板墙壁也不痛。
 * MC 化：对准前方区域喷洒，命中的活体获得 30 秒弹性状态；落地时取消摔伤并弹起。
 */
public final class TrampolineSprayGadget implements StatefulGadget {
    private static final int DURATION_TICKS = 600;

    @Override
    public GadgetType type() {
        return GadgetType.TRAMPOLINE_SPRAY;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        Vec3 center = ctx.player().getEyePosition().add(ctx.player().getLookAngle().scale(4.0D));
        HitResult hit = ctx.player().pick(8.0D, 0.0F, false);
        if (hit instanceof BlockHitResult blockHit) {
            center = blockHit.getLocation();
        }

        AABB area = new AABB(
                center.x - 4.0D, center.y - 3.0D, center.z - 4.0D,
                center.x + 4.0D, center.y + 3.0D, center.z + 4.0D);
        List<LivingEntity> targets = ctx.player().serverLevel().getEntitiesOfClass(
                LivingEntity.class, area, entity -> entity.isAlive());

        // 原著里喷地面也会变成蹦床：命中方块时即使附近没有生物也允许生成弹跳区。
        if (targets.isEmpty() && !(hit instanceof BlockHitResult)) {
            ctx.feedback("message.futuregadgets.trampoline_spray_fail", false);
            return false;
        }

        if (!ctx.spendEnergy()) {
            return false;
        }

        long until = ctx.now() + DURATION_TICKS;
        for (LivingEntity target : targets) {
            TrampolineManager.apply(target, until);
            Vec3 motion = target.getDeltaMovement();
            target.setDeltaMovement(motion.x, Math.max(motion.y, 0.45D), motion.z);
            target.hurtMarked = true;
        }
        // 原著里“喷过的地方变成蹦床”：命中点周围也形成临时弹跳区。
        TrampolineManager.addZone(ctx.player().serverLevel(), center, until);

        ServerLevel level = ctx.player().serverLevel();
        level.sendParticles(ParticleTypes.CLOUD,
                center.x, center.y, center.z, 32, 2.0D, 1.5D, 2.0D, 0.02D);
        level.playSound(null, center.x, center.y, center.z,
                SoundEvents.SLIME_BLOCK_FALL, SoundSource.PLAYERS, 0.8F, 1.3F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.trampoline_spray_used", true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        // 弹性状态由 TrampolineManager 在落地事件里结算，无逐 tick 逻辑。
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        TrampolineManager.clearPlayer(player.getUUID());
    }

    @Override
    public void onServerStop() {
        TrampolineManager.clearAll();
    }
}
