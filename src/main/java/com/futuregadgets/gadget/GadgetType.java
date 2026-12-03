package com.futuregadgets.gadget;

import com.futuregadgets.FutureGadgets;

import org.jetbrains.annotations.Nullable;

public enum GadgetType {
    BAMBOO_COPTER("bamboo_copter", 0, 0, true),
    AIR_CANNON("air_cannon", 20, 20, false),
    STONE_HAT("stone_hat", 0, 0, true),
    TIME_CLOTH("time_cloth", 100, 200, false),
    FLOATING_PILL("floating_pill", 100, 400, false),
    MOMOTARO_DANGO("momotaro_dango", 50, 100, false),
    ADAPTATION_LIGHT("adaptation_light", 150, 600, false),
    RESTORATION_LIGHT("restoration_light", 200, 600, false),
    BARRIER_BALL("barrier_ball", 150, 0, false);

    private final String id;
    private final int energyCost;
    private final int cooldownTicks;
    private final boolean toggle;

    GadgetType(String id, int energyCost, int cooldownTicks, boolean toggle) {
        this.id = id;
        this.energyCost = energyCost;
        this.cooldownTicks = cooldownTicks;
        this.toggle = toggle;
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
