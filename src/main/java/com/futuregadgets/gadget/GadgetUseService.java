package com.futuregadgets.gadget;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.server.level.ServerPlayer;

/**
 * 统一使用管线(并行实现,当前未接线):逐句复刻 {@code PocketHelper.useGadget}
 * 的服务端语义,但把结尾的 switch 分发替换为 {@link GadgetRegistry} 查表分发。
 * Wave 2 各道具实现注册进注册表后,由后续 todo 把调用方切换到本服务,
 * 切换前运行时行为零变化。
 */
public final class GadgetUseService {
    private GadgetUseService() {
    }

    /**
     * 使用一件口袋道具(服务端权威)。
     * 语义与 {@code PocketHelper.useGadget} 完全一致:
     * 取口袋 → 归属校验 → 解锁校验 → 先选中 → 冷却校验 → 分发执行 →
     * 成功后跨道具回调并落盘选中状态。
     */
    public static boolean useGadget(ServerPlayer player, GadgetType type) {
        PocketData data = PocketHelper.getData(player);
        if (data == null) {
            PocketHelper.feedback(player, "message.futuregadgets.no_pocket", false);
            return false;
        }
        if (!PocketHelper.isBoundTo(player, data)) {
            PocketHelper.feedback(player, "message.futuregadgets.not_owner", false);
            return false;
        }
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.isUnlocked(type)) {
            PocketHelper.feedback(player, "message.futuregadgets.locked", false);
            return false;
        }
        // §2.3 判定:被黑名单/白名单/每道具开关禁用的道具一律不可使用(§2.4 玩法层不存在),
        // 创造模式也不放行——"禁用"对全体玩家生效。
        if (!GadgetConfig.isEnabled(type)) {
            PocketHelper.feedback(player, "message.futuregadgets.gadget_disabled", false);
            return false;
        }

        // 保持原版“先选中后冷却”的行为:首次使用成功时可能会把选中状态写两次,
        // 但能避免后续检查失败时改变玩家已选中的道具。
        if (!data.isSelected(type)) {
            data.setSelected(type);
            PocketHelper.save(player, data);
            PocketHelper.sync(player);
        }

        long now = player.serverLevel().getGameTime();
        if (!creative && data.getCooldownRemaining(type, now) > 0) {
            PocketHelper.feedback(player, "message.futuregadgets.cooldown", false);
            return false;
        }

        Gadget gadget = GadgetRegistry.get(type);
        if (gadget == null) {
            // 启动期 selfCheck 保证 Wave 2 之后注册表完整,
            // 走到这里说明不变量被破坏,应大声失败而不是静默跳过。
            FutureGadgets.LOGGER.error("GadgetUseService: 道具实现未注册: {}", type.id());
            throw new IllegalStateException("GadgetUseService: 道具实现未注册: " + type.id());
        }

        boolean success = gadget.onUse(new GadgetContext(player, data, type, now));
        if (success) {
            // 对应原版 `if (type != INVISIBILITY_CLOAK) CloakManager.reveal(player)` 钩子:
            // Wave 2 隐身斗篷注册后,其 onAnyGadgetUsed 将承担“使用其它道具时显形”的职责,
            // 其余道具的 onAnyGadgetUsed 默认空操作,整体行为与原版一致。
            for (Gadget other : GadgetRegistry.all()) {
                if (other != gadget) {
                    other.onAnyGadgetUsed(player);
                }
            }
            data.setSelected(type);
            PocketHelper.save(player, data);
            PocketHelper.sync(player);
        }
        return success;
    }
}
