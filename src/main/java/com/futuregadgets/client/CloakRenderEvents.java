package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CloakRenderEvents {
    private CloakRenderEvents() {
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof Player player
                && CloakClientState.isHidden(player.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && CloakClientState.isHidden(player.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().level == null) {
            return;
        }
        java.util.Set<java.util.UUID> released = CloakClientState.consumeReleased();
        for (Player player : Minecraft.getInstance().level.players()) {
            if (CloakClientState.isHidden(player.getUUID())) {
                // 原版 F3+B 碰撞箱在 isInvisible() 为 true 时不会渲染。
                player.setInvisible(true);
            } else if (released.contains(player.getUUID()) && !player.hasEffect(MobEffects.INVISIBILITY)) {
                player.setInvisible(false);
            }
        }
    }
}
