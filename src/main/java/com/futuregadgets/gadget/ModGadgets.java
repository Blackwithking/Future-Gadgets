package com.futuregadgets.gadget;

import com.futuregadgets.gadget.impl.AdaptationLightGadget;
import com.futuregadgets.gadget.impl.AirCannonGadget;
import com.futuregadgets.gadget.impl.AnywhereDoorGadget;
import com.futuregadgets.gadget.impl.BambooCopterGadget;
import com.futuregadgets.gadget.impl.BambooHorseGadget;
import com.futuregadgets.gadget.impl.BarrierBallGadget;
import com.futuregadgets.gadget.impl.CloudMakerGadget;
import com.futuregadgets.gadget.impl.FloatingPillGadget;
import com.futuregadgets.gadget.impl.InvisibilityCloakGadget;
import com.futuregadgets.gadget.impl.MomotaroDangoGadget;
import com.futuregadgets.gadget.impl.RestorationLightGadget;
import com.futuregadgets.gadget.impl.StoneHatGadget;
import com.futuregadgets.gadget.impl.TimeClothGadget;
import com.futuregadgets.gadget.impl.TrackingBadgeGadget;

/**
 * 道具实现注册入口。
 * Wave 2 将在 {@link #registerAll()} 中注册全部 14 件道具实现。
 */
public final class ModGadgets {
    private ModGadgets() {
    }

    /** 注册全部道具实现;Wave 2 填充(见 .omo/plans/gadget-framework.md)。 */
    public static void registerAll() {
        // 按 GadgetType 枚举声明顺序注册全部 14 件道具实现
        GadgetRegistry.register(GadgetType.BAMBOO_COPTER, new BambooCopterGadget());
        GadgetRegistry.register(GadgetType.AIR_CANNON, new AirCannonGadget());
        GadgetRegistry.register(GadgetType.STONE_HAT, new StoneHatGadget());
        GadgetRegistry.register(GadgetType.TIME_CLOTH, new TimeClothGadget());
        GadgetRegistry.register(GadgetType.FLOATING_PILL, new FloatingPillGadget());
        GadgetRegistry.register(GadgetType.MOMOTARO_DANGO, new MomotaroDangoGadget());
        GadgetRegistry.register(GadgetType.ADAPTATION_LIGHT, new AdaptationLightGadget());
        GadgetRegistry.register(GadgetType.RESTORATION_LIGHT, new RestorationLightGadget());
        GadgetRegistry.register(GadgetType.BARRIER_BALL, new BarrierBallGadget());
        GadgetRegistry.register(GadgetType.ANYWHERE_DOOR, new AnywhereDoorGadget());
        GadgetRegistry.register(GadgetType.BAMBOO_HORSE, new BambooHorseGadget());
        GadgetRegistry.register(GadgetType.INVISIBILITY_CLOAK, new InvisibilityCloakGadget());
        GadgetRegistry.register(GadgetType.TRACKING_BADGE, new TrackingBadgeGadget());
        GadgetRegistry.register(GadgetType.CLOUD_MAKER, new CloudMakerGadget());
    }
}
