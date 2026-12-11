package com.futuregadgets.gadget.impl;

import com.futuregadgets.event.CommonEvents;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.TimedStates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;

import java.util.List;

/**
 * 变色龙茶：喝下后 15 分钟内贴上树或石头，就会连颜色带材质变成该物体。
 * MC 化：生效期间蹲下贴地时，附近生物看不见你（清除仇恨且不再锁定）；
 * 站起或时间到即恢复。不做材质替换，只做「被无视」的效果。
 */
public final class ChameleonTeaGadget implements StatefulGadget {
    private static final int DURATION = 18000;

    @Override
    public GadgetType type() {
        return GadgetType.CHAMELEON_TEA;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        if (!ctx.spendEnergy()) {
            return false;
        }
        TimedStates.start(ctx.player(), type(), ctx.now() + DURATION);
        ServerLevel level = ctx.player().serverLevel();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                ctx.player().getX(), ctx.player().getY() + 1.0D, ctx.player().getZ(),
                16, 0.4D, 0.6D, 0.4D, 0.02D);
        level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 1.1F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.chameleon_tea_used", true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (TimedStates.consumeExpiry(player, type())) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable(
                            "message.futuregadgets.chameleon_tea_end"), true);
        }
        if (!TimedStates.isActive(player, type()) || !player.isShiftKeyDown()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(16.0D),
                mob -> mob.getTarget() == player);
        for (Mob mob : mobs) {
            if (CommonEvents.isBoss(mob)) {
                continue;
            }
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        level.sendParticles(ParticleTypes.SMOKE,
                player.getX(), player.getY() + 0.8D, player.getZ(),
                3, 0.25D, 0.2D, 0.25D, 0.01D);
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        TimedStates.clear(player, type());
    }
}
