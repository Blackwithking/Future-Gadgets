package com.futuregadgets.pocket;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.GadgetUseService;
import com.futuregadgets.network.FeedbackPacket;
import com.futuregadgets.network.ModNetwork;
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
        return PocketService.getData(player);
    }

    @Nullable
    public static PocketData getData(Player player, ItemStack pocket) {
        return PocketService.getData(player, pocket);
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
        PocketService.save(player, data);
    }

    public static void sync(ServerPlayer player) {
        PocketService.sync(player);
    }

    public static void clear(Player player) {
        PocketService.clear(player);
    }

    public static void clearAll() {
        PocketService.clearAll();
    }

    public static void feedback(ServerPlayer player, String messageKey, boolean success) {
        ModNetwork.sendToPlayer(player, new FeedbackPacket(messageKey, success));
    }

    public static boolean selectGadget(ServerPlayer player, GadgetType type) {
        PocketData data = getData(player);
        if (data == null) {
            feedback(player, "message.futuregadgets.no_pocket", false);
            return false;
        }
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
            save(player, data);
            sync(player);
        }
        return true;
    }

    public static boolean useGadget(ServerPlayer player, GadgetType type) {
        // 使用统一管线派发(选择/冷却/能量/反馈/斗篷显形钩子均由 GadgetUseService 处理)
        return GadgetUseService.useGadget(player, type);
    }

    public static boolean unlockFromItem(ServerPlayer player, GadgetType type) {
        PocketData data = getData(player);
        if (data == null) {
            feedback(player, "message.futuregadgets.no_pocket", false);
            return false;
        }
        if (!isBoundTo(player, data)) {
            feedback(player, "message.futuregadgets.not_owner", false);
            return false;
        }

        if (data.isUnlocked(type)) {
            data.addEnergy(500);
        } else {
            data.unlock(type);
        }
        save(player, data);
        sync(player);
        feedback(player, "message.futuregadgets.unlocked", true);
        return true;
    }
}
