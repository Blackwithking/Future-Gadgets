package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.TimedStates;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 预先报警天线：戴在头上，坏事即将发生时鸣响预警。
 * MC 化：10 分钟内，敌对生物锁定你或逼近到 8 格内时播放警报并提示方向。
 */
public final class PremonitionAntennaGadget implements StatefulGadget {
    private static final int DURATION = 12000;
    private static final Map<UUID, Long> LAST_WARN = new HashMap<>();

    @Override
    public GadgetType type() {
        return GadgetType.PREMONITION_ANTENNA;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        if (!ctx.spendEnergy()) {
            return false;
        }
        TimedStates.start(ctx.player(), type(), ctx.now() + DURATION);
        ServerLevel level = ctx.player().serverLevel();
        level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.7F, 1.6F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.premonition_antenna_used", true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (TimedStates.consumeExpiry(player, type())) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.premonition_antenna_end"), true);
            return;
        }
        if (!TimedStates.isActive(player, type())) {
            return;
        }
        ServerLevel level = player.serverLevel();
        List<Mob> threats = level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(24.0D),
                mob -> mob instanceof Enemy && mob.isAlive()
                        && (mob.getTarget() == player || mob.distanceToSqr(player) < 64.0D));
        if (threats.isEmpty()) {
            LAST_WARN.remove(player.getUUID());
            return;
        }
        Long last = LAST_WARN.get(player.getUUID());
        if (last != null && now - last < 100L) {
            return;
        }
        LAST_WARN.put(player.getUUID(), now);
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.premonition_antenna_warning", threats.size()), true);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.8F, 1.2F);
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        TimedStates.clear(player, type());
        LAST_WARN.remove(player.getUUID());
    }

    @Override
    public void onServerStop() {
        LAST_WARN.clear();
    }
}
