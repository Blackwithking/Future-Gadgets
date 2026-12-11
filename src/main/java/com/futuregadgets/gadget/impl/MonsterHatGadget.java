package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.TimedStates;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.common.ForgeMod;

import java.util.UUID;

/**
 * 怪物帽：戴上后手臂像橡胶一样伸缩自如，能伸手拿到远处的东西。
 * MC 化：3 分钟内方块交互距离与实体交互距离各 +4 格；到期移除。
 */
public final class MonsterHatGadget implements StatefulGadget {
    private static final UUID BLOCK_UUID = UUID.fromString("6f1a5d2e-0b3c-4a7d-9e11-2f3b4c5d6e70");
    private static final UUID ENTITY_UUID = UUID.fromString("6f1a5d2e-0b3c-4a7d-9e11-2f3b4c5d6e71");
    private static final int DURATION = 3600;

    @Override
    public GadgetType type() {
        return GadgetType.MONSTER_HAT;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        if (!ctx.spendEnergy()) {
            return false;
        }
        ServerPlayer player = ctx.player();
        TimedStates.start(player, type(), ctx.now() + DURATION);
        applyReach(player);
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.ITEM_SLIME,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                12, 0.4D, 0.5D, 0.4D, 0.02D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 0.8F, 1.2F);
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.monster_hat_used", true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (TimedStates.consumeExpiry(player, type())) {
            removeReach(player);
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.monster_hat_end"), true);
            return;
        }
        if (TimedStates.isActive(player, type())) {
            applyReach(player);
        }
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    private static void applyReach(ServerPlayer player) {
        addModifier(player, ForgeMod.BLOCK_REACH.get(), BLOCK_UUID, "futuregadgets.monster_hat.block");
        addModifier(player, ForgeMod.ENTITY_REACH.get(), ENTITY_UUID, "futuregadgets.monster_hat.entity");
    }

    private static void addModifier(ServerPlayer player, net.minecraft.world.entity.ai.attributes.Attribute attribute,
                                    UUID uuid, String name) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null && instance.getModifier(uuid) == null) {
            instance.addTransientModifier(new AttributeModifier(
                    uuid, name, 4.0D, AttributeModifier.Operation.ADDITION));
        }
    }

    private static void removeReach(ServerPlayer player) {
        AttributeInstance block = player.getAttribute(ForgeMod.BLOCK_REACH.get());
        if (block != null) {
            block.removeModifier(BLOCK_UUID);
        }
        AttributeInstance entity = player.getAttribute(ForgeMod.ENTITY_REACH.get());
        if (entity != null) {
            entity.removeModifier(ENTITY_UUID);
        }
    }

    @Override
    public void onLogout(ServerPlayer player) {
        TimedStates.clear(player, type());
        removeReach(player);
    }
}
