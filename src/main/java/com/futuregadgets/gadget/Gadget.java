package com.futuregadgets.gadget;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * 道具框架顶层接口:每件道具对应一个 {@link GadgetType} 与一个实现类。
 * 玩法逻辑全部在服务端执行,实现类不得引用客户端专属类。
 */
public interface Gadget {
    /** 该实现对应的道具类型,须与注册时的类型一致。 */
    GadgetType type();

    /**
     * 使用道具(服务端权威)。
     * 默认抛出 UnsupportedOperationException,真实道具必须覆写。
     *
     * @return true 表示使用成功(由调用方决定是否扣能量/进冷却)
     */
    default boolean onUse(GadgetContext ctx) {
        throw new UnsupportedOperationException("Gadget.onUse 未实现: " + getClass().getName());
    }

    /** 跨道具交互钩子:任意道具被使用后回调(如隐身斗篷被其它道具使用打断),默认空操作。 */
    default void onAnyGadgetUsed(ServerPlayer player) {
    }

    /** 效果豁免钩子:该道具生效期间是否保留玩家的指定效果(如适应灯清除效果时的豁免),默认不豁免。 */
    default boolean preservesEffect(ServerPlayer player, MobEffectInstance effect) {
        return false;
    }
}
