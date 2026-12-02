package com.futuregadgets.item;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;
import java.util.List;

public class GadgetItem extends Item {
    private final GadgetType type;

    public GadgetItem(GadgetType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public GadgetType getGadgetType() {
        return type;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (PocketHelper.unlockFromItem(serverPlayer, type)) {
                stack.shrink(1);
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.futuregadgets.gadget_token").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(type.usageKey()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.futuregadgets.creative").withStyle(ChatFormatting.DARK_GRAY));
        if (type.energyCost() > 0) {
            tooltip.add(Component.translatable("tooltip.futuregadgets.energy", type.energyCost())
                    .withStyle(ChatFormatting.AQUA));
        }
        if (type.cooldownTicks() > 0) {
            tooltip.add(Component.translatable("tooltip.futuregadgets.cooldown", type.cooldownTicks() / 20.0F)
                    .withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}
