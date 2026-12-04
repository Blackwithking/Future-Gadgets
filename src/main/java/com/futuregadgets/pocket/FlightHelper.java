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

    private FlightHelper() {
    }

    public static void tick(ServerPlayer player) {
        PocketData data = PocketHelper.getData(player);
        boolean active = data != null && data.isActive(GadgetType.BAMBOO_COPTER);
        if (!active) {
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
            } else if (player.tickCount % 20 == 0) {
                PocketHelper.save(player, data);
                PocketHelper.sync(player);
            }
        }
    }

    private static void deactivate(ServerPlayer player, PocketData data, boolean slowFall) {
        data.clearActive(GadgetType.BAMBOO_COPTER);
        PocketHelper.save(player, data);
        PocketHelper.sync(player);
        revoke(player);
        if (slowFall) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false, true));
        }
        PocketHelper.feedback(player, "message.futuregadgets.copter_empty", false);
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
    }

    public static void clearAll() {
        GRANTED.clear();
    }
}
