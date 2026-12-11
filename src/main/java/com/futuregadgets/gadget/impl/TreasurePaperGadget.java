package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 寻宝纸：撕下后用火烤，会浮现指向失物（也可找人）所在位置的谜题文字。
 * MC 化：优先指向 64 格内最近的掉落物，其次指向 128 格内的其他玩家；
 * 给出方向与距离，并播放烤纸的烟与火粒子。
 */
public final class TreasurePaperGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.TREASURE_PAPER;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = player.serverLevel();
        Vec3 source = player.position();

        ItemEntity item = nearest(level.getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(64.0D), ItemEntity::isAlive), source);
        Player other = nearest(level.getEntitiesOfClass(Player.class,
                player.getBoundingBox().inflate(128.0D), p -> p != player && p.isAlive()), source);

        Vec3 target = null;
        boolean isItem = false;
        if (item != null) {
            target = item.position();
            isItem = true;
        } else if (other != null) {
            target = other.position();
        }
        if (target == null) {
            ctx.feedback("message.futuregadgets.treasure_paper_fail", false);
            return false;
        }

        if (!ctx.spendEnergy()) {
            return false;
        }

        Vec3 delta = target.subtract(source);
        Direction direction = Direction.getNearest(delta.x, 0.0D, delta.z);
        int distance = (int) Math.round(Math.sqrt(delta.x * delta.x + delta.z * delta.z));
        level.sendParticles(ParticleTypes.FLAME,
                player.getX(), player.getY() + 1.1D, player.getZ(),
                18, 0.25D, 0.25D, 0.25D, 0.01D);
        level.sendParticles(ParticleTypes.SMOKE,
                player.getX(), player.getY() + 1.3D, player.getZ(),
                10, 0.3D, 0.2D, 0.3D, 0.01D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.6F, 1.4F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable(isItem
                                ? "message.futuregadgets.treasure_paper_hint_item"
                                : "message.futuregadgets.treasure_paper_hint_player",
                        Component.translatable("gui.futuregadgets.direction." + direction.getName()), distance),
                false);
        return true;
    }

    private static <T extends net.minecraft.world.entity.Entity> T nearest(List<T> entities, Vec3 source) {
        T best = null;
        double bestDistance = Double.MAX_VALUE;
        for (T entity : entities) {
            double distance = entity.position().distanceToSqr(source);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }
}
