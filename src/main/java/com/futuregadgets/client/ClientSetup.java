package com.futuregadgets.client;

import com.futuregadgets.FutureGadgets;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final KeyMapping RADIAL_KEY = new KeyMapping(
            "key.futuregadgets.radial",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.futuregadgets"
    );

    public static final KeyMapping QUICK_USE_KEY = new KeyMapping(
            "key.futuregadgets.quick_use",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.futuregadgets"
    );

    public static final KeyMapping BARRIER_FILTER_KEY = new KeyMapping(
            "key.futuregadgets.barrier_filter",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.futuregadgets"
    );

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(RADIAL_KEY);
        event.register(QUICK_USE_KEY);
        event.register(BARRIER_FILTER_KEY);
    }
}
