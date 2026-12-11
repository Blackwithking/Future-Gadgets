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

/**
 * 航空眼镜：戴后身体变轻，可以搭乘羽毛飞机、轻松滑翔。
 * MC 化：开启期间获得缓降与跳跃提升；持续消耗 FP，关闭或能量耗尽后复原。
 */
public final class FeatherGogglesGadget implements StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.FEATHER_GOGGLES;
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
            apply(player);
            ctx.feedback("message.futuregadgets.feather_goggles_on", true);
        } else {
            data.clearActive(type());
            clear(player);
            ctx.feedback("message.futuregadgets.feather_goggles_off", true);
        }
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (data == null || !data.isActive(type())) {
            return;
        }
        if (!player.isCreative() && !player.isSpectator()) {
            if (!data.spendEnergy(20)) {
                data.clearActive(type());
                PocketHelper.save(player, data);
                PocketHelper.sync(player);
                clear(player);
                PocketHelper.feedback(player, "message.futuregadgets.feather_goggles_empty", false);
                return;
            }
            PocketHelper.save(player, data);
        }
        apply(player);
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    /** 适应灯会周期性清空全部效果，生效中的航空眼镜效果必须豁免。 */
    @Override
    public boolean preservesEffect(ServerPlayer player, MobEffectInstance effect) {
        PocketData data = PocketHelper.getData(player);
        return data != null && data.isActive(type())
                && (effect.getEffect() == MobEffects.SLOW_FALLING || effect.getEffect() == MobEffects.JUMP);
    }

    private static void apply(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 1, true, false, false));
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY() + 0.2D, player.getZ(),
                4, 0.3D, 0.05D, 0.3D, 0.01D);
    }

    private static void clear(ServerPlayer player) {
        player.removeEffect(MobEffects.SLOW_FALLING);
        player.removeEffect(MobEffects.JUMP);
    }

    @Override
    public void onLogout(ServerPlayer player) {
        clear(player);
    }
}
