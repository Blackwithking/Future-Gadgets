package com.futuregadgets.event;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.BarrierStatePacket;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.pocket.BarrierManager;
import com.futuregadgets.pocket.CharmedMobs;
import com.futuregadgets.pocket.FlightHelper;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import com.futuregadgets.pocket.UtilityStates;
import com.futuregadgets.registry.ModItems;
import net.minecraft.commands.Commands;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {
    private static final Map<UUID, Map<UUID, Long>> PROVOKED_UNTIL = new HashMap<>();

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
        long now = player.serverLevel().getGameTime();
        UtilityStates.tickFloat(player, now);
        UtilityStates.tickAdaptation(player, now);
        BarrierManager.tick(player);

        if (player.tickCount % 20 == 0) {
            CharmedMobs.tick(player);
            PocketData data = PocketHelper.getData(player);
            if (data != null && data.isActive(GadgetType.STONE_HAT)) {
                boolean active = true;
                if (!player.isCreative() && !player.isSpectator()) {
                    if (!data.spendEnergy(5)) {
                        data.clearActiveHead();
                        PocketHelper.save(player, data);
                        PocketHelper.sync(player);
                        PocketHelper.feedback(player, "message.futuregadgets.stone_empty", false);
                        active = false;
                    } else {
                        PocketHelper.save(player, data);
                        PocketHelper.sync(player);
                    }
                }
                if (active) {
                    clearStoneHatAggro(player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (mob.level().isClientSide) {
            return;
        }
        if (CharmedMobs.isCharmed(mob)
                && event.getNewTarget() instanceof Mob target
                && CharmedMobs.isCharmed(target)) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getNewTarget() instanceof Player player)) {
            return;
        }
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        if (CharmedMobs.isCharmedBy(mob, player)) {
            event.setCanceled(true);
            return;
        }
        if (isBoss(mob) || isProvoked(player, mob)) {
            return;
        }

        PocketData data = PocketHelper.getData(player);
        if (data == null || !data.isActive(GadgetType.STONE_HAT)) {
            return;
        }
        if (!player.isCreative() && !player.isSpectator() && data.getEnergy() <= 0) {
            return;
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof Mob mob) {
            PROVOKED_UNTIL.computeIfAbsent(player.getUUID(), key -> new HashMap<>())
                    .put(mob.getUUID(), player.level().getGameTime() + 200L);
            CharmedMobs.onOwnerAttack(player, mob);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && UtilityStates.isAdaptationActive(player, player.level().getGameTime())
                && event.getSource().is(DamageTypeTags.IS_FIRE)) {
            player.setRemainingFireTicks(0);
            event.setCanceled(true);
            return;
        }

        var source = event.getSource().getEntity();
        if (event.getEntity() instanceof ServerPlayer owner
                && source instanceof LivingEntity attacker
                && attacker != owner) {
            CharmedMobs.onOwnerAttacked(owner, attacker);
        }
        if (source instanceof ServerPlayer owner) {
            CharmedMobs.onOwnerAttack(owner, event.getEntity());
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

        int count = Math.max(1, crafted.getCount());
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        for (int i = 0; i < count; i++) {
            server.execute(() -> absorbCraftedGadget(player, type));
        }
    }

    /**
     * 有客户端开始看到某位玩家时（进入视距、跨维度重进、重新登录后的初次相遇），
     * 把对方的壁垒球状态补发一份，避免晚加入的客户端漏看球壳。
     */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer
                && event.getTarget() instanceof ServerPlayer target
                && BarrierManager.isActive(target)) {
            ModNetwork.sendToPlayer(viewer, new BarrierStatePacket(target.getUUID(), true));
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("futuregadgets")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("unlockall").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ItemStack pocket = PocketHelper.findPocket(player);
                    if (pocket.isEmpty()) {
                        context.getSource().sendFailure(Component.translatable("message.futuregadgets.no_pocket"));
                        return 0;
                    }
                    PocketData data = PocketData.get(pocket);
                    if (!PocketHelper.isBoundTo(player, data)) {
                        context.getSource().sendFailure(Component.translatable("message.futuregadgets.not_owner"));
                        return 0;
                    }
                    for (GadgetType type : GadgetType.values()) {
                        data.unlock(type);
                    }
                    data.save(pocket);
                    PocketHelper.sync(player);
                    context.getSource().sendSuccess(
                            () -> Component.translatable("message.futuregadgets.unlock_all"), true);
                    return 1;
                })));
    }

    private static void absorbCraftedGadget(ServerPlayer player, GadgetType type) {
        ItemStack pocket = PocketHelper.findPocket(player);
        if (pocket.isEmpty()) {
            return;
        }

        PocketData data = PocketData.get(pocket);
        if (!PocketHelper.isBoundTo(player, data)) {
            return;
        }

        int slot = -1;
        ItemStack found = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.itemFor(type))) {
                slot = i;
                found = stack;
                break;
            }
        }
        if (slot < 0) {
            return;
        }

        found.shrink(1);
        if (found.isEmpty()) {
            player.getInventory().setItem(slot, ItemStack.EMPTY);
        }

        if (data.isUnlocked(type)) {
            data.addEnergy(500);
        } else {
            data.unlock(type);
        }
        data.save(pocket);
        PocketHelper.sync(player);
        PocketHelper.feedback(player, "message.futuregadgets.unlocked", true);
    }

    public static void clearStoneHatAggro(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(32.0D),
                mob -> mob.getTarget() == player);
        for (Mob mob : mobs) {
            if (isBoss(mob) || isProvoked(player, mob)) {
                continue;
            }
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
    }

    private static boolean isBoss(Mob mob) {
        return mob.getType() == EntityType.ENDER_DRAGON
                || mob.getType() == EntityType.WITHER
                || mob.getType() == EntityType.WARDEN;
    }

    private static boolean isProvoked(Player player, Mob mob) {
        Map<UUID, Long> provoked = PROVOKED_UNTIL.get(player.getUUID());
        if (provoked == null) {
            return false;
        }
        Long until = provoked.get(mob.getUUID());
        if (until == null) {
            return false;
        }
        if (player.level().getGameTime() > until) {
            provoked.remove(mob.getUUID());
            return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FlightHelper.revoke(player);
            UtilityStates.clear(player);
            BarrierManager.clear(player.getUUID());
            CharmedMobs.clear(player.getUUID());
        }
        UUID uuid = event.getEntity().getUUID();
        PROVOKED_UNTIL.remove(uuid);
        FlightHelper.clear(uuid);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FlightHelper.revoke(player);
            UtilityStates.clear(player);
            BarrierManager.clear(player.getUUID());
            CharmedMobs.clear(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PROVOKED_UNTIL.clear();
        FlightHelper.clearAll();
        UtilityStates.clearAll();
        BarrierManager.clearAll();
        CharmedMobs.clearAll();
    }
}
