package com.futuregadgets.pocket;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetRegistry;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.PlayerGadgetStatePacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class UtilityStates {
    private static final int FLOAT_DURATION_TICKS = 1800;
    private static final int MAX_FLOAT_LEVEL = 8;
    private static final int ADAPTATION_DURATION_TICKS = 1200;

    private static final Map<UUID, FloatState> FLOATS = new HashMap<>();
    private static final Map<UUID, Long> ADAPTATION_UNTIL = new HashMap<>();

    private UtilityStates() {
    }

    public record FloatState(int level, double x, double y, double z, long expiresAt,
                             ResourceKey<Level> dimension) {
    }

    public static FloatState getFloat(ServerPlayer player) {
        return FLOATS.get(player.getUUID());
    }

    public static boolean isAtMaxFloat(ServerPlayer player) {
        FloatState state = FLOATS.get(player.getUUID());
        return state != null && state.level() >= MAX_FLOAT_LEVEL;
    }

    public static int startFloat(ServerPlayer player, long now) {
        UUID uuid = player.getUUID();
        FloatState current = FLOATS.get(uuid);
        if (current != null && current.level() >= MAX_FLOAT_LEVEL) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.floating_pill_max"), true);
            return current.level();
        }
        int level = current == null ? 1 : current.level() + 1;
        double baseY = current == null ? player.getY() : current.y();
        double targetY = baseY + 1.0D;
        FLOATS.put(uuid, new FloatState(level, player.getX(), targetY, player.getZ(),
                now + FLOAT_DURATION_TICKS, player.level().dimension()));
        player.setNoGravity(true);
        player.setDeltaMovement(0.0D, 0.0D, 0.0D);
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.floating_pill_used", level), true);
        return level;
    }

    public static boolean removeFloatLayer(ServerPlayer player) {
        UUID uuid = player.getUUID();
        FloatState current = FLOATS.get(uuid);
        if (current == null) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.floating_pill_not_active"), true);
            return false;
        }
        if (current.level() <= 1) {
            stopFloat(player);
            return true;
        }
        FLOATS.put(uuid, new FloatState(
                current.level() - 1,
                current.x(),
                current.y() - 1.0D,
                current.z(),
                current.expiresAt(),
                current.dimension()));
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.floating_pill_layer_removed",
                        current.level() - 1), true);
        return true;
    }

    public static void tickFloat(ServerPlayer player, long now) {
        UUID uuid = player.getUUID();
        FloatState state = FLOATS.get(uuid);
        if (state == null) {
            return;
        }
        if (!player.isAlive() || now >= state.expiresAt()
                || !player.level().dimension().equals(state.dimension())) {
            stopFloat(player);
            return;
        }

        player.setNoGravity(true);
        player.setDeltaMovement(0.0D, 0.0D, 0.0D);
        boolean moved = Math.abs(player.getX() - state.x()) > 0.02D
                || Math.abs(player.getY() - state.y()) > 0.02D
                || Math.abs(player.getZ() - state.z()) > 0.02D;
        if (moved) {
            player.setPos(state.x(), state.y(), state.z());
            player.hurtMarked = true;
            player.connection.teleport(state.x(), state.y(), state.z(),
                    player.getYRot(), player.getXRot());
        }
    }

    public static void stopFloat(ServerPlayer player) {
        if (FLOATS.remove(player.getUUID()) != null) {
            player.setNoGravity(false);
            player.setDeltaMovement(0.0D, 0.0D, 0.0D);
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, false, true));
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.floating_pill_end"), true);
        }
    }

    public static boolean isAdaptationActive(ServerPlayer player, long now) {
        Long until = ADAPTATION_UNTIL.get(player.getUUID());
        return until != null && now < until;
    }

    public static void startAdaptation(ServerPlayer player, long now) {
        ADAPTATION_UNTIL.put(player.getUUID(), now + ADAPTATION_DURATION_TICKS);
        clearAllEffects(player);
        keepAirAndFireSafe(player);
        ModNetwork.sendToPlayer(player,
                new PlayerGadgetStatePacket(player.getUUID(), GadgetType.ADAPTATION_LIGHT.id(), true));
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.adaptation_light_used"), true);
    }

    public static void tickAdaptation(ServerPlayer player, long now) {
        UUID uuid = player.getUUID();
        Long until = ADAPTATION_UNTIL.get(uuid);
        if (until == null) {
            return;
        }
        if (!player.isAlive() || now >= until) {
            ADAPTATION_UNTIL.remove(uuid);
            ModNetwork.sendToPlayer(player,
                    new PlayerGadgetStatePacket(player.getUUID(), GadgetType.ADAPTATION_LIGHT.id(), false));
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.adaptation_light_end"), true);
            return;
        }
        clearAllEffects(player);
        keepAirAndFireSafe(player);
    }

    private static void keepAirAndFireSafe(ServerPlayer player) {
        if (player.getAirSupply() < player.getMaxAirSupply()) {
            player.setAirSupply(player.getMaxAirSupply());
        }
        if (player.getRemainingFireTicks() > 0) {
            player.setRemainingFireTicks(0);
        }
    }

    private static void clearAllEffects(ServerPlayer player) {
        // 隐身斗篷实现 preservesEffect 后由注册表统一判定豁免
        for (MobEffectInstance effect : new ArrayList<>(player.getActiveEffects())) {
            boolean preserved = false;
            for (Gadget gadget : GadgetRegistry.all()) {
                if (gadget.preservesEffect(player, effect)) {
                    preserved = true;
                    break;
                }
            }
            if (preserved) {
                continue;
            }
            player.removeEffect(effect.getEffect());
        }
    }

    public static void clear(ServerPlayer player) {
        FLOATS.remove(player.getUUID());
        ADAPTATION_UNTIL.remove(player.getUUID());
        player.setNoGravity(false);
    }

    public static void clearAll() {
        FLOATS.clear();
        ADAPTATION_UNTIL.clear();
    }
}
