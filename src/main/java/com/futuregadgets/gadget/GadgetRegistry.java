package com.futuregadgets.gadget;

import com.futuregadgets.FutureGadgets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * GadgetType → Gadget 实现的静态注册表。
 * Wave 1 框架迁移期注册表为空,由 {@link ModGadgets#registerAll()} 在后续 wave 填充。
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

    /** 注册表是否为空(Wave 1 迁移期自检短路用)。 */
    public static boolean isEmpty() {
        return GADGETS.isEmpty();
    }

    /**
     * 一致性自检:校验每个 GadgetType 都有注册且 type() 匹配的实现。
     * Wave 1 注册表为空时仅警告并短路返回;
     * todo 13 会把这条 warn 路径升级为硬失败。
     */
    public static void selfCheck() {
        if (GADGETS.isEmpty()) {
            FutureGadgets.LOGGER.warn("GadgetRegistry 为空,跳过一致性自检(框架迁移期)");
            return;
        }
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
