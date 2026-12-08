package com.futuregadgets.pocket;

import com.futuregadgets.event.CommonEvents;
import com.futuregadgets.gadget.GadgetConfig;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.PlayerGadgetStatePacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CloakManager {
    private static final int REVEAL_TICKS = 60;
    private static final int DRAIN_INTERVAL = 20;
    private static final int DRAIN_AMOUNT = 2;

    private static final Map<UUID, Long> REVEAL_UNTIL = new HashMap<>();
    private static final Set<UUID> HIDDEN = new HashSet<>();

    private CloakManager() {
    }

    public static boolean toggle(ServerPlayer player, PocketData data) {
        if (data.isActive(GadgetType.INVISIBILITY_CLOAK)) {
            deactivate(player, data, true);
            return true;
        }
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetConfig.resolvedEnergy(GadgetType.INVISIBILITY_CLOAK))) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }
        data.setActive(GadgetType.INVISIBILITY_CLOAK);
        REVEAL_UNTIL.remove(player.getUUID());
        applyHidden(player, true);
        clearAggro(player);
        ServerLevel level = player.serverLevel();
        // 只发给本人，避免粒子/声音向其他玩家暴露位置。
        level.sendParticles(player, ParticleTypes.ENCHANT, true,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                20, 0.5D, 0.8D, 0.5D, 0.02D);
        level.playSound(player, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.6F);
        PocketHelper.feedback(player, "message.futuregadgets.cloak_on", true);
        return true;
    }

    public static void tick(ServerPlayer player, PocketData data, long now) {
        UUID uuid = player.getUUID();
        if (!data.isActive(GadgetType.INVISIBILITY_CLOAK)) {
            if (HIDDEN.remove(uuid)) {
                player.removeEffect(MobEffects.INVISIBILITY);
                ModNetwork.sendToTrackingAndSelf(player,
                        new PlayerGadgetStatePacket(uuid, GadgetType.INVISIBILITY_CLOAK.id(), false));
            }
            REVEAL_UNTIL.remove(uuid);
            return;
        }

        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && player.tickCount % DRAIN_INTERVAL == 0) {
            if (!data.spendEnergy(DRAIN_AMOUNT)) {
                deactivate(player, data, false);
                PocketHelper.feedback(player, "message.futuregadgets.cloak_empty", false);
                return;
            }
            PocketHelper.save(player, data);
            PocketHelper.sync(player);
        }

        boolean revealed = now < REVEAL_UNTIL.getOrDefault(uuid, 0L);
        if (revealed) {
            if (player.hasEffect(MobEffects.INVISIBILITY)) {
                player.removeEffect(MobEffects.INVISIBILITY);
            }
            setHidden(player, false);
            return;
        }

        // 每秒刷新一次隐身；无粒子、无图标。
        if (player.tickCount % 20 == 0 || !player.hasEffect(MobEffects.INVISIBILITY)) {
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false, false));
        }
        setHidden(player, true);
        if (player.tickCount % 20 == 0) {
            clearAggro(player);
        }
    }

    public static void reveal(ServerPlayer player) {
        PocketData data = PocketHelper.getData(player);
        if (data == null || !data.isActive(GadgetType.INVISIBILITY_CLOAK)) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        long until = now + REVEAL_TICKS;
        Long current = REVEAL_UNTIL.get(player.getUUID());
        if (current == null || until > current) {
            REVEAL_UNTIL.put(player.getUUID(), until);
        }
        player.removeEffect(MobEffects.INVISIBILITY);
        setHidden(player, false);
        PocketHelper.feedback(player, "message.futuregadgets.cloak_revealed", false);
    }

    public static boolean isHidden(ServerPlayer player) {
        return HIDDEN.contains(player.getUUID());
    }

    private static void setHidden(ServerPlayer player, boolean hidden) {
        UUID uuid = player.getUUID();
        boolean changed = hidden ? HIDDEN.add(uuid) : HIDDEN.remove(uuid);
        if (changed) {
            ModNetwork.sendToTrackingAndSelf(player,
                    new PlayerGadgetStatePacket(uuid, GadgetType.INVISIBILITY_CLOAK.id(), hidden));
        }
    }

    private static void applyHidden(ServerPlayer player, boolean hidden) {
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false, false));
        setHidden(player, hidden);
    }

    private static void deactivate(ServerPlayer player, PocketData data, boolean message) {
        data.clearActive(GadgetType.INVISIBILITY_CLOAK);
        PocketHelper.save(player, data);
        PocketHelper.sync(player);
        player.removeEffect(MobEffects.INVISIBILITY);
        REVEAL_UNTIL.remove(player.getUUID());
        setHidden(player, false);
        if (message) {
            PocketHelper.feedback(player, "message.futuregadgets.cloak_off", true);
            ServerLevel level = player.serverLevel();
            level.sendParticles(player, ParticleTypes.CLOUD, true,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    16, 0.4D, 0.7D, 0.4D, 0.02D);
        }
    }

    public static void clearAggro(ServerPlayer player) {
        List<Mob> mobs = player.serverLevel().getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(40.0D),
                mob -> mob.getTarget() == player);
        for (Mob mob : mobs) {
            if (CommonEvents.isBoss(mob) || CommonEvents.isProvoked(player, mob)) {
                continue;
            }
            mob.setTarget(null);
            mob.setLastHurtMob(null);
            mob.setLastHurtByMob(null);
            mob.getNavigation().stop();
            mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }
    }

    public static void clear(ServerPlayer player) {
        UUID uuid = player.getUUID();
        boolean hadCloak = REVEAL_UNTIL.remove(uuid) != null | HIDDEN.remove(uuid);
        if (hadCloak) {
            player.removeEffect(MobEffects.INVISIBILITY);
        }
    }

    public static void clearIfCloaked(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (HIDDEN.contains(uuid) || REVEAL_UNTIL.containsKey(uuid)) {
            clear(player);
        }
    }

    public static void clearAll() {
        REVEAL_UNTIL.clear();
        HIDDEN.clear();
    }
}
