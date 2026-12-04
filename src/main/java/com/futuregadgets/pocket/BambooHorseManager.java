package com.futuregadgets.pocket;

import com.futuregadgets.entity.BambooHorseEntity;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public final class BambooHorseManager {
    private static final String KEY = "FutureGadgetsHorse";

    private BambooHorseManager() {
    }

    public static boolean summon(ServerPlayer player, PocketData data, long now) {
        if (player.isPassenger()) {
            PocketHelper.feedback(player, "message.futuregadgets.bamboo_horse_busy", false);
            return false;
        }

        boolean creative = player.isCreative() || player.isSpectator();
        ServerLevel level = player.serverLevel();
        BambooHorseEntity existing = findExisting(player);
        if (existing == null && !creative && !data.spendEnergy(GadgetType.BAMBOO_HORSE.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        BambooHorseEntity horse = existing;
        if (horse != null && horse.isAlive() && horse.level() == player.level()) {
            Vec3 target = findSpawnPos(player, level);
            horse.moveTo(target.x, target.y, target.z, player.getYRot(), 0.0F);
            horse.setDeltaMovement(Vec3.ZERO);
            horse.hurtMarked = true;
        } else {
            horse = ModEntities.BAMBOO_HORSE.get().create(level);
            if (horse == null) {
                PocketHelper.feedback(player, "message.futuregadgets.bamboo_horse_fail", false);
                return false;
            }
            Vec3 target = findSpawnPos(player, level);
            horse.moveTo(target.x, target.y, target.z, player.getYRot(), 0.0F);
            horse.prepareAsMount(player.getUUID());
            level.addFreshEntity(horse);
            saveRef(player, horse);
        }

        level.sendParticles(ParticleTypes.CLOUD,
                horse.getX(), horse.getY() + 0.5D, horse.getZ(),
                24, 0.45D, 0.35D, 0.45D, 0.05D);
        level.playSound(null, horse.blockPosition(), SoundEvents.BAMBOO_PLACE, SoundSource.PLAYERS, 0.9F, 1.2F);
        player.startRiding(horse, true);
        if (!creative) {
            data.setCooldown(GadgetType.BAMBOO_HORSE, now + GadgetType.BAMBOO_HORSE.cooldownTicks());
        }
        PocketHelper.feedback(player, "message.futuregadgets.bamboo_horse_summoned", true);
        return true;
    }

    private static Vec3 findSpawnPos(ServerPlayer player, ServerLevel level) {
        Vec3 look = player.getLookAngle();
        double x = player.getX() + look.x * 1.8D;
        double z = player.getZ() + look.z * 1.8D;
        Vec3 candidate = new Vec3(x, player.getY(), z);
        if (!level.noCollision(ModEntities.BAMBOO_HORSE.get().getDimensions().makeBoundingBox(candidate))) {
            return player.position();
        }
        return candidate;
    }

    @Nullable
    private static BambooHorseEntity findExisting(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        if (!tag.contains(KEY)) {
            return null;
        }
        CompoundTag ref = tag.getCompound(KEY);
        ResourceLocation dimension = ResourceLocation.tryParse(ref.getString("Dimension"));
        if (dimension == null || !ref.hasUUID("UUID") || player.getServer() == null) {
            return null;
        }
        ServerLevel level = player.getServer().getLevel(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, dimension));
        if (level == null) {
            return null;
        }
        Entity entity = level.getEntity(ref.getUUID("UUID"));
        if (entity instanceof BambooHorseEntity horse && horse.isAlive()) {
            return horse;
        }
        tag.remove(KEY);
        return null;
    }

    private static void saveRef(ServerPlayer player, BambooHorseEntity horse) {
        CompoundTag ref = new CompoundTag();
        ref.putUUID("UUID", horse.getUUID());
        ref.putString("Dimension", horse.level().dimension().location().toString());
        player.getPersistentData().put(KEY, ref);
    }

    public static void copyRefs(ServerPlayer from, ServerPlayer to) {
        CompoundTag tag = from.getPersistentData();
        if (tag.contains(KEY)) {
            to.getPersistentData().put(KEY, tag.getCompound(KEY).copy());
        }
    }
}
