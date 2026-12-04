package com.futuregadgets.pocket;

import com.futuregadgets.Config;
import com.futuregadgets.block.CloudBlock;
import com.futuregadgets.event.CommonEvents;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class GadgetUseHandler {
    private GadgetUseHandler() {
    }

    public static boolean toggleHead(ServerPlayer player, PocketData data, GadgetType type) {
        if (data.isActive(type)) {
            data.clearActive(type);
            if (type == GadgetType.BAMBOO_COPTER) {
                FlightHelper.revoke(player);
            }
            PocketHelper.feedback(player, type == GadgetType.BAMBOO_COPTER
                    ? "message.futuregadgets.copter_off"
                    : "message.futuregadgets.stone_off", true);
        } else {
            data.setActive(type);
            if (type == GadgetType.STONE_HAT) {
                CommonEvents.clearStoneHatAggro(player);
            }
            PocketHelper.feedback(player, type == GadgetType.BAMBOO_COPTER
                    ? "message.futuregadgets.copter_on"
                    : "message.futuregadgets.stone_on", true);
        }
        return true;
    }

    public static boolean airCannon(ServerPlayer player, PocketData data, long now) {
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.AIR_CANNON.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        HitResult hit = player.pick(10.0D, 0.0F, false);

        LivingEntity target = null;
        Vec3 hitPos = eye.add(look.scale(10.0D));

        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity living
                && living != player) {
            target = living;
            hitPos = entityHit.getLocation();
        } else {
            LivingEntity candidate = findLivingTarget(player, 10.0D, 0.6D);
            if (candidate != null) {
                double candidateDistance = candidate.getEyePosition().distanceTo(eye);
                if (!(hit instanceof BlockHitResult blockHit)
                        || candidateDistance < blockHit.getLocation().distanceTo(eye)) {
                    target = candidate;
                    hitPos = candidate.getEyePosition();
                } else {
                    hitPos = blockHit.getLocation();
                }
            } else if (hit instanceof BlockHitResult blockHit) {
                hitPos = blockHit.getLocation();
            }
        }

        Vec3 delta = hitPos.subtract(eye);
        for (int i = 0; i <= 20; i++) {
            double t = i / 20.0D;
            double x = eye.x + delta.x * t;
            double y = eye.y + delta.y * t;
            double z = eye.z + delta.z * t;
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 2, 0.03D, 0.03D, 0.03D, 0.01D);
        }
        level.sendParticles(ParticleTypes.POOF, hitPos.x, hitPos.y, hitPos.z,
                12, 0.25D, 0.25D, 0.25D, 0.02D);

        if (target != null) {
            target.hurt(player.damageSources().playerAttack(player), 2.0F);
            target.setDeltaMovement(target.getDeltaMovement().add(look.x * 1.4D, 0.45D, look.z * 1.4D));
            target.hurtMarked = true;
            level.sendParticles(ParticleTypes.EXPLOSION,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.8F, 1.3F);
        if (!creative) {
            data.setCooldown(GadgetType.AIR_CANNON, now + Config.airCannonCooldown);
        }
        PocketHelper.feedback(player, "message.futuregadgets.air_cannon_fired", true);
        return true;
    }

    public static boolean timeCloth(ServerPlayer player, PocketData data, long now) {
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.TIME_CLOTH.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        HitResult hit = player.pick(6.0D, 0.0F, false);

        AgeableMob baby = null;
        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof AgeableMob ageable
                && ageable.isBaby()) {
            baby = ageable;
        }
        if (baby == null) {
            baby = findBabyAnimal(player, 5.0D);
        }

        boolean success = false;
        Vec3 effectPos = null;

        if (baby != null) {
            baby.setBaby(false);
            effectPos = baby.getBoundingBox().getCenter();
            success = true;
        } else if (hit instanceof BlockHitResult blockHit) {
            BlockPos pos = blockHit.getBlockPos();
            if (accelerateBlock(level, pos, Config.timeClothTicks)) {
                effectPos = Vec3.atCenterOf(pos);
                success = true;
            }
        } else {
            ItemStack offhand = player.getOffhandItem();
            if (offhand.isDamageableItem() && offhand.getDamageValue() > 0) {
                int repair = Math.max(1, offhand.getMaxDamage() / 4);
                offhand.setDamageValue(Math.max(0, offhand.getDamageValue() - repair));
                effectPos = player.position().add(0.0D, 1.0D, 0.0D);
                success = true;
            }
        }

        if (success) {
            if (!creative) {
                data.setCooldown(GadgetType.TIME_CLOTH, now + Config.timeClothCooldown);
            }
            if (effectPos != null) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        effectPos.x, effectPos.y, effectPos.z,
                        12, 0.3D, 0.3D, 0.3D, 0.0D);
                spawnTimeRipple(player, level, effectPos);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.2F);
            PocketHelper.feedback(player, "message.futuregadgets.time_cloth_used", true);
        } else {
            PocketHelper.feedback(player, "message.futuregadgets.time_cloth_fail", false);
        }
        return success;
    }

    public static boolean floatingPill(ServerPlayer player, PocketData data, long now) {
        if (UtilityStates.isAtMaxFloat(player)) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.floating_pill_max"), true);
            return false;
        }

        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.FLOATING_PILL.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        UtilityStates.startFloat(player, now);

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 0.6D, player.getZ(),
                28, 0.4D, 0.9D, 0.4D, 0.02D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.4F);

        if (!creative) {
            data.setCooldown(GadgetType.FLOATING_PILL, now + GadgetType.FLOATING_PILL.cooldownTicks());
        }
        return true;
    }

    public static boolean momotaroDango(ServerPlayer player, PocketData data, long now) {
        List<Mob> targets = findFeedTargets(player, 8.0D);
        if (targets.isEmpty()) {
            PocketHelper.feedback(player, "message.futuregadgets.momotaro_dango_fail", false);
            return false;
        }

        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.MOMOTARO_DANGO.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        int affected = 0;
        for (Mob mob : targets) {
            if (mob instanceof TamableAnimal tamable && !tamable.isTame()) {
                tamable.tame(player);
            } else if (mob instanceof AbstractHorse horse && !horse.isTamed()) {
                horse.setTamed(true);
                horse.setOwnerUUID(player.getUUID());
            }
            if (mob instanceof Animal animal) {
                animal.setPersistenceRequired();
                animal.setInLove(player);
                animal.heal(4.0F);
            } else if (mob instanceof Enemy) {
                CharmedMobs.charm(mob, player);
            }
            level.sendParticles(ParticleTypes.HEART,
                    mob.getX(), mob.getY() + mob.getBbHeight() * 0.7D, mob.getZ(),
                    8, 0.4D, 0.4D, 0.4D, 0.01D);
            affected++;
        }
        if (affected > 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 1.2F);
        }

        if (!creative) {
            data.setCooldown(GadgetType.MOMOTARO_DANGO, now + GadgetType.MOMOTARO_DANGO.cooldownTicks());
        }
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.momotaro_dango_used", affected), true);
        return true;
    }

    public static boolean adaptationLight(ServerPlayer player, PocketData data, long now) {
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.ADAPTATION_LIGHT.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        UtilityStates.startAdaptation(player, now);

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.ENCHANT,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                24, 0.6D, 0.8D, 0.6D, 0.05D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.25F);

        if (!creative) {
            data.setCooldown(GadgetType.ADAPTATION_LIGHT, now + GadgetType.ADAPTATION_LIGHT.cooldownTicks());
        }
        return true;
    }

    public static boolean restorationLight(ServerPlayer player, PocketData data, long now) {
        boolean creative = player.isCreative() || player.isSpectator();
        ItemEntity itemTarget = findItemEntity(player, 8.0D);

        if (itemTarget != null) {
            ReverseEntry entry = findReverseEntry(player, itemTarget.getItem());
            if (entry == null) {
                PocketHelper.feedback(player, "message.futuregadgets.restoration_light_no_recipe", false);
                return false;
            }
            if (!creative && !data.spendEnergy(GadgetType.RESTORATION_LIGHT.energyCost())) {
                PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
                return false;
            }
            applyReverseCraft(player, itemTarget, entry);

            ServerLevel level = player.serverLevel();
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    itemTarget.getX(), itemTarget.getY() + 0.4D, itemTarget.getZ(),
                    18, 0.5D, 0.5D, 0.5D, 0.02D);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.3F);
            if (!creative) {
                data.setCooldown(GadgetType.RESTORATION_LIGHT, now + GadgetType.RESTORATION_LIGHT.cooldownTicks());
            }
            PocketHelper.feedback(player, "message.futuregadgets.restoration_light_reverse", true);
            return true;
        }

        if (countDamagedItems(player) <= 0) {
            PocketHelper.feedback(player, "message.futuregadgets.restoration_light_fail", false);
            return false;
        }

        if (!creative && !data.spendEnergy(GadgetType.RESTORATION_LIGHT.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        int repaired = repairAllItems(player);
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                20, 0.6D, 0.8D, 0.6D, 0.02D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.3F);

        if (!creative) {
            data.setCooldown(GadgetType.RESTORATION_LIGHT, now + GadgetType.RESTORATION_LIGHT.cooldownTicks());
        }
        PocketHelper.feedback(player, "message.futuregadgets.restoration_light_used", true);
        return repaired > 0;
    }

    public static boolean barrierBall(ServerPlayer player, PocketData data, long now) {
        return BarrierManager.toggle(player, data);
    }

    public static boolean anywhereDoor(ServerPlayer player, PocketData data, long now) {
        return AnywhereDoorManager.useDoor(player, data, now);
    }

    public static boolean bambooHorse(ServerPlayer player, PocketData data, long now) {
        return BambooHorseManager.summon(player, data, now);
    }

    public static boolean invisibilityCloak(ServerPlayer player, PocketData data) {
        return CloakManager.toggle(player, data);
    }

    public static boolean trackingBadge(ServerPlayer player, PocketData data, long now) {
        LivingEntity target = findTrackedTarget(player, 32.0D);
        if (target == null) {
            PocketHelper.feedback(player, "message.futuregadgets.tracking_badge_fail", false);
            return false;
        }
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.TRACKING_BADGE.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }
        int count = TrackingManager.mark(player, target, now);
        if (count < 0) {
            PocketHelper.feedback(player, "message.futuregadgets.tracking_badge_fail", false);
            return false;
        }
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.tracking_badge_marked", count), true);
        if (!creative) {
            data.setCooldown(GadgetType.TRACKING_BADGE, now + GadgetType.TRACKING_BADGE.cooldownTicks());
        }
        return true;
    }

    public static boolean cloudMaker(ServerPlayer player, PocketData data, long now) {
        ServerLevel level = player.serverLevel();
        HitResult hit = player.pick(5.0D, 1.0F, false);
        BlockPos center;
        if (hit instanceof BlockHitResult blockHit) {
            center = blockHit.getBlockPos().relative(blockHit.getDirection());
        } else {
            center = player.blockPosition().relative(player.getDirection(), 1);
        }

        if (CloudBlock.countPlaceable(level, center) <= 0) {
            PocketHelper.feedback(player, "message.futuregadgets.cloud_maker_no_space", false);
            return false;
        }

        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !data.spendEnergy(GadgetType.CLOUD_MAKER.energyCost())) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        int placed = CloudBlock.placePlatform(level, center);
        if (placed <= 0) {
            PocketHelper.feedback(player, "message.futuregadgets.cloud_maker_no_space", false);
            return false;
        }
        level.playSound(null, center, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.9F, 1.25F);
        if (!creative) {
            data.setCooldown(GadgetType.CLOUD_MAKER, now + GadgetType.CLOUD_MAKER.cooldownTicks());
        }
        player.displayClientMessage(
                Component.translatable("message.futuregadgets.cloud_maker_used", placed), true);
        return true;
    }

    private static List<Mob> findFeedTargets(ServerPlayer player, double range) {
        return player.serverLevel().getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(range),
                mob -> mob.isAlive() && (mob instanceof Animal || mob instanceof Enemy));
    }

    private static ItemEntity findItemEntity(ServerPlayer player, double range) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(range),
                item -> item.isAlive() && !item.getItem().isEmpty());

        ItemEntity best = null;
        double bestScore = -1.0D;
        for (ItemEntity item : items) {
            Vec3 to = item.position().add(0.0D, 0.2D, 0.0D).subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > range) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < 0.2D) {
                continue;
            }
            double score = dot - distance * 0.01D;
            if (score > bestScore) {
                bestScore = score;
                best = item;
            }
        }
        return best;
    }

    private record ReverseEntry(Recipe<?> recipe, boolean cooking) {
    }

    private static ReverseEntry findReverseEntry(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        List<ReverseEntry> matches = new ArrayList<>();
        addRecipeMatches(player, RecipeType.CRAFTING, stack, matches);
        addRecipeMatches(player, RecipeType.SMELTING, stack, matches);
        addRecipeMatches(player, RecipeType.BLASTING, stack, matches);
        addRecipeMatches(player, RecipeType.SMOKING, stack, matches);
        addRecipeMatches(player, RecipeType.CAMPFIRE_COOKING, stack, matches);
        if (matches.isEmpty()) {
            return null;
        }
        return matches.get(player.serverLevel().random.nextInt(matches.size()));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addRecipeMatches(
            ServerPlayer player, RecipeType type, ItemStack stack, List<ReverseEntry> matches) {
        RegistryAccess access = player.server.registryAccess();
        for (Object value : player.server.getRecipeManager().getAllRecipesFor(type)) {
            Recipe<?> recipe = (Recipe<?>) value;
            ItemStack result = recipe.getResultItem(access);
            if (result.isEmpty() || !ItemStack.isSameItem(result, stack)) {
                continue;
            }
            NonNullList<Ingredient> ingredients = recipe.getIngredients();
            if (ingredients.isEmpty() || ingredients.stream().allMatch(Ingredient::isEmpty)) {
                continue;
            }
            matches.add(new ReverseEntry(recipe, !(recipe instanceof CraftingRecipe)));
        }
    }

    private static void applyReverseCraft(ServerPlayer player, ItemEntity itemEntity, ReverseEntry entry) {
        RegistryAccess access = player.server.registryAccess();
        Recipe<?> recipe = entry.recipe();
        ItemStack result = recipe.getResultItem(access);
        ItemStack stack = itemEntity.getItem();
        int need = entry.cooking()
                ? 1
                : Math.min(Math.max(1, result.getCount()), stack.getCount());
        stack.shrink(need);
        if (stack.isEmpty()) {
            itemEntity.discard();
        } else {
            itemEntity.setItem(stack);
        }

        ServerLevel level = player.serverLevel();
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.isEmpty()) {
                continue;
            }
            ItemStack[] options = ingredient.getItems();
            if (options.length == 0) {
                continue;
            }
            ItemStack output = options[level.random.nextInt(options.length)].copy();
            if (output.isEmpty()) {
                continue;
            }
            output.setCount(1);
            ItemEntity drop = new ItemEntity(level,
                    itemEntity.getX(), itemEntity.getY() + 0.4D, itemEntity.getZ(), output);
            drop.setDeltaMovement(
                    (level.random.nextDouble() - 0.5D) * 0.15D,
                    0.15D,
                    (level.random.nextDouble() - 0.5D) * 0.15D);
            level.addFreshEntity(drop);
            if (entry.cooking()) {
                break;
            }
        }
    }

    private static int countDamagedItems(ServerPlayer player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (isDamaged(stack)) {
                count++;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (isDamaged(stack)) {
                count++;
            }
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (isDamaged(stack)) {
                count++;
            }
        }
        return count;
    }

    private static int repairAllItems(ServerPlayer player) {
        int repaired = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (repair(stack)) {
                repaired++;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (repair(stack)) {
                repaired++;
            }
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (repair(stack)) {
                repaired++;
            }
        }
        return repaired;
    }

    private static boolean isDamaged(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem() && stack.getDamageValue() > 0;
    }

    private static boolean repair(ItemStack stack) {
        if (!isDamaged(stack)) {
            return false;
        }
        int amount = Math.max(1, stack.getMaxDamage() / 20);
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - amount));
        return true;
    }

    private static void spawnTimeRipple(ServerPlayer player, ServerLevel level, Vec3 center) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }

        for (int tick = 0; tick < 20; tick++) {
            final int delay = tick;
            server.tell(new TickTask(delay, () -> {
                double baseAngle = delay * 0.35D;
                double radius = 0.75D + 0.15D * Math.sin(delay * 0.4D);
                for (int i = 0; i < 10; i++) {
                    double angle = baseAngle + Math.PI * 2.0D * i / 10.0D;
                    double x = center.x + Math.cos(angle) * radius;
                    double z = center.z + Math.sin(angle) * radius;
                    double y = center.y + 0.1D + (delay % 10) * 0.12D;
                    level.sendParticles(ParticleTypes.END_ROD, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    level.sendParticles(ParticleTypes.ENCHANT, x, y + 0.15D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                level.sendParticles(ParticleTypes.END_ROD,
                        center.x, center.y + 0.5D, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                if (delay % 4 == 0) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            center.x, center.y + 1.0D, center.z,
                            3, 0.3D, 0.3D, 0.3D, 0.0D);
                }
            }));
        }
    }

    private static LivingEntity findTrackedTarget(ServerPlayer player, double range) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range),
                entity -> entity != player && entity.isAlive() && player.hasLineOfSight(entity));

        LivingEntity best = null;
        double bestScore = -1.0D;
        for (LivingEntity entity : entities) {
            Vec3 center = entity.getBoundingBox().getCenter();
            Vec3 to = center.subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > range) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < 0.75D) {
                continue;
            }
            double score = dot - distance * 0.005D;
            if (score > bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    private static LivingEntity findLivingTarget(ServerPlayer player, double range, double minDot) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range),
                entity -> entity != player && entity.isAlive() && !(entity instanceof Player));

        LivingEntity best = null;
        double bestScore = -1.0D;
        for (LivingEntity entity : entities) {
            Vec3 center = entity.getBoundingBox().getCenter();
            Vec3 to = center.subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > range) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < minDot) {
                continue;
            }
            double score = dot - distance * 0.01D;
            if (score > bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    private static AgeableMob findBabyAnimal(ServerPlayer player, double range) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<AgeableMob> babies = level.getEntitiesOfClass(AgeableMob.class,
                player.getBoundingBox().inflate(range),
                baby -> baby.isBaby() && baby.isAlive());

        AgeableMob best = null;
        double bestScore = -1.0D;
        for (AgeableMob baby : babies) {
            Vec3 center = baby.getBoundingBox().getCenter();
            Vec3 to = center.subtract(eye);
            double distance = to.length();
            if (distance < 0.1D || distance > range) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot < 0.45D) {
                continue;
            }
            double score = dot - distance * 0.01D;
            if (score > bestScore) {
                bestScore = score;
                best = baby;
            }
        }
        return best;
    }

    @SuppressWarnings("unchecked")
    private static boolean accelerateBlock(ServerLevel level, BlockPos pos, int ticks) {
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        BlockEntityTicker<BlockEntity> ticker = null;
        if (blockEntity != null) {
            ticker = state.getTicker(level, (BlockEntityType<BlockEntity>) blockEntity.getType());
        }

        if (ticker == null && !state.isRandomlyTicking()) {
            if (state.getBlock() instanceof BonemealableBlock bonemeal
                    && bonemeal.isValidBonemealTarget(level, pos, state, false)) {
                for (int i = 0; i < 3; i++) {
                    if (bonemeal.isBonemealSuccess(level, level.random, pos, state)) {
                        bonemeal.performBonemeal(level, level.random, pos, state);
                    }
                    state = level.getBlockState(pos);
                    if (!(state.getBlock() instanceof BonemealableBlock)) {
                        break;
                    }
                }
                return true;
            }
            return false;
        }

        for (int i = 0; i < ticks; i++) {
            if (ticker != null) {
                ticker.tick(level, pos, state, blockEntity);
            } else {
                state.randomTick(level, pos, level.random);
            }

            if (i % 20 == 19) {
                BlockState newState = level.getBlockState(pos);
                if (newState != state) {
                    state = newState;
                    blockEntity = level.getBlockEntity(pos);
                    ticker = blockEntity == null
                            ? null
                            : state.getTicker(level, (BlockEntityType<BlockEntity>) blockEntity.getType());
                    if (ticker == null && !state.isRandomlyTicking()) {
                        break;
                    }
                }
            }
        }
        return true;
    }
}
