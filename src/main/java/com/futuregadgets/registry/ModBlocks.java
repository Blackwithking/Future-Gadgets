package com.futuregadgets.registry;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.block.AnywhereDoorBlock;
import com.futuregadgets.block.CloudBlock;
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

    private ModBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
