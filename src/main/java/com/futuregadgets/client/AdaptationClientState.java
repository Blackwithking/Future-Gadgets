package com.futuregadgets.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 客户端记录本地玩家的适应灯是否激活。
 * 用于在泡岩浆时抹掉客户端本地点燃的火焰（服务端清火管不到客户端 overlay）。
 */
@OnlyIn(Dist.CLIENT)
public final class AdaptationClientState {
    private static boolean active;

    private AdaptationClientState() {
    }

    public static boolean active() {
        return active;
    }

    public static void setActive(boolean value) {
        active = value;
    }
}
