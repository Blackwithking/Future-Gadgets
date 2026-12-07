package com.futuregadgets.gadget;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 背包物品修复工具：从 GadgetUseHandler 抽出的纯静态耐久修复逻辑。
 */
public final class InventoryRepair {
    private InventoryRepair() {
    }

    public static boolean isDamaged(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem() && stack.getDamageValue() > 0;
    }

    public static boolean repair(ItemStack stack) {
        if (!isDamaged(stack)) {
            return false;
        }
        int amount = Math.max(1, stack.getMaxDamage() / 20);
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - amount));
        return true;
    }

    public static int countDamagedItems(ServerPlayer player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (isDamaged(stack)) {
                count++;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (isDamaged(stack)) {
                count++;
            }
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (isDamaged(stack)) {
                count++;
            }
        }
        return count;
    }

    public static int repairAllItems(ServerPlayer player) {
        int repaired = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (repair(stack)) {
                repaired++;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (repair(stack)) {
                repaired++;
            }
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (repair(stack)) {
                repaired++;
            }
        }
        return repaired;
    }
}
