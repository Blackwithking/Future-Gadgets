package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 记忆面包：把面包压在书页上印下内容，吃下就背下来。
 * MC 化：手持书/书与笔/成书使用，消耗该书并获得大量经验；成书经验是普通书的两倍。
 * 同时恢复饱食度；饱食度已满时无法使用。
 */
public final class MemoryBreadGadget implements Gadget {
    private static final int XP_BOOK = 100;
    private static final int XP_WRITTEN = 200;
    private static final int FOOD_RESTORE = 6;
    private static final float SATURATION_RESTORE = 0.6F;

    @Override
    public GadgetType type() {
        return GadgetType.MEMORY_BREAD;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            held = player.getOffhandItem();
        }

        int xp;
        if (held.is(Items.WRITTEN_BOOK)) {
            xp = XP_WRITTEN;
        } else if (held.is(Items.WRITABLE_BOOK) || held.is(Items.BOOK)) {
            xp = XP_BOOK;
        } else {
            ctx.feedback("message.futuregadgets.memory_bread_fail", false);
            return false;
        }

        FoodData food = player.getFoodData();
        if (!player.isCreative() && food.getFoodLevel() >= 20) {
            ctx.feedback("message.futuregadgets.memory_bread_full", false);
            return false;
        }

        if (!ctx.spendEnergy()) {
            return false;
        }

        if (!player.isCreative()) {
            held.shrink(1);
        }
        player.giveExperiencePoints(xp);
        food.eat(FOOD_RESTORE, SATURATION_RESTORE);

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.ENCHANT,
                player.getX(), player.getY() + 1.2D, player.getZ(),
                24, 0.5D, 0.6D, 0.5D, 0.08D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 1.1F);
        ctx.setCooldown();
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.memory_bread_used", xp), true);
        return true;
    }
}
