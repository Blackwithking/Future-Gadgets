package com.futuregadgets.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;
import java.util.List;

/** 天气卡片：右键已放置的天气箱，把天气切换成卡片所示。卡片不消耗。 */
public final class WeatherCardItem extends Item {
    private final WeatherKind kind;

    public WeatherCardItem(WeatherKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public WeatherKind kind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.kind.tooltipKey()).withStyle(ChatFormatting.GRAY));
    }
}
