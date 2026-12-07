package com.futuregadgets.gadget;

import com.futuregadgets.FutureGadgets;

import org.jetbrains.annotations.Nullable;

public enum GadgetType {
    BAMBOO_COPTER("bamboo_copter", 0, 0, true, false, "head", false),
    AIR_CANNON("air_cannon", 20, 20, false, false, null, false),
    STONE_HAT("stone_hat", 0, 0, true, false, "head", false),
    TIME_CLOTH("time_cloth", 100, 200, false, false, null, false),
    FLOATING_PILL("floating_pill", 100, 100, false, false, null, false),
    MOMOTARO_DANGO("momotaro_dango", 50, 100, false, false, null, false),
    ADAPTATION_LIGHT("adaptation_light", 150, 600, false, false, null, false),
    RESTORATION_LIGHT("restoration_light", 200, 600, false, false, null, false),
    BARRIER_BALL("barrier_ball", 150, 0, false, false, null, true),
    ANYWHERE_DOOR("anywhere_door", 100, 20, false, false, null, false),
    BAMBOO_HORSE("bamboo_horse", 150, 100, false, false, null, false),
    INVISIBILITY_CLOAK("invisibility_cloak", 50, 0, true, false, null, false),
    TRACKING_BADGE("tracking_badge", 50, 100, false, false, null, false),
    CLOUD_MAKER("cloud_maker", 80, 100, false, false, null, false);

    private final String id;
    private final int energyCost;
    private final int cooldownTicks;
    private final boolean toggle;
    /** 危险道具标记(影响使用确认等逻辑),当前全部为 false。 */
    private final boolean dangerous;
    /** 互斥组:同组激活状态互斥(如竹蜻蜓/石头帽的"head"组),无互斥为 null。 */
    @Nullable
    private final String exclusiveGroup;
    /** 使用时是否打开过滤 GUI(当前仅壁垒球)。 */
    private final boolean opensFilterGui;

    GadgetType(String id, int energyCost, int cooldownTicks, boolean toggle,
               boolean dangerous, @Nullable String exclusiveGroup, boolean opensFilterGui) {
        this.id = id;
        this.energyCost = energyCost;
        this.cooldownTicks = cooldownTicks;
        this.toggle = toggle;
        this.dangerous = dangerous;
        this.exclusiveGroup = exclusiveGroup;
        this.opensFilterGui = opensFilterGui;
    }

    public String id() {
        return id;
    }

    public int energyCost() {
        return energyCost;
    }

    public int cooldownTicks() {
        return cooldownTicks;
    }

    public boolean toggle() {
        return toggle;
    }

    public boolean dangerous() {
        return dangerous;
    }

    @Nullable
    public String exclusiveGroup() {
        return exclusiveGroup;
    }

    public boolean opensFilterGui() {
        return opensFilterGui;
    }

    public String translationKey() {
        return "gadget." + FutureGadgets.MOD_ID + "." + id;
    }

    public String usageKey() {
        return "tooltip." + FutureGadgets.MOD_ID + "." + id + ".usage";
    }

    @Nullable
    public static GadgetType byId(String id) {
        for (GadgetType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }
}
