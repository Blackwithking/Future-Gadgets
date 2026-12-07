package com.futuregadgets.pocket;

import com.futuregadgets.gadget.GadgetType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class FlightHelper {
    private static final Set<UUID> GRANTED = new HashSet<>();
    private static final Set<UUID> ENABLED = new HashSet<>();
    private static final Set<UUID> CHECKED = new HashSet<>();

    private FlightHelper() {
    }

    public static void tick(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (!CHECKED.contains(uuid)) {
            PocketData initial = PocketHelper.getData(player);
            if (initial == null) {
                revoke(player);
                return;
            }
            CHECKED.add(uuid);
            if (initial.isActive(GadgetType.BAMBOO_COPTER)) {
                ENABLED.add(uuid);
            }
        }
        if (!ENABLED.contains(uuid)) {
            revoke(player);
            return;
        }

        PocketData data = PocketHelper.getData(player);
        boolean active = data != null && data.isActive(GadgetType.BAMBOO_COPTER);
        if (!active) {
            ENABLED.remove(uuid);
            revoke(player);
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        if (data.getEnergy() <= 0) {
            deactivate(player, data, true);
            return;
        }

        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            GRANTED.add(player.getUUID());
            player.onUpdateAbilities();
        }

        if (player.getAbilities().flying) {
            if (!data.spendEnergy(1)) {
                deactivate(player, data, true);
            } else {
                // Each drain must be persisted; otherwise the next tick re-reads
                // stale NBT and silently discards the energy spent this tick.
                PocketHelper.save(player, data);
                if (player.tickCount % 20 == 0) {
                    PocketHelper.sync(player);
                }
            }
        }
    }

    private static void deactivate(ServerPlayer player, PocketData data, boolean slowFall) {
        ENABLED.remove(player.getUUID());
        data.clearActive(GadgetType.BAMBOO_COPTER);
        PocketHelper.save(player, data);
        PocketHelper.sync(player);
        revoke(player);
        if (slowFall) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false, true));
        }
        PocketHelper.feedback(player, "message.futuregadgets.copter_empty", false);
    }

    public static void setEnabled(ServerPlayer player, boolean enabled) {
        CHECKED.add(player.getUUID());
        if (enabled) {
            ENABLED.add(player.getUUID());
        } else {
            ENABLED.remove(player.getUUID());
        }
    }

    public static void revoke(ServerPlayer player) {
        if (GRANTED.remove(player.getUUID())) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }

    public static void clear(UUID uuid) {
        GRANTED.remove(uuid);
        ENABLED.remove(uuid);
        CHECKED.remove(uuid);
    }

    public static void clearAll() {
        GRANTED.clear();
        ENABLED.clear();
        CHECKED.clear();
    }
}
