package com.futuregadgets.event;

import com.futuregadgets.FutureGadgets;
import com.futuregadgets.gadget.GadgetConfig;
import com.futuregadgets.gadget.GadgetRegistry;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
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
import com.futuregadgets.pocket.RepairBandManager;
import com.futuregadgets.pocket.StunManager;
import com.futuregadgets.pocket.TimedStates;
import com.futuregadgets.pocket.TrampolineManager;
import com.futuregadgets.pocket.UtilityStates;
import com.futuregadgets.registry.ModItems;
import net.minecraft.commands.Commands;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;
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

        // 总派发:tickInterval=20 的道具(石头帽/斗篷/饭团)对应原每 20 tick 结算;
        // data 为 null 时由各道具自守卫(斗篷→clearIfCloaked,石头帽→跳过,其余不依赖 data)。
        long now = player.serverLevel().getGameTime();
        PocketData data = PocketHelper.getData(player);
        for (StatefulGadget gadget : GadgetRegistry.stateful()) {
            if (player.tickCount % gadget.tickInterval() == 0) {
                gadget.onPlayerTick(player, data, now);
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
        // 变色龙茶：蹲下贴地时生物不会锁定你（原作「贴上树/石头就看不见」）。
        if (player instanceof ServerPlayer serverPlayer
                && TimedStates.isActive(serverPlayer, GadgetType.CHAMELEON_TEA)
                && serverPlayer.isShiftKeyDown()) {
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

    /** 休克枪：被定身的 Mob 每 tick 保持 NoAI/清目标/强制向下，到期恢复。 */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide) {
            StunManager.tick(mob, mob.level().getGameTime());
        }
    }

    /** 区块卸载前把该区块内被定身的 Mob 恢复，避免 NoAI 写进存档。 */
    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        StunManager.restoreInChunk(event.getLevel(), event.getChunk().getPos());
    }

    /** 蹦床喷雾弹跳区每 tick 结算（按维度）。 */
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
            TrampolineManager.tickZones(level);
        }
    }

    /**
     * 蹦床喷雾：带有弹性状态的实体落地时取消摔落伤害并向上弹起。
     * 状态由 {@link TrampolineManager} 按实体 UUID 与到期时间维护。
     */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        // 平衡旱冰鞋：绝不对摔倒——完全免除摔落伤害。
        if (entity instanceof ServerPlayer player) {
            PocketData skateData = PocketHelper.getData(player);
            if (skateData != null && skateData.isActive(GadgetType.BALANCE_SKATES)) {
                event.setCanceled(true);
                event.setDamageMultiplier(0.0F);
                return;
            }
        }
        long now = level.getGameTime();
        if (!TrampolineManager.isBouncing(entity, now)) {
            return;
        }
        event.setCanceled(true);
        event.setDamageMultiplier(0.0F);
        double bounce = Math.min(1.4D, 0.45D + event.getDistance() * 0.08D);
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x, bounce, motion.z);
        entity.setOnGround(false);
        entity.hurtMarked = true;
        level.sendParticles(ParticleTypes.CLOUD,
                entity.getX(), entity.getY() + 0.1D, entity.getZ(),
                8, 0.3D, 0.05D, 0.3D, 0.02D);
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.SLIME_BLOCK_FALL, SoundSource.PLAYERS, 0.7F, 1.4F);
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
        // 有效果护身符：挡掉一次灾祸，代价是饥饿与缓慢（灾祸只是被转移）。
        if (TimedStates.isActive(player, GadgetType.LUCKY_CHARM)) {
            TimedStates.clear(player, GadgetType.LUCKY_CHARM);
            event.setCanceled(true);
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 160, 1, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 1, false, true, true));
            PocketHelper.feedback(player, "message.futuregadgets.lucky_charm_saved", false);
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
            // 各道具自行向观察者补发可见状态(壁垒球仅生效时发,斗篷每次必发)。
            for (StatefulGadget gadget : GadgetRegistry.stateful()) {
                gadget.onStartTracking(viewer, target);
            }
        }
    }

    /**
     * 玩家登录时按 §2.2 existing 处理背包/副手/盔甲栏里已存在的被禁用道具:
     * KEEP 保留不动;REMOVE 删除;CONVERT 每件转化 500 FP(无口袋或非持有者时保留)。
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        GadgetConfig.GadgetExisting mode = GadgetConfig.existing();
        if (mode == GadgetConfig.GadgetExisting.KEEP) {
            return;
        }
        PocketData data = PocketHelper.getData(player);
        boolean canConvert = data != null && PocketHelper.isBoundTo(player, data);
        int removed = 0;
        int converted = 0;
        int[] result = purgeDisabled(player.getInventory().items, mode, data, canConvert);
        removed += result[0];
        converted += result[1];
        result = purgeDisabled(player.getInventory().offhand, mode, data, canConvert);
        removed += result[0];
        converted += result[1];
        result = purgeDisabled(player.getInventory().armor, mode, data, canConvert);
        removed += result[0];
        converted += result[1];
        if (converted > 0) {
            PocketHelper.save(player, data);
            PocketHelper.sync(player);
        }
        if (removed > 0) {
            int count = removed;
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.disabled_removed", count), false);
        }
        if (converted > 0) {
            int count = converted;
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.disabled_converted", count, count * 500), false);
        }
    }

    /** 处理单个物品栏列表,返回 {移除件数, 转化件数}。 */
    private static int[] purgeDisabled(NonNullList<ItemStack> list, GadgetConfig.GadgetExisting mode,
                                       PocketData data, boolean canConvert) {
        int removed = 0;
        int converted = 0;
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = list.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            GadgetType type = ModItems.typeFor(stack);
            if (type == null || GadgetConfig.isEnabled(type)) {
                continue;
            }
            int count = stack.getCount();
            if (mode == GadgetConfig.GadgetExisting.REMOVE) {
                removed += count;
                list.set(i, ItemStack.EMPTY);
            } else if (canConvert) {
                data.addEnergy(500 * count);
                converted += count;
                list.set(i, ItemStack.EMPTY);
            }
        }
        return new int[] { removed, converted };
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("futuregadgets")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("unlockall").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    PocketData data = PocketHelper.getData(player);
                    if (data == null) {
                        context.getSource().sendFailure(Component.translatable("message.futuregadgets.no_pocket"));
                        return 0;
                    }
                    if (!PocketHelper.isBoundTo(player, data)) {
                        context.getSource().sendFailure(Component.translatable("message.futuregadgets.not_owner"));
                        return 0;
                    }
                    for (GadgetType type : GadgetType.values()) {
                        data.unlock(type);
                    }
                    PocketHelper.save(player, data);
                    PocketHelper.sync(player);
                    context.getSource().sendSuccess(
                            () -> Component.translatable("message.futuregadgets.unlock_all"), true);
                    return 1;
                }))
                .then(Commands.literal("radar").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ModNetwork.sendToPlayer(player, new OpenRadarMapPacket());
                    return 1;
                }))
                .then(Commands.literal("reload").executes(context -> {
                    // 重读道具配置(黑白名单/每道具开关),不重启服务器即可生效。
                    try {
                        Path path = FMLPaths.CONFIGDIR.get().resolve("futuregadgets-gadgets.toml");
                        CommentedFileConfig fileConfig = CommentedFileConfig.builder(path).sync().autosave().build();
                        fileConfig.load();
                        GadgetConfig.SPEC.setConfig(fileConfig);
                        GadgetConfig.forceReload();
                        int disabled = 0;
                        for (GadgetType type : GadgetType.values()) {
                            if (!GadgetConfig.isEnabled(type)) {
                                disabled++;
                            }
                        }
                        int disabledCount = disabled;
                        context.getSource().sendSuccess(
                                () -> Component.translatable("message.futuregadgets.gadget_reloaded", disabledCount),
                                true);
                        return 1;
                    } catch (Exception e) {
                        FutureGadgets.LOGGER.error("futuregadgets reload failed", e);
                        context.getSource().sendFailure(
                                Component.translatable("message.futuregadgets.gadget_reload_fail"));
                        return 0;
                    }
                })));
    }

    private static void absorbCraftedGadget(ServerPlayer player, GadgetType type) {
        // §2.4 被禁用道具制作后不吸收解锁(玩法层不存在)。
        if (!GadgetConfig.isEnabled(type)) {
            return;
        }
        PocketData data = PocketHelper.getData(player);
        if (data == null) {
            return;
        }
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
        PocketHelper.save(player, data);
        PocketHelper.sync(player);
        PocketHelper.feedback(player, "message.futuregadgets.unlocked", true);
    }

    /**
     * 石头帽仇恨清理。原供 GadgetUseHandler.toggleHead 调用,该调用已随兄弟 lane 删除;
     * 目前仍有 {@code StoneHatGadget.onUse} 直呼本方法,故原方法保留至该调用改指向
     * StoneHatGadget 本地副本后再删。
     */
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
            // 生命周期总派发:各道具自行清理自己的玩家状态。
            for (StatefulGadget gadget : GadgetRegistry.stateful()) {
                gadget.onLogout(player);
            }
            TimedStates.clearAll(player);
            PocketHelper.clear(player);
        }
        UUID uuid = event.getEntity().getUUID();
        PROVOKED_UNTIL.remove(uuid);
        // 竹蜻蜓 onLogout 只覆盖 revoke,静态 clear(uuid) 仍需在此清理。
        FlightHelper.clear(uuid);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // 死亡克隆的清理项与登出完全一致,直接复用 onLogout 派发。
            for (StatefulGadget gadget : GadgetRegistry.stateful()) {
                gadget.onLogout(player);
            }
            TimedStates.clearAll(player);
            PROVOKED_UNTIL.remove(player.getUUID());
            PocketHelper.clear(player);
            if (event.getOriginal() instanceof ServerPlayer original) {
                // persistentData 引用迁移,与仇恨事件同等的有意直呼。
                AnywhereDoorManager.copyRefs(original, player);
                BambooHorseManager.copyRefs(original, player);
            }
        }
    }

    /**
     * 维度切换总派发:框架承诺的迁移钩子,当前全部道具默认空操作。
     */
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
            for (StatefulGadget gadget : GadgetRegistry.stateful()) {
                gadget.onDimensionChange(player);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PROVOKED_UNTIL.clear();
        StunManager.restoreAll();
        // 服务器停止总派发:各道具自行清理全局状态。
        for (StatefulGadget gadget : GadgetRegistry.stateful()) {
            gadget.onServerStop();
        }
        TimedStates.clearAllGlobal();
        RepairBandManager.clearAll();
        PocketHelper.clearAll();
    }
}
