package com.futuregadgets;

import com.futuregadgets.gadget.GadgetConfig;
import com.futuregadgets.gadget.GadgetRegistry;
import com.futuregadgets.gadget.ModGadgets;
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
        // 注册 14 件道具实现,注册表非空后自检才有意义
        ModGadgets.registerAll();
        // Gadget 框架一致性自检:注册表非空时校验全部道具
        GadgetRegistry.selfCheck();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        // 每道具配置 + 黑白名单(§2),与全局 Config 分开一个 spec 文件
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GadgetConfig.SPEC, "futuregadgets-gadgets.toml");
        LOGGER.info("Future Gadgets loading");
    }
}
