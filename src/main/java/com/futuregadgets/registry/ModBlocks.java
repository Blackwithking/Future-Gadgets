package com.futuregadgets.registry;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.block.AnywhereDoorBlock;
import com.futuregadgets.block.CloudBlock;
import com.futuregadgets.block.FaucetBlock;
import com.futuregadgets.block.LostItemPoolBlock;
import com.futuregadgets.block.WeatherBoxBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, FutureGadgets.MOD_ID);

    public static final RegistryObject<Block> ANYWHERE_DOOR = BLOCKS.register(
            "anywhere_door",
            () -> new AnywhereDoorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .noCollission()
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> 11))
    );

    public static final RegistryObject<Block> CLOUD = BLOCKS.register(
            "cloud",
            () -> new CloudBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.2F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .noLootTable()
                    .randomTicks())
    );

    /** 天气箱方块：用天气卡片右键切换天气。 */
    public static final RegistryObject<Block> WEATHER_BOX_BLOCK = BLOCKS.register(
            "weather_box_block",
            () -> new WeatherBoxBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.0F)
                    .sound(SoundType.METAL))
    );

    /** 万能水龙头方块：循环选择并放出任意已注册流体。 */
    public static final RegistryObject<Block> FAUCET_BLOCK = BLOCKS.register(
            "faucet_block",
            () -> new FaucetBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.5F)
                    .sound(SoundType.METAL)
                    .noOcclusion())
    );

    /** 失物钓池：失物钓竿的必需目标方块。 */
    public static final RegistryObject<Block> LOST_ITEM_POOL = BLOCKS.register(
            "lost_item_pool",
            () -> new LostItemPoolBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WATER)
                    .strength(1.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion())
    );

    private ModBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
