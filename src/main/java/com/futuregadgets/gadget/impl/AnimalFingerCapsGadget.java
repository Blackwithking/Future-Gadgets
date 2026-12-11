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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * 动物指套：把象/大猩猩/鸟/章鱼造型的指套戴上指尖，获得该动物的能力。
 * MC 化：每次使用随机获得一种动物能力，持续 5 分钟。
 */
public final class AnimalFingerCapsGadget implements Gadget {
    private static final int DURATION = 6000;

    @Override
    public GadgetType type() {
        return GadgetType.ANIMAL_FINGER_CAPS;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (!ctx.spendEnergy()) {
            return false;
        }
        int pick = player.getRandom().nextInt(4);
        String abilityKey;
        switch (pick) {
            case 0 -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, DURATION, 2, false, true, true));
                abilityKey = "message.futuregadgets.animal_finger_caps_gorilla";
            }
            case 1 -> {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, DURATION, 2, false, true, true));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, DURATION, 0, false, true, true));
                abilityKey = "message.futuregadgets.animal_finger_caps_bird";
            }
            case 2 -> {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, DURATION, 0, false, true, true));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, DURATION, 0, false, true, true));
                abilityKey = "message.futuregadgets.animal_finger_caps_octopus";
            }
            default -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, DURATION, 1, false, true, true));
                abilityKey = "message.futuregadgets.animal_finger_caps_elephant";
            }
        }
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                14, 0.4D, 0.5D, 0.4D, 0.02D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.8F, 1.1F);
        ctx.setCooldown();
        player.displayClientMessage(Component.translatable(abilityKey), true);
        return true;
    }
}
