package com.futuregadgets.registry;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.gadget.GadgetConfig;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.item.FourDimensionalPocketItem;
import com.futuregadgets.item.FutureBatteryItem;
import com.futuregadgets.item.GadgetItem;
import com.futuregadgets.item.RadarMapItem;
import com.futuregadgets.item.WeatherCardItem;
import com.futuregadgets.item.WeatherKind;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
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

    // 0.3.5 方块物品：天气箱 / 万能水龙头 / 失物钓池
    public static final RegistryObject<Item> WEATHER_BOX_BLOCK_ITEM = ITEMS.register(
            "weather_box_block",
            () -> new BlockItem(com.futuregadgets.registry.ModBlocks.WEATHER_BOX_BLOCK.get(),
                    new Item.Properties())
    );
    public static final RegistryObject<Item> FAUCET_BLOCK_ITEM = ITEMS.register(
            "faucet_block",
            () -> new BlockItem(com.futuregadgets.registry.ModBlocks.FAUCET_BLOCK.get(),
                    new Item.Properties())
    );
    public static final RegistryObject<Item> LOST_ITEM_POOL_ITEM = ITEMS.register(
            "lost_item_pool",
            () -> new BlockItem(com.futuregadgets.registry.ModBlocks.LOST_ITEM_POOL.get(),
                    new Item.Properties())
    );

    // 天气卡片：右键天气箱切换对应天气，不消耗。
    public static final RegistryObject<Item> WEATHER_CARD_CLEAR = ITEMS.register(
            "weather_card_clear",
            () -> new WeatherCardItem(WeatherKind.CLEAR, new Item.Properties().stacksTo(16))
    );
    public static final RegistryObject<Item> WEATHER_CARD_RAIN = ITEMS.register(
            "weather_card_rain",
            () -> new WeatherCardItem(WeatherKind.RAIN, new Item.Properties().stacksTo(16))
    );
    public static final RegistryObject<Item> WEATHER_CARD_THUNDER = ITEMS.register(
            "weather_card_thunder",
            () -> new WeatherCardItem(WeatherKind.THUNDER, new Item.Properties().stacksTo(16))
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
                output.accept(WEATHER_BOX_BLOCK_ITEM.get());
                output.accept(FAUCET_BLOCK_ITEM.get());
                output.accept(LOST_ITEM_POOL_ITEM.get());
                output.accept(WEATHER_CARD_CLEAR.get());
                output.accept(WEATHER_CARD_RAIN.get());
                output.accept(WEATHER_CARD_THUNDER.get());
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
