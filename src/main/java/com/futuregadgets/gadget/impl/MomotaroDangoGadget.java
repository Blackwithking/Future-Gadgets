package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetTargeting;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.CharmedMobs;
import com.futuregadgets.pocket.PocketData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;

import java.util.List;

/**
 * 桃太郎饭团:一次驯服/安抚附近所有动物,并让敌对生物转而保护玩家。
 * 迁移自 {@code GadgetUseHandler.momotaroDango}。
 */
public final class MomotaroDangoGadget implements StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.MOMOTARO_DANGO;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        List<Mob> targets = GadgetTargeting.findFeedTargets(ctx.player(), 8.0D);
        if (targets.isEmpty()) {
            ctx.feedback("message.futuregadgets.momotaro_dango_fail", false);
            return false;
        }

        if (!ctx.spendEnergy(ctx.type().energyCost())) {
            return false;
        }

        ServerLevel level = ctx.player().serverLevel();
        int affected = 0;
        for (Mob mob : targets) {
            if (mob instanceof TamableAnimal tamable && !tamable.isTame()) {
                tamable.tame(ctx.player());
            } else if (mob instanceof AbstractHorse horse && !horse.isTamed()) {
                horse.setTamed(true);
                horse.setOwnerUUID(ctx.player().getUUID());
            }
            if (mob instanceof Animal animal) {
                animal.setPersistenceRequired();
                animal.setInLove(ctx.player());
                animal.heal(4.0F);
            } else if (mob instanceof Enemy) {
                CharmedMobs.charm(mob, ctx.player());
            }
            level.sendParticles(ParticleTypes.HEART,
                    mob.getX(), mob.getY() + mob.getBbHeight() * 0.7D, mob.getZ(),
                    8, 0.4D, 0.4D, 0.4D, 0.01D);
            affected++;
        }
        if (affected > 0) {
            level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                    SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 1.2F);
        }

        ctx.setCooldown();
        ctx.player().displayClientMessage(
                Component.translatable("message.futuregadgets.momotaro_dango_used", affected), true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        CharmedMobs.tick(player);
    }

    @Override
    public int tickInterval() {
        return 20;
    }

    @Override
    public void onLogout(ServerPlayer player) {
        CharmedMobs.clear(player.getUUID());
    }

    @Override
    public void onServerStop() {
        CharmedMobs.clearAll();
    }
}
