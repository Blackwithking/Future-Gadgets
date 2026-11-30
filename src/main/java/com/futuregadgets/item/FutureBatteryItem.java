package com.futuregadgets.item;

import com.futuregadgets.Config;
import com.futuregadgets.pocket.PocketData;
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

public class FutureBatteryItem extends Item {
    public FutureBatteryItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ItemStack pocket = PocketHelper.findPocket(serverPlayer);
            if (pocket.isEmpty()) {
                serverPlayer.displayClientMessage(Component.translatable("message.futuregadgets.no_pocket"), true);
                return InteractionResultHolder.fail(stack);
            }
            PocketData data = PocketData.get(pocket);
            if (data.getEnergy() >= Config.pocketCapacity) {
                serverPlayer.displayClientMessage(Component.translatable("message.futuregadgets.pocket_full"), true);
                return InteractionResultHolder.fail(stack);
            }
            data.addEnergy(2500);
            data.save(pocket);
            stack.shrink(1);
            PocketHelper.sync(serverPlayer);
            serverPlayer.displayClientMessage(Component.translatable("message.futuregadgets.battery_used"), true);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.futuregadgets.battery").withStyle(ChatFormatting.AQUA));
    }
}
