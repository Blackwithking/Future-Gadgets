package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.AnywhereDoorManager;

/**
 * 任意门:使用/能量/冷却/GUI 逻辑全部在 {@link AnywhereDoorManager} 内部,
 * 本类仅保留一行委托。
 * 门引用存于 persistentData,跨死亡由 CommonEvents 克隆事件直接 copyRefs 保留(Wave 3 维持直呼,与仇恨事件同等处理)。
 */
public final class AnywhereDoorGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.ANYWHERE_DOOR;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        return AnywhereDoorManager.useDoor(ctx.player(), ctx.data(), ctx.now());
    }
}
