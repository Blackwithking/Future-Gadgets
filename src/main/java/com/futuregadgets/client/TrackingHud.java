package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class TrackingHud {
    private TrackingHud() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!TrackingClientData.active() || Minecraft.getInstance().screen != null) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int x = 8;
        int y = 8;
        int width = 188;
        int height = 50;
        graphics.fill(x, y, x + width, y + height, 0xC0202030);
        graphics.fill(x, y, x + width, y + 1, 0xFF8A7CFF);
        graphics.renderItem(new ItemStack(ModItems.TRACKING_BADGE.get()), x + 4, y + 5);
        graphics.drawString(Minecraft.getInstance().font,
                Component.literal(TrackingClientData.name()).withStyle(net.minecraft.ChatFormatting.WHITE),
                x + 26, y + 5, 0xFFFFFF, false);

        Component location;
        if (TrackingClientData.sameDimension()) {
            Direction direction = Direction.getNearest(
                    TrackingClientData.x() + 0.5D - player.getX(),
                    0.0D,
                    TrackingClientData.z() + 0.5D - player.getZ());
            location = Component.translatable(
                    "gui.futuregadgets.tracking.direction." + direction.getName(),
                    String.format("%.1f", TrackingClientData.distance()));
        } else {
            location = Component.translatable("gui.futuregadgets.tracking.other_dimension",
                    TrackingClientData.dimension());
        }
        graphics.drawString(Minecraft.getInstance().font, location, x + 26, y + 19, 0xFFB0B0C0, false);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("gui.futuregadgets.tracking.remaining",
                        Math.max(0L, TrackingClientData.remainingTicks()) / 20L),
                x + 26, y + 33, 0xFF808090, false);
    }
}
