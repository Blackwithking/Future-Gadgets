package com.futuregadgets.item;

import com.futuregadgets.Config;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.OpenPocketPacket;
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

public class FourDimensionalPocketItem extends Item {
    public FourDimensionalPocketItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            PocketData data = PocketHelper.getData(serverPlayer, stack);
            if (data == null) {
                return InteractionResultHolder.fail(stack);
            }
            if (!PocketHelper.isBoundTo(serverPlayer, data)) {
                serverPlayer.displayClientMessage(Component.translatable("message.futuregadgets.not_owner"), true);
                return InteractionResultHolder.fail(stack);
            }
            PocketHelper.save(serverPlayer, data);
            PocketHelper.sync(serverPlayer);
            ModNetwork.sendToPlayer(serverPlayer, new OpenPocketPacket(false));
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        PocketData data = PocketData.get(stack);
        int capacity = Math.max(1, Config.pocketCapacity);
        float ratio = Math.min(1.0F, data.getEnergy() / (float) capacity);
        return Math.round(13.0F * ratio);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        PocketData data = PocketData.get(stack);
        int capacity = Math.max(1, Config.pocketCapacity);
        float ratio = Math.min(1.0F, data.getEnergy() / (float) capacity);
        if (ratio > 0.6F) {
            return 0x43D17A;
        }
        if (ratio > 0.3F) {
            return 0xFFD34D;
        }
        return 0xFF5A5A;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        PocketData data = PocketData.get(stack);
        tooltip.add(Component.translatable("tooltip.futuregadgets.pocket.usage1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.futuregadgets.pocket.usage2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.futuregadgets.pocket.usage3").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.futuregadgets.pocket.usage4").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.futuregadgets.pocket.energy", data.getEnergy(), Config.pocketCapacity)
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.futuregadgets.pocket.unlocked",
                data.getUnlocked().size(), GadgetType.values().length).withStyle(ChatFormatting.GRAY));
    }
}
