package com.futuregadgets.datagen;

import com.futuregadgets.FutureGadgets;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 数据生成入口:runData 时注册 item 模型与双语语言文件生成器。
 * 产物写入 src/generated/resources(由 build.gradle 的 sourceSets 纳入构建),
 * 注册表成为唯一事实源,新增道具无需再手写模型/语言 JSON。
 */
@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DataGenEvents {
    private DataGenEvents() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        if (!event.includeClient()) {
            return;
        }
        event.getGenerator().addProvider(true,
                new ModItemModelProvider(event.getGenerator().getPackOutput(), event.getExistingFileHelper()));
        event.getGenerator().addProvider(true, new ModEnUsLangProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(true, new ModZhCnLangProvider(event.getGenerator().getPackOutput()));
    }
}
