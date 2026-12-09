package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * 透视眼镜：透过镜片可以看穿墙壁等障碍物。
 * MC 化（近似）：开启后自身获得夜视，附近活体持续带发光效果，隔着墙也能看到描边；
 * 持续消耗 2 FP/秒。发光对周围玩家同样可见，这是原版效果系统的限制，已在 tooltip 注明。
 */
public final class XrayGlassesGadget implements StatefulGadget {
    private static final double RANGE = 32.0D;
    private static final int MAX_TARGETS = 64;

    @Override
    public GadgetType type() {
        return GadgetType.XRAY_GLASSES;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        boolean enabling = !ctx.data().isActive(type());
        if (enabling) {
            ctx.data().setActive(type());
            ctx.feedback("message.futuregadgets.xray_glasses_on", true);
        } else {
            ctx.data().clearActive(type());
            player.removeEffect(MobEffects.NIGHT_VISION);
            ctx.feedback("message.futuregadgets.xray_glasses_off", true);
        }
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (data == null || !data.isActive(GadgetType.XRAY_GLASSES)) {
            return;
        }
        boolean active = true;
        if (!player.isCreative() && !player.isSpectator()) {
            if (!data.spendEnergy(2)) {
                data.clearActive(GadgetType.XRAY_GLASSES);
                player.removeEffect(MobEffects.NIGHT_VISION);
                PocketHelper.save(player, data);
                PocketHelper.sync(player);
                PocketHelper.feedback(player, "message.futuregadgets.xray_glasses_empty", false);
                active = false;
            } else {
                PocketHelper.save(player, data);
                PocketHelper.sync(player);
            }
        }
        if (!active) {
            return;
        }

        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, false, false, false));
        ServerLevel level = player.serverLevel();
        int marked = 0;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(RANGE),
                entity -> entity != player && entity.isAlive())) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false, false));
            if (++marked >= MAX_TARGETS) {
                break;
            }
        }
    }

    @Override
    public int tickInterval() {
        return 20;
    }
}
