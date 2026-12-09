package com.futuregadgets.registry;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.block.entity.AnywhereDoorBlockEntity;
import com.futuregadgets.block.entity.FaucetBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, FutureGadgets.MOD_ID);

    public static final RegistryObject<BlockEntityType<AnywhereDoorBlockEntity>> ANYWHERE_DOOR =
            BLOCK_ENTITIES.register("anywhere_door",
                    () -> BlockEntityType.Builder.of(AnywhereDoorBlockEntity::new,
                            ModBlocks.ANYWHERE_DOOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<FaucetBlockEntity>> FAUCET =
            BLOCK_ENTITIES.register("faucet_block",
                    () -> BlockEntityType.Builder.of(FaucetBlockEntity::new,
                            ModBlocks.FAUCET_BLOCK.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
