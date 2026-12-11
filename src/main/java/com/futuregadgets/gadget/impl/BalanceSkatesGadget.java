package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.common.ForgeMod;

import java.util.UUID;

/**
 * 平衡旱冰鞋：穿上后平衡感再差也绝不会摔倒。
 * MC 化：开启期间获得速度与额外台阶高度（自动上台阶）；摔落伤害由 CommonEvents 免除。
 * 持续消耗 FP。
 */
public final class BalanceSkatesGadget implements StatefulGadget {
    private static final UUID STEP_UUID = UUID.fromString("6f1a5d2e-0b3c-4a7d-9e11-2f3b4c5d6e72");
    private static final String STEP_NAME = "futuregadgets.balance_skates.step";

    @Override
    public GadgetType type() {
        return GadgetType.BALANCE_SKATES;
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
            ctx.feedback("message.futuregadgets.balance_skates_on", true);
        } else {
            data.clearActive(type());
            clear(player);
            ctx.feedback("message.futuregadgets.balance_skates_off", true);
        }
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (data == null || !data.isActive(type())) {
            return;
        }
        if (!player.isCreative() && !player.isSpectator()) {
            if (!data.spendEnergy(10)) {
                data.clearActive(type());
                PocketHelper.save(player, data);
                PocketHelper.sync(player);
                clear(player);
                PocketHelper.feedback(player, "message.futuregadgets.balance_skates_empty", false);
                return;
            }
            PocketHelper.save(player, data);
        }
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 1, true, false, false));
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public boolean preservesEffect(ServerPlayer player, MobEffectInstance effect) {
        PocketData data = PocketHelper.getData(player);
        return data != null && data.isActive(type()) && effect.getEffect() == MobEffects.MOVEMENT_SPEED;
    }

    private static void apply(ServerPlayer player) {
        AttributeInstance attribute = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
        if (attribute != null && attribute.getModifier(STEP_UUID) == null) {
            attribute.addTransientModifier(new AttributeModifier(
                    STEP_UUID, STEP_NAME, 1.0D, AttributeModifier.Operation.ADDITION));
        }
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, true, false, false));
    }

    private static void clear(ServerPlayer player) {
        AttributeInstance attribute = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
        if (attribute != null) {
            attribute.removeModifier(STEP_UUID);
        }
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
    }

    @Override
    public void onLogout(ServerPlayer player) {
        clear(player);
    }
}
