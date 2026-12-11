package com.futuregadgets.gadget;

import com.futuregadgets.gadget.impl.AdaptationLightGadget;
import com.futuregadgets.gadget.impl.AbilityCassetteGadget;
import com.futuregadgets.gadget.impl.AgeRopeGadget;
import com.futuregadgets.gadget.impl.AirCannonGadget;
import com.futuregadgets.gadget.impl.AnimalFingerCapsGadget;
import com.futuregadgets.gadget.impl.AnywhereDoorGadget;
import com.futuregadgets.gadget.impl.AnywhereFaucetGadget;
import com.futuregadgets.gadget.impl.BalanceSkatesGadget;
import com.futuregadgets.gadget.impl.BambooCopterGadget;
import com.futuregadgets.gadget.impl.BambooHorseGadget;
import com.futuregadgets.gadget.impl.BarrierBallGadget;
import com.futuregadgets.gadget.impl.ChameleonTeaGadget;
import com.futuregadgets.gadget.impl.ChampionGloveGadget;
import com.futuregadgets.gadget.impl.CloudMakerGadget;
import com.futuregadgets.gadget.impl.DateWatchGadget;
import com.futuregadgets.gadget.impl.EfficiencyPillGadget;
import com.futuregadgets.gadget.impl.EskimoExtractGadget;
import com.futuregadgets.gadget.impl.FeatherGogglesGadget;
import com.futuregadgets.gadget.impl.FetchingBagGadget;
import com.futuregadgets.gadget.impl.FloatingPillGadget;
import com.futuregadgets.gadget.impl.FlowerBloomingAshGadget;
import com.futuregadgets.gadget.impl.ForgetStickGadget;
import com.futuregadgets.gadget.impl.InvisibilityCloakGadget;
import com.futuregadgets.gadget.impl.KaraokeKingGadget;
import com.futuregadgets.gadget.impl.LostItemRodGadget;
import com.futuregadgets.gadget.impl.LuckyCharmGadget;
import com.futuregadgets.gadget.impl.MemoryBreadGadget;
import com.futuregadgets.gadget.impl.MiniRainCloudGadget;
import com.futuregadgets.gadget.impl.MomotaroDangoGadget;
import com.futuregadgets.gadget.impl.MonsterHatGadget;
import com.futuregadgets.gadget.impl.PencilMissileGadget;
import com.futuregadgets.gadget.impl.PowerPickaxeGadget;
import com.futuregadgets.gadget.impl.PremonitionAntennaGadget;
import com.futuregadgets.gadget.impl.RepairBandGadget;
import com.futuregadgets.gadget.impl.RestorationLightGadget;
import com.futuregadgets.gadget.impl.ShockGunGadget;
import com.futuregadgets.gadget.impl.StoneHatGadget;
import com.futuregadgets.gadget.impl.TimeClothGadget;
import com.futuregadgets.gadget.impl.ToiletPaperFlightGadget;
import com.futuregadgets.gadget.impl.TrackingBadgeGadget;
import com.futuregadgets.gadget.impl.TrampolineSprayGadget;
import com.futuregadgets.gadget.impl.TreasurePaperGadget;
import com.futuregadgets.gadget.impl.WeatherBoxGadget;
import com.futuregadgets.gadget.impl.XrayGlassesGadget;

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
        // 0.3.4 原著考据新增 10 件
        GadgetRegistry.register(GadgetType.WEATHER_BOX, new WeatherBoxGadget());
        GadgetRegistry.register(GadgetType.ANYWHERE_FAUCET, new AnywhereFaucetGadget());
        GadgetRegistry.register(GadgetType.FLOWER_BLOOMING_ASH, new FlowerBloomingAshGadget());
        GadgetRegistry.register(GadgetType.FETCHING_BAG, new FetchingBagGadget());
        GadgetRegistry.register(GadgetType.LOST_ITEM_ROD, new LostItemRodGadget());
        GadgetRegistry.register(GadgetType.SHOCK_GUN, new ShockGunGadget());
        GadgetRegistry.register(GadgetType.XRAY_GLASSES, new XrayGlassesGadget());
        GadgetRegistry.register(GadgetType.EFFICIENCY_PILL, new EfficiencyPillGadget());
        GadgetRegistry.register(GadgetType.MEMORY_BREAD, new MemoryBreadGadget());
        GadgetRegistry.register(GadgetType.TRAMPOLINE_SPRAY, new TrampolineSprayGadget());
        // 0.3.6 原著考据新增 20 件
        GadgetRegistry.register(GadgetType.FEATHER_GOGGLES, new FeatherGogglesGadget());
        GadgetRegistry.register(GadgetType.TOILET_PAPER_FLIGHT, new ToiletPaperFlightGadget());
        GadgetRegistry.register(GadgetType.BALANCE_SKATES, new BalanceSkatesGadget());
        GadgetRegistry.register(GadgetType.CHAMELEON_TEA, new ChameleonTeaGadget());
        GadgetRegistry.register(GadgetType.MONSTER_HAT, new MonsterHatGadget());
        GadgetRegistry.register(GadgetType.ANIMAL_FINGER_CAPS, new AnimalFingerCapsGadget());
        GadgetRegistry.register(GadgetType.CHAMPION_GLOVE, new ChampionGloveGadget());
        GadgetRegistry.register(GadgetType.REPAIR_BAND, new RepairBandGadget());
        GadgetRegistry.register(GadgetType.POWER_PICKAXE, new PowerPickaxeGadget());
        GadgetRegistry.register(GadgetType.LUCKY_CHARM, new LuckyCharmGadget());
        GadgetRegistry.register(GadgetType.PREMONITION_ANTENNA, new PremonitionAntennaGadget());
        GadgetRegistry.register(GadgetType.TREASURE_PAPER, new TreasurePaperGadget());
        GadgetRegistry.register(GadgetType.MINI_RAIN_CLOUD, new MiniRainCloudGadget());
        GadgetRegistry.register(GadgetType.ESKIMO_EXTRACT, new EskimoExtractGadget());
        GadgetRegistry.register(GadgetType.KARAOKE_KING, new KaraokeKingGadget());
        GadgetRegistry.register(GadgetType.ABILITY_CASSETTE, new AbilityCassetteGadget());
        GadgetRegistry.register(GadgetType.FORGET_STICK, new ForgetStickGadget());
        GadgetRegistry.register(GadgetType.AGE_ROPE, new AgeRopeGadget());
        GadgetRegistry.register(GadgetType.PENCIL_MISSILE, new PencilMissileGadget());
        GadgetRegistry.register(GadgetType.DATE_WATCH, new DateWatchGadget());
    }
}
