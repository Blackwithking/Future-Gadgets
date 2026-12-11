package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 飞行手纸：把卷纸缠在身上后身体变轻，可以飞上山。
 * MC 化：开启后获得类似创造模式的飞行（双击跳跃起飞），飞行时每 tick 消耗 1 FP；
 * 能量耗尽自动关闭并给一次缓降。关闭时收起飞行的授权。
 */
public final class ToiletPaperFlightGadget implements StatefulGadget {
    private static final Set<UUID> GRANTED = new HashSet<>();

    @Override
    public GadgetType type() {
        return GadgetType.TOILET_PAPER_FLIGHT;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        PocketData data = ctx.data();
        boolean enabling = !data.isActive(type());
        if (enabling) {
            if (!ctx.spendEnergy()) {
                return false;
            }
            data.setActive(type());
            ensureFlight(player);
            ctx.feedback("message.futuregadgets.toilet_paper_flight_on", true);
        } else {
            data.clearActive(type());
            revoke(player);
            ctx.feedback("message.futuregadgets.toilet_paper_flight_off", true);
        }
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (data == null || !data.isActive(type())) {
            return;
        }
        ensureFlight(player);
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        if (!player.getAbilities().flying) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, true, false, false));
            return;
        }
        if (!data.spendEnergy(1)) {
            data.clearActive(type());
            PocketHelper.save(player, data);
            PocketHelper.sync(player);
            revoke(player);
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, false, true));
            PocketHelper.feedback(player, "message.futuregadgets.toilet_paper_flight_empty", false);
            return;
        }
        // 逐 tick 持久化，否则下一次读取 NBT 会覆盖本次扣能。
        PocketHelper.save(player, data);
        if (player.tickCount % 20 == 0) {
            PocketHelper.sync(player);
        }
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY() + 0.2D, player.getZ(),
                3, 0.3D, 0.1D, 0.3D, 0.01D);
    }

    private static void ensureFlight(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            GRANTED.add(player.getUUID());
            player.onUpdateAbilities();
        }
    }

    private static void revoke(ServerPlayer player) {
        player.removeEffect(MobEffects.SLOW_FALLING);
        if (GRANTED.remove(player.getUUID())) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }

    @Override
    public void onLogout(ServerPlayer player) {
        revoke(player);
    }

    @Override
    public void onServerStop() {
        GRANTED.clear();
    }
}
