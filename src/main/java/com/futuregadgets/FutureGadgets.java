package com.futuregadgets;

import com.futuregadgets.gadget.GadgetRegistry;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.registry.ModBlockEntities;
import com.futuregadgets.registry.ModBlocks;
import com.futuregadgets.registry.ModEntities;
import com.futuregadgets.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(FutureGadgets.MOD_ID)
public final class FutureGadgets {
    public static final String MOD_ID = "futuregadgets";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FutureGadgets() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modBus);
        ModBlocks.register(modBus);
        ModBlockEntities.register(modBus);
        ModEntities.register(modBus);
        ModNetwork.register();
        // Gadget 框架一致性自检:Wave 1 注册表为空,仅记录警告
        GadgetRegistry.selfCheck();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        LOGGER.info("Future Gadgets loading");
    }
}
