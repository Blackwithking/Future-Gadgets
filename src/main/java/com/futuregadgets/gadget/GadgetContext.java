package com.futuregadgets.gadget;

import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.server.level.ServerPlayer;

/**
 * onUse 的纯值上下文:持有使用者、口袋数据、道具类型与当前时间,
 * 并集中封装能量扣除、冷却与反馈,供各道具实现复用。
 */
public final class GadgetContext {
    private final ServerPlayer player;
    private final PocketData data;
    private final long now;
    private final GadgetType type;
    /** 创造/旁观免消耗(与 PocketHelper 现有判定一致)。 */
    private final boolean creative;

    public GadgetContext(ServerPlayer player, PocketData data, GadgetType type, long now) {
        this.player = player;
        this.data = data;
        this.type = type;
        this.now = now;
        this.creative = player.isCreative() || player.isSpectator();
    }

    /**
     * 扣除能量(无参):创造/旁观模式直接成功;
     * 否则按 GadgetConfig 解析后的每道具能量配置值扣除,
     * 失败时向玩家反馈能量不足并返回 false。
     */
    public boolean spendEnergy() {
        if (creative) {
            return true;
        }
        if (!data.spendEnergy(GadgetConfig.resolvedEnergy(type))) {
            feedback("message.futuregadgets.no_energy", false);
            return false;
        }
        return true;
    }

    /** 进入冷却:创造/旁观模式跳过,冷却时长取 GadgetConfig 解析值(默认与 GadgetType 常量一致)。 */
    public void setCooldown() {
        if (creative) {
            return;
        }
        data.setCooldown(type, now + GadgetConfig.resolvedCooldown(type));
    }

    /** 向玩家播放成功/失败反馈音效与提示。 */
    public void feedback(String key, boolean success) {
        PocketHelper.feedback(player, key, success);
    }

    public ServerPlayer player() {
        return player;
    }

    public PocketData data() {
        return data;
    }

    public long now() {
        return now;
    }

    public GadgetType type() {
        return type;
    }

    public boolean creative() {
        return creative;
    }
}
