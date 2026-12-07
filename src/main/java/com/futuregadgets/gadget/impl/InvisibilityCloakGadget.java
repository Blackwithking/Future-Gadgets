package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.PlayerGadgetStatePacket;
import com.futuregadgets.pocket.CloakManager;
import com.futuregadgets.pocket.PocketData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * 隐身斗篷:切换/隐身影/仇恨清除/显形逻辑全部在 {@link CloakManager} 内部,
 * 本类负责使用入口与 tick/生命周期/可见性同步钩子。
 * 逻辑迁自 GadgetUseHandler 的隐身分支与 CommonEvents 的隐身结算块,原代码保留至 Wave 3 接线删除。
 */
public final class InvisibilityCloakGadget implements Gadget, StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.INVISIBILITY_CLOAK;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        return CloakManager.toggle(ctx.player(), ctx.data());
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (data != null) {
            CloakManager.tick(player, data, now);
        } else {
            CloakManager.clearIfCloaked(player);
        }
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        CloakManager.clear(player);
    }

    @Override
    public void onServerStop() {
        CloakManager.clearAll();
    }

    @Override
    public void onStartTracking(ServerPlayer viewer, ServerPlayer target) {
        ModNetwork.sendToPlayer(viewer,
                new PlayerGadgetStatePacket(target.getUUID(), type().id(), CloakManager.isHidden(target)));
    }

    @Override
    public boolean preservesEffect(ServerPlayer player, MobEffectInstance effect) {
        return effect.getEffect() == MobEffects.INVISIBILITY && CloakManager.isHidden(player);
    }

    @Override
    public void onAnyGadgetUsed(ServerPlayer player) {
        CloakManager.reveal(player);
    }
}
