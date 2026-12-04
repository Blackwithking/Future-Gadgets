package com.futuregadgets.event;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.BarrierStatePacket;
import com.futuregadgets.network.CloakStatePacket;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.OpenRadarMapPacket;
import com.futuregadgets.pocket.AnywhereDoorManager;
import com.futuregadgets.pocket.BambooHorseManager;
import com.futuregadgets.pocket.BarrierManager;
import com.futuregadgets.pocket.CharmedMobs;
import com.futuregadgets.pocket.CloakManager;
import com.futuregadgets.pocket.FlightHelper;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import com.futuregadgets.pocket.TrackingManager;
import com.futuregadgets.pocket.UtilityStates;
import com.futuregadgets.registry.ModItems;
import net.minecraft.commands.Commands;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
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
        if (event.phase == TickEvent.Phase.START) {
            if (event.player instanceof ServerPlayer startPlayer && !startPlayer.level().isClientSide) {
                UtilityStates.tickAdaptation(startPlayer, startPlayer.serverLevel().getGameTime());
            }
            return;
        }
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
        TrackingManager.tick(player, now);

        if (player.tickCount % 20 == 0) {
            PocketData data = PocketHelper.getData(player);
            if (data != null) {
                CloakManager.tick(player, data, now);
            } else {
                CloakManager.clearIfCloaked(player);
            }
            CharmedMobs.tick(player);
            if (data != null && data.isActive(GadgetType.STONE_HAT)) {
                boolean active = true;
                if (!player.isCreative() && !player.isSpectator()) {
                    if (!data.spendEnergy(5)) {
                        data.clearActive(GadgetType.STONE_HAT);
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
        if (player instanceof ServerPlayer serverPlayer && CloakManager.isHidden(serverPlayer)) {
            event.setCanceled(true);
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
        if (event.getEntity() instanceof ServerPlayer player) {
            CloakManager.reveal(player);
        }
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
                && isFireDamage(event.getSource())) {
            player.setRemainingFireTicks(0);
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer hurtPlayer) {
            CloakManager.reveal(hurtPlayer);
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

    /**
     * 适应灯：火焰类伤害（岩浆、火焰、岩浆块、火焰弹、燃烧箭等）在攻击最外层
     * 就被取消——整条 hurt 流程短路，无伤害、无受击红闪、无受击音效，也不残留
     * 无敌帧副作用，泡在岩浆里就像泡在水里一样安静。
     * onLivingHurt 里的旧分支保留作为纵深防御（防其它模组绕过攻击事件）。
     */
    @SubscribeEvent
    public static void onAdaptationFireAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (!UtilityStates.isAdaptationActive(player, player.level().getGameTime())) {
            return;
        }
        if (isFireDamage(event.getSource())) {
            player.setRemainingFireTicks(0);
            event.setCanceled(true);
        }
    }

    /**
     * 壁垒球：来自球壳之外的伤害一律无法穿透。
     *
     * 排斥逻辑每 tick 把实体推出球壳，但挡不住瞬时的爆炸 AOE——苦力怕在壳外引爆，
     * 伤害本身不经过实体排斥，直接按距离结算打到壳内玩家；也拦不住高速投射物——
     * 箭一个 tick 飞行 3 格、大于壳厚，可以一帧内“进壳+命中”。所以在攻击最外层
     * 再设一道防线：只要伤害的肇事者（爆炸实体、射手、近战攻击者）位于判定球外，
     * 整次伤害连同击退、受击动画一起取消。摔落、饥饿、状态效果等无外部来源的
     * 伤害不算“穿透”，照常生效。
     */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (!BarrierManager.isActive(player)) {
            return;
        }
        if (isBlockedByBarrier(player, event.getSource())) {
            event.setCanceled(true);
        }
    }

    private static boolean isBlockedByBarrier(ServerPlayer player, DamageSource source) {
        Vec3 sourcePos = barrierSourcePosition(source);
        if (sourcePos == null) {
            return false;
        }
        Vec3 center = player.position().add(0.0D, BarrierManager.CENTER_Y_OFFSET, 0.0D);
        return sourcePos.distanceToSqr(center) > BarrierManager.RADIUS * BarrierManager.RADIUS;
    }

    /**
     * 找出伤害“从哪里来”：
     * 1. 优先取肇事者（causing entity）——射手、近战攻击者、爆炸实体（苦力怕/TNT 点火人）；
     * 2. 肇事者不明时取投射物主人（如发射器射出的箭 owner 为空的兜底）；
     * 3. 再退而取直接实体命中前一 tick 的位置——高速箭命中瞬间已在壳内，
     *    用它进壳前的位置判断来向；
     * 4. 都没有（摔落、饥饿、状态效果）则返回 null，放行不挡。
     */
    private static Vec3 barrierSourcePosition(DamageSource source) {
        Entity causing = source.getEntity();
        if (causing != null) {
            return causing.position();
        }
        if (source.getDirectEntity() instanceof Projectile projectile && projectile.getOwner() != null) {
            return projectile.getOwner().position();
        }
        if (source.getDirectEntity() != null) {
            Entity direct = source.getDirectEntity();
            return new Vec3(direct.xOld, direct.yOld, direct.zOld);
        }
        return source.getSourcePosition();
    }

    private static boolean isFireDamage(DamageSource source) {
        return source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypes.LAVA)
                || source.is(DamageTypes.IN_FIRE)
                || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.HOT_FLOOR);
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
                && event.getTarget() instanceof ServerPlayer target) {
            if (BarrierManager.isActive(target)) {
                ModNetwork.sendToPlayer(viewer, new BarrierStatePacket(target.getUUID(), true));
            }
            ModNetwork.sendToPlayer(viewer, new CloakStatePacket(target.getUUID(), CloakManager.isHidden(target)));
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
                }))
                .then(Commands.literal("radar").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ModNetwork.sendToPlayer(player, new OpenRadarMapPacket());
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

    public static boolean isBoss(Mob mob) {
        return mob.getType() == EntityType.ENDER_DRAGON
                || mob.getType() == EntityType.WITHER
                || mob.getType() == EntityType.WARDEN;
    }

    public static boolean isProvoked(Player player, Mob mob) {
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
            CloakManager.clear(player);
            TrackingManager.clear(player.getUUID());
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
            CloakManager.clear(player);
            TrackingManager.clear(player.getUUID());
            BarrierManager.clear(player.getUUID());
            CharmedMobs.clear(player.getUUID());
            if (event.getOriginal() instanceof ServerPlayer original) {
                AnywhereDoorManager.copyRefs(original, player);
                BambooHorseManager.copyRefs(original, player);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PROVOKED_UNTIL.clear();
        FlightHelper.clearAll();
        UtilityStates.clearAll();
        CloakManager.clearAll();
        TrackingManager.clearAll();
        BarrierManager.clearAll();
        CharmedMobs.clearAll();
    }
}
