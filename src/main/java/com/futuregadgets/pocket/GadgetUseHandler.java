package com.futuregadgets.pocket;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 已废弃,计划在后续 wave 整体删除:14 件道具的使用逻辑已迁入
 * {@code gadget/impl/*} 并由 {@code GadgetUseService} 统一派发,
 * 本类仅剩暂时无引用的私有辅助(ReverseEntry / findReverseEntry /
 * addRecipeMatches / applyReverseCraft / spawnTimeRipple)。
 */
public final class GadgetUseHandler {
    private GadgetUseHandler() {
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
}
