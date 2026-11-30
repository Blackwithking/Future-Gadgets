package com.futuregadgets.event;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.pocket.FlightHelper;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import com.futuregadgets.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {
    private static final Map<UUID, Long> PROVOKED_UNTIL = new HashMap<>();

    private CommonEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }

        FlightHelper.tick(player);

        if (player.tickCount % 20 == 0) {
            PocketData data = PocketHelper.getData(player);
            if (data != null && data.isActive(GadgetType.STONE_HAT)) {
                if (!data.spendEnergy(5)) {
                    data.clearActiveHead();
                    PocketHelper.save(player, data);
                    PocketHelper.sync(player);
                    PocketHelper.feedback(player, "message.futuregadgets.stone_empty", false);
                } else {
                    PocketHelper.save(player, data);
                    PocketHelper.sync(player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (!(event.getNewTarget() instanceof Player player)) {
            return;
        }
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        if (mob.level().isClientSide) {
            return;
        }
        if (mob.getType() == EntityType.ENDER_DRAGON
                || mob.getType() == EntityType.WITHER
                || mob.getType() == EntityType.WARDEN) {
            return;
        }
        if (mob.distanceToSqr(player) < 4.0D) {
            return;
        }
        if (isProvoked(player)) {
            return;
        }

        PocketData data = PocketHelper.getData(player);
        if (data == null || !data.isActive(GadgetType.STONE_HAT) || data.getEnergy() <= 0) {
            return;
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PROVOKED_UNTIL.put(player.getUUID(), player.level().getGameTime() + 200L);
        }
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }

        ItemStack crafted = event.getCrafting();
        GadgetType type = ModItems.typeFor(crafted);
        if (type == null) {
            return;
        }

        ItemStack pocket = PocketHelper.findPocket(player);
        if (pocket.isEmpty()) {
            return;
        }

        PocketData data = PocketData.get(pocket);
        if (!PocketHelper.isBoundTo(player, data)) {
            return;
        }

        int count = crafted.getCount();
        for (int i = 0; i < count; i++) {
            if (data.isUnlocked(type)) {
                data.addEnergy(500);
            } else {
                data.unlock(type);
            }
        }
        data.save(pocket);
        crafted.setCount(0);
        PocketHelper.sync(player);
        PocketHelper.feedback(player, "message.futuregadgets.unlocked", true);
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FlightHelper.revoke(player);
        }
        UUID uuid = event.getEntity().getUUID();
        PROVOKED_UNTIL.remove(uuid);
        FlightHelper.clear(uuid);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FlightHelper.revoke(player);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PROVOKED_UNTIL.clear();
        FlightHelper.clearAll();
    }

    private static boolean isProvoked(Player player) {
        Long until = PROVOKED_UNTIL.get(player.getUUID());
        if (until == null) {
            return false;
        }
        if (player.level().getGameTime() > until) {
            PROVOKED_UNTIL.remove(player.getUUID());
            return false;
        }
        return true;
    }
}
