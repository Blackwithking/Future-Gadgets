package com.futuregadgets.pocket;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.FeedbackPacket;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.SyncPocketPacket;
import com.futuregadgets.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public final class PocketHelper {
    private PocketHelper() {
    }

    public static ItemStack findPocket(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.FOUR_DIMENSIONAL_POCKET.get())) {
                return stack;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(ModItems.FOUR_DIMENSIONAL_POCKET.get())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    public static PocketData getData(Player player) {
        ItemStack pocket = findPocket(player);
        return pocket.isEmpty() ? null : PocketData.get(pocket);
    }

    public static boolean isBoundTo(Player player, PocketData data) {
        UUID owner = data.getOwner();
        if (owner == null) {
            data.setOwner(player.getUUID());
            return true;
        }
        return owner.equals(player.getUUID());
    }

    public static boolean isUnlocked(Player player, GadgetType type) {
        PocketData data = getData(player);
        return data != null && data.isUnlocked(type);
    }

    public static boolean isActive(Player player, GadgetType type) {
        PocketData data = getData(player);
        return data != null && data.isActive(type);
    }

    public static int getEnergy(Player player) {
        PocketData data = getData(player);
        return data == null ? 0 : data.getEnergy();
    }

    public static void save(Player player, PocketData data) {
        ItemStack pocket = findPocket(player);
        if (!pocket.isEmpty()) {
            data.save(pocket);
        }
    }

    public static void sync(ServerPlayer player) {
        ItemStack pocket = findPocket(player);
        if (pocket.isEmpty()) {
            return;
        }
        PocketData data = PocketData.get(pocket);
        ModNetwork.sendToPlayer(player, SyncPocketPacket.from(data, player.serverLevel().getGameTime()));
    }

    public static void feedback(ServerPlayer player, String messageKey, boolean success) {
        ModNetwork.sendToPlayer(player, new FeedbackPacket(messageKey, success));
    }

    public static boolean selectGadget(ServerPlayer player, GadgetType type) {
        ItemStack pocket = findPocket(player);
        if (pocket.isEmpty()) {
            feedback(player, "message.futuregadgets.no_pocket", false);
            return false;
        }
        PocketData data = PocketData.get(pocket);
        if (!isBoundTo(player, data)) {
            feedback(player, "message.futuregadgets.not_owner", false);
            return false;
        }
        if (!player.isCreative() && !player.isSpectator() && !data.isUnlocked(type)) {
            feedback(player, "message.futuregadgets.locked", false);
            return false;
        }
        if (!data.isSelected(type)) {
            data.setSelected(type);
            data.save(pocket);
            sync(player);
        }
        return true;
    }

    public static boolean useGadget(ServerPlayer player, GadgetType type) {
        ItemStack pocket = findPocket(player);
        if (pocket.isEmpty()) {
            feedback(player, "message.futuregadgets.no_pocket", false);
            return false;
        }

        PocketData data = PocketData.get(pocket);
        if (!isBoundTo(player, data)) {
            feedback(player, "message.futuregadgets.not_owner", false);
            return false;
        }
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.isUnlocked(type)) {
            feedback(player, "message.futuregadgets.locked", false);
            return false;
        }

        if (!data.isSelected(type)) {
            data.setSelected(type);
            data.save(pocket);
            sync(player);
        }

        long now = player.serverLevel().getGameTime();
        if (!creative && data.getCooldownRemaining(type, now) > 0) {
            feedback(player, "message.futuregadgets.cooldown", false);
            return false;
        }

        boolean success = switch (type) {
            case BAMBOO_COPTER, STONE_HAT -> GadgetUseHandler.toggleHead(player, data, type);
            case AIR_CANNON -> GadgetUseHandler.airCannon(player, data, now);
            case TIME_CLOTH -> GadgetUseHandler.timeCloth(player, data, now);
            case FLOATING_PILL -> GadgetUseHandler.floatingPill(player, data, now);
            case MOMOTARO_DANGO -> GadgetUseHandler.momotaroDango(player, data, now);
            case ADAPTATION_LIGHT -> GadgetUseHandler.adaptationLight(player, data, now);
            case RESTORATION_LIGHT -> GadgetUseHandler.restorationLight(player, data, now);
            case BARRIER_BALL -> GadgetUseHandler.barrierBall(player, data, now);
            case ANYWHERE_DOOR -> GadgetUseHandler.anywhereDoor(player, data, now);
            case BAMBOO_HORSE -> GadgetUseHandler.bambooHorse(player, data, now);
            case INVISIBILITY_CLOAK -> GadgetUseHandler.invisibilityCloak(player, data);
            case TRACKING_BADGE -> GadgetUseHandler.trackingBadge(player, data, now);
            case CLOUD_MAKER -> GadgetUseHandler.cloudMaker(player, data, now);
        };

        if (success) {
            if (type != GadgetType.INVISIBILITY_CLOAK) {
                CloakManager.reveal(player);
            }
            data.setSelected(type);
            data.save(pocket);
            sync(player);
        }
        return success;
    }

    public static boolean unlockFromItem(ServerPlayer player, GadgetType type) {
        ItemStack pocket = findPocket(player);
        if (pocket.isEmpty()) {
            feedback(player, "message.futuregadgets.no_pocket", false);
            return false;
        }

        PocketData data = PocketData.get(pocket);
        if (!isBoundTo(player, data)) {
            feedback(player, "message.futuregadgets.not_owner", false);
            return false;
        }

        if (data.isUnlocked(type)) {
            data.addEnergy(500);
        } else {
            data.unlock(type);
        }
        data.save(pocket);
        sync(player);
        feedback(player, "message.futuregadgets.unlocked", true);
        return true;
    }
}
