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
    CLOUD_MAKER("cloud_maker", 80, 100, false, false, null, false),
    // 0.3.4 原著考据新增 10 件（条目依据 GADGET_CANDIDATES.md）
    WEATHER_BOX("weather_box", 100, 100, false, false, null, false),
    ANYWHERE_FAUCET("anywhere_faucet", 30, 20, false, false, null, false),
    FLOWER_BLOOMING_ASH("flower_blooming_ash", 100, 200, false, false, null, false),
    FETCHING_BAG("fetching_bag", 50, 100, false, false, null, false),
    LOST_ITEM_ROD("lost_item_rod", 40, 100, false, false, null, false),
    SHOCK_GUN("shock_gun", 60, 100, false, false, null, false),
    XRAY_GLASSES("xray_glasses", 50, 0, true, false, null, false),
    EFFICIENCY_PILL("efficiency_pill", 100, 600, false, false, null, false),
    MEMORY_BREAD("memory_bread", 50, 200, false, false, null, false),
    TRAMPOLINE_SPRAY("trampoline_spray", 80, 200, false, false, null, false),
    // 0.3.6 原著考据新增 20 件（条目依据 GADGET_CANDIDATES.md §5）
    FEATHER_GOGGLES("feather_goggles", 50, 0, true, false, null, false),
    TOILET_PAPER_FLIGHT("toilet_paper_flight", 60, 0, true, false, null, false),
    BALANCE_SKATES("balance_skates", 50, 0, true, false, null, false),
    CHAMELEON_TEA("chameleon_tea", 100, 600, false, false, null, false),
    MONSTER_HAT("monster_hat", 80, 600, false, false, null, false),
    ANIMAL_FINGER_CAPS("animal_finger_caps", 80, 400, false, false, null, false),
    CHAMPION_GLOVE("champion_glove", 120, 600, false, false, null, false),
    REPAIR_BAND("repair_band", 150, 200, false, false, null, false),
    POWER_PICKAXE("power_pickaxe", 100, 400, false, false, null, false),
    LUCKY_CHARM("lucky_charm", 100, 600, false, false, null, false),
    PREMONITION_ANTENNA("premonition_antenna", 80, 600, false, false, null, false),
    TREASURE_PAPER("treasure_paper", 40, 200, false, false, null, false),
    MINI_RAIN_CLOUD("mini_rain_cloud", 80, 200, false, false, null, false),
    ESKIMO_EXTRACT("eskimo_extract", 60, 600, false, false, null, false),
    KARAOKE_KING("karaoke_king", 30, 600, false, false, null, false),
    ABILITY_CASSETTE("ability_cassette", 100, 1200, false, false, null, false),
    FORGET_STICK("forget_stick", 60, 200, false, false, null, false),
    AGE_ROPE("age_rope", 50, 100, false, false, null, false),
    PENCIL_MISSILE("pencil_missile", 100, 100, false, false, null, false),
    DATE_WATCH("date_watch", 50, 400, false, false, null, false);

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
