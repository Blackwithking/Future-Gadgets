package com.futuregadgets.registry;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.item.FourDimensionalPocketItem;
import com.futuregadgets.item.FutureBatteryItem;
import com.futuregadgets.item.GadgetItem;
import com.futuregadgets.item.RadarMapItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, FutureGadgets.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FutureGadgets.MOD_ID);

    public static final RegistryObject<Item> FOUR_DIMENSIONAL_POCKET = ITEMS.register(
            "four_dimensional_pocket",
            () -> new FourDimensionalPocketItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))
    );

    public static final RegistryObject<Item> BAMBOO_COPTER = ITEMS.register(
            "bamboo_copter",
            () -> new GadgetItem(GadgetType.BAMBOO_COPTER, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> AIR_CANNON = ITEMS.register(
            "air_cannon",
            () -> new GadgetItem(GadgetType.AIR_CANNON, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> STONE_HAT = ITEMS.register(
            "stone_hat",
            () -> new GadgetItem(GadgetType.STONE_HAT, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> TIME_CLOTH = ITEMS.register(
            "time_cloth",
            () -> new GadgetItem(GadgetType.TIME_CLOTH, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> FLOATING_PILL = ITEMS.register(
            "floating_pill",
            () -> new GadgetItem(GadgetType.FLOATING_PILL, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> MOMOTARO_DANGO = ITEMS.register(
            "momotaro_dango",
            () -> new GadgetItem(GadgetType.MOMOTARO_DANGO, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> ADAPTATION_LIGHT = ITEMS.register(
            "adaptation_light",
            () -> new GadgetItem(GadgetType.ADAPTATION_LIGHT, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> RESTORATION_LIGHT = ITEMS.register(
            "restoration_light",
            () -> new GadgetItem(GadgetType.RESTORATION_LIGHT, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> BARRIER_BALL = ITEMS.register(
            "barrier_ball",
            () -> new GadgetItem(GadgetType.BARRIER_BALL, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> ANYWHERE_DOOR = ITEMS.register(
            "anywhere_door",
            () -> new GadgetItem(GadgetType.ANYWHERE_DOOR, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> BAMBOO_HORSE = ITEMS.register(
            "bamboo_horse",
            () -> new GadgetItem(GadgetType.BAMBOO_HORSE, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> INVISIBILITY_CLOAK = ITEMS.register(
            "invisibility_cloak",
            () -> new GadgetItem(GadgetType.INVISIBILITY_CLOAK, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> TRACKING_BADGE = ITEMS.register(
            "tracking_badge",
            () -> new GadgetItem(GadgetType.TRACKING_BADGE, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> CLOUD_MAKER = ITEMS.register(
            "cloud_maker",
            () -> new GadgetItem(GadgetType.CLOUD_MAKER, new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> RADAR_MAP = ITEMS.register(
            "radar_map",
            () -> new RadarMapItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> FUTURE_BATTERY = ITEMS.register(
            "future_battery",
            () -> new FutureBatteryItem(new Item.Properties())
    );

    private static final Map<GadgetType, RegistryObject<Item>> BY_TYPE = new EnumMap<>(GadgetType.class);

    static {
        BY_TYPE.put(GadgetType.BAMBOO_COPTER, BAMBOO_COPTER);
        BY_TYPE.put(GadgetType.AIR_CANNON, AIR_CANNON);
        BY_TYPE.put(GadgetType.STONE_HAT, STONE_HAT);
        BY_TYPE.put(GadgetType.TIME_CLOTH, TIME_CLOTH);
        BY_TYPE.put(GadgetType.FLOATING_PILL, FLOATING_PILL);
        BY_TYPE.put(GadgetType.MOMOTARO_DANGO, MOMOTARO_DANGO);
        BY_TYPE.put(GadgetType.ADAPTATION_LIGHT, ADAPTATION_LIGHT);
        BY_TYPE.put(GadgetType.RESTORATION_LIGHT, RESTORATION_LIGHT);
        BY_TYPE.put(GadgetType.BARRIER_BALL, BARRIER_BALL);
        BY_TYPE.put(GadgetType.ANYWHERE_DOOR, ANYWHERE_DOOR);
        BY_TYPE.put(GadgetType.BAMBOO_HORSE, BAMBOO_HORSE);
        BY_TYPE.put(GadgetType.INVISIBILITY_CLOAK, INVISIBILITY_CLOAK);
        BY_TYPE.put(GadgetType.TRACKING_BADGE, TRACKING_BADGE);
        BY_TYPE.put(GadgetType.CLOUD_MAKER, CLOUD_MAKER);
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + FutureGadgets.MOD_ID))
            .icon(() -> new ItemStack(FOUR_DIMENSIONAL_POCKET.get()))
            .displayItems((parameters, output) -> {
                output.accept(FOUR_DIMENSIONAL_POCKET.get());
                for (GadgetType type : GadgetType.values()) {
                    output.accept(itemFor(type));
                }
                output.accept(RADAR_MAP.get());
                output.accept(FUTURE_BATTERY.get());
            })
            .build());

    private ModItems() {
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
    }

    public static Item itemFor(GadgetType type) {
        return BY_TYPE.get(type).get();
    }

    public static GadgetType typeFor(ItemStack stack) {
        for (Map.Entry<GadgetType, RegistryObject<Item>> entry : BY_TYPE.entrySet()) {
            if (stack.is(entry.getValue().get())) {
                return entry.getKey();
            }
        }
        return null;
    }
}
