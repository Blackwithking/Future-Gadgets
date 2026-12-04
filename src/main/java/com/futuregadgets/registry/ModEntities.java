package com.futuregadgets.registry;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.entity.BambooHorseEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, FutureGadgets.MOD_ID);

    public static final RegistryObject<EntityType<BambooHorseEntity>> BAMBOO_HORSE =
            ENTITIES.register("bamboo_horse", () -> EntityType.Builder
                    .of(BambooHorseEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 3.5F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(FutureGadgets.MOD_ID, "bamboo_horse").toString()));

    private ModEntities() {
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
    }

    @SubscribeEvent
    public static void onAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(BAMBOO_HORSE.get(), BambooHorseEntity.createAttributes().build());
    }
}
