package com.futuregadgets.gadget.impl;

import com.futuregadgets.Config;
import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.GadgetTargeting;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.TimeClothManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 时间包袱皮:催熟视线内幼年动物、加速作物/熔炉类方块,或修复副手物品。
 * 后续加速任务由 {@link TimeClothManager} 自行调度,无 tick 逻辑;
 * 实现 {@link StatefulGadget} 以便接入登出/停服时的任务清理。
 * 逻辑迁自 GadgetUseHandler.timeCloth,语句顺序保持一致。
 */
public class TimeClothGadget implements Gadget, StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.TIME_CLOTH;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (TimeClothManager.hasActiveJob(player)) {
            ctx.feedback("message.futuregadgets.time_cloth_fail", false);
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
            baby = GadgetTargeting.findBabyAnimal(player, 5.0D);
        }

        BlockPos blockTarget = null;
        ItemStack repairTarget = ItemStack.EMPTY;
        if (baby == null) {
            if (hit instanceof BlockHitResult blockHit) {
                blockTarget = blockHit.getBlockPos();
                if (!TimeClothManager.canAccelerate(level, blockTarget)) {
                    ctx.feedback("message.futuregadgets.time_cloth_fail", false);
                    return false;
                }
            } else {
                ItemStack offhand = player.getOffhandItem();
                if (!offhand.isDamageableItem() || offhand.getDamageValue() <= 0) {
                    ctx.feedback("message.futuregadgets.time_cloth_fail", false);
                    return false;
                }
                repairTarget = offhand;
            }
        }

        if (!ctx.spendEnergy(ctx.type().energyCost())) {
            return false;
        }

        Vec3 effectPos;
        if (baby != null) {
            baby.setBaby(false);
            effectPos = baby.getBoundingBox().getCenter();
        } else if (blockTarget != null) {
            if (!TimeClothManager.start(player, level, blockTarget, Config.timeClothTicks)) {
                ctx.feedback("message.futuregadgets.time_cloth_fail", false);
                return false;
            }
            effectPos = Vec3.atCenterOf(blockTarget);
        } else {
            int repair = Math.max(1, repairTarget.getMaxDamage() / 4);
            repairTarget.setDamageValue(Math.max(0, repairTarget.getDamageValue() - repair));
            effectPos = player.position().add(0.0D, 1.0D, 0.0D);
        }

        // 冷却使用配置值 Config.timeClothCooldown,不走 ctx.setCooldown() 的默认冷却。
        if (!ctx.creative()) {
            ctx.data().setCooldown(ctx.type(), ctx.now() + Config.timeClothCooldown);
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                effectPos.x, effectPos.y, effectPos.z,
                12, 0.3D, 0.3D, 0.3D, 0.0D);
        spawnTimeRipple(player, level, effectPos);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.2F);
        ctx.feedback("message.futuregadgets.time_cloth_used", true);
        return true;
    }

    /** 时间包袱皮任务由 TimeClothManager 自调度,无 tick 逻辑。 */
    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        // 时间包袱皮任务由 TimeClothManager 自调度,无 tick 逻辑。
    }

    /** 空 tick 无需逐 tick 调用,按 20 tick 节流。 */
    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        TimeClothManager.clear(player.getUUID());
    }

    @Override
    public void onServerStop() {
        TimeClothManager.clearAll();
    }

    // 临时复制:原 spawnTimeRipple 仍保留在 GadgetUseHandler 中,
    // 待后续 wave 删除该文件时此副本即成为唯一实现。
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
}
