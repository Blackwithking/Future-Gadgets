package com.futuregadgets.registry;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.gadget.GadgetConfig;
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

    public static final RegistryObject<Item> RADAR_MAP = ITEMS.register(
            "radar_map",
            () -> new RadarMapItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> FUTURE_BATTERY = ITEMS.register(
            "future_battery",
            () -> new FutureBatteryItem(new Item.Properties())
    );

    /** 道具类型到注册对象的映射：按枚举顺序循环注册，注册名取自 GadgetType.id() */
    private static final Map<GadgetType, RegistryObject<Item>> BY_TYPE = new EnumMap<>(GadgetType.class);

    static {
        for (GadgetType type : GadgetType.values()) {
            BY_TYPE.put(type, ITEMS.register(type.id(),
                    () -> new GadgetItem(type, new Item.Properties().stacksTo(1))));
        }
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + FutureGadgets.MOD_ID))
            .icon(() -> new ItemStack(FOUR_DIMENSIONAL_POCKET.get()))
            .displayItems((parameters, output) -> {
                output.accept(FOUR_DIMENSIONAL_POCKET.get());
                // 禁用道具不出现在创造栏,配置加载后生效(§2.4 玩法层不存在;注册本身不受影响)。
                for (GadgetType type : GadgetType.values()) {
                    if (GadgetConfig.isEnabled(type)) {
                        output.accept(itemFor(type));
                    }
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
