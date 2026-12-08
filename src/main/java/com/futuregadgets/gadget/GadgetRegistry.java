package com.futuregadgets.gadget;

import com.futuregadgets.FutureGadgets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * GadgetType → Gadget 实现的静态注册表。
 * 注册表由 {@link ModGadgets#registerAll()} 在模组构造器内填充。
 */
public final class GadgetRegistry {
    private static final Map<GadgetType, Gadget> GADGETS = new EnumMap<>(GadgetType.class);

    private GadgetRegistry() {
    }

    /** 注册道具实现,同类型重复注册时后者覆盖前者。 */
    public static void register(GadgetType type, Gadget gadget) {
        GADGETS.put(type, gadget);
    }

    /** 按类型取道具实现,未注册时返回 null。 */
    public static Gadget get(GadgetType type) {
        return GADGETS.get(type);
    }

    /** 全部已注册道具。 */
    public static Iterable<Gadget> all() {
        return Collections.unmodifiableCollection(GADGETS.values());
    }

    /** 已注册道具中有持续状态的子集({@link StatefulGadget} 实例)。 */
    public static Iterable<StatefulGadget> stateful() {
        List<StatefulGadget> result = new ArrayList<>();
        for (Gadget gadget : GADGETS.values()) {
            if (gadget instanceof StatefulGadget stateful) {
                result.add(stateful);
            }
        }
        return result;
    }

    /**
     * 一致性自检:校验每个 GadgetType 都有注册且 type() 匹配的实现。
     * 注册表由 ModGadgets.registerAll() 在构造器内填充,为空即框架接线错误,必须快速失败:
     * 空注册表、缺实现、type() 不匹配任一情况都汇总进 problems,
     * 统一 LOGGER.error 后抛 IllegalStateException 阻止模组带病加载。
     */
    public static void selfCheck() {
        List<GadgetType> problems = new ArrayList<>();
        for (GadgetType type : GadgetType.values()) {
            Gadget gadget = GADGETS.get(type);
            if (gadget == null || gadget.type() != type) {
                problems.add(type);
            }
        }
        if (!problems.isEmpty()) {
            FutureGadgets.LOGGER.error("GadgetRegistry 一致性自检失败,以下类型缺失或 type() 不匹配: {}", problems);
            throw new IllegalStateException("GadgetRegistry 自检失败,缺失或不匹配的道具类型: " + problems);
        }
    }
}
