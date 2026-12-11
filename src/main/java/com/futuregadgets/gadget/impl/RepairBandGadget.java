package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.RepairBandManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/**
 * 修复贴：蓝色创可贴，贴到损坏的物品上即可修复；撕下后恢复损坏状态。
 * MC 化：完全修复主手物品，60 秒后把耐久改回使用前的数值（可逆修复）。
 */
public final class RepairBandGadget implements StatefulGadget {
    private static final int DURATION = 1200;

    @Override
    public GadgetType type() {
        return GadgetType.REPAIR_BAND;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !stack.isDamageableItem() || stack.getDamageValue() <= 0) {
            ctx.feedback("message.futuregadgets.repair_band_fail", false);
            return false;
        }
        if (!ctx.spendEnergy()) {
            return false;
        }
        int slot = player.getInventory().selected;
        RepairBandManager.start(player, slot, stack.getItem(), stack.getDamageValue(), ctx.now() + DURATION);
        stack.setDamageValue(0);
        player.getInventory().setChanged();

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                16, 0.4D, 0.5D, 0.4D, 0.02D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.9F, 1.4F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.repair_band_used", true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        RepairBandManager.State state = RepairBandManager.get(player);
        if (state == null || now < state.expiresAt()) {
            return;
        }
        RepairBandManager.restore(player);
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.repair_band_end"), true);
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        // 退出时视为撕下贴纸，立即还原。
        RepairBandManager.restore(player);
    }
}
