package com.futuregadgets.datagen;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

/**
 * item 模型数据生成器:遍历全部 17 件注册物品生成基础 item/generated 模型。
 * 现存手写模型与生成结果等价(parent=item/generated、layer0=futuregadgets:item/&lt;id&gt;),
 * 故统一由 datagen 接管,新增道具只需注册即可自动获得模型。
 */
public final class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FutureGadgets.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.FOUR_DIMENSIONAL_POCKET.get());
        basicItem(ModItems.RADAR_MAP.get());
        basicItem(ModItems.FUTURE_BATTERY.get());
        for (GadgetType type : GadgetType.values()) {
            basicItem(ModItems.itemFor(type));
        }
    }
}
