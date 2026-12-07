package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.BambooHorseManager;

/**
 * 竹马:召唤/收回/骑乘逻辑全部在 {@link BambooHorseManager} 内部,
 * 本类仅保留一行委托。
 * 竹马引用存于 persistentData,跨死亡由 CommonEvents 克隆事件直接 copyRefs 保留(Wave 3 维持直呼,与仇恨事件同等处理)。
 */
public final class BambooHorseGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.BAMBOO_HORSE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        return BambooHorseManager.summon(ctx.player(), ctx.data(), ctx.now());
    }
}
