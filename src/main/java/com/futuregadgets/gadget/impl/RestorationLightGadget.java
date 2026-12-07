package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetTargeting;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.InventoryRepair;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;

/**
 * 复原光线:修复背包物品 5% 耐久;对掉落物使用可逆着工作台/熔炉等配方还原。
 * 迁移自 {@code GadgetUseHandler.restorationLight}。
 */
public final class RestorationLightGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.RESTORATION_LIGHT;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ItemEntity itemTarget = GadgetTargeting.findItemEntity(ctx.player(), 8.0D);

        if (itemTarget != null) {
            ReverseEntry entry = findReverseEntry(ctx.player(), itemTarget.getItem());
            if (entry == null) {
                ctx.feedback("message.futuregadgets.restoration_light_no_recipe", false);
                return false;
            }
            if (!ctx.spendEnergy(ctx.type().energyCost())) {
                return false;
            }
            applyReverseCraft(ctx.player(), itemTarget, entry);

            ServerLevel level = ctx.player().serverLevel();
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    itemTarget.getX(), itemTarget.getY() + 0.4D, itemTarget.getZ(),
                    18, 0.5D, 0.5D, 0.5D, 0.02D);
            level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.3F);
            ctx.setCooldown();
            ctx.feedback("message.futuregadgets.restoration_light_reverse", true);
            return true;
        }

        if (InventoryRepair.countDamagedItems(ctx.player()) <= 0) {
            ctx.feedback("message.futuregadgets.restoration_light_fail", false);
            return false;
        }

        if (!ctx.spendEnergy(ctx.type().energyCost())) {
            return false;
        }

        int repaired = InventoryRepair.repairAllItems(ctx.player());
        ServerLevel level = ctx.player().serverLevel();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                ctx.player().getX(), ctx.player().getY() + 1.0D, ctx.player().getZ(),
                20, 0.6D, 0.8D, 0.6D, 0.02D);
        level.playSound(null, ctx.player().getX(), ctx.player().getY(), ctx.player().getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.3F);

        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.restoration_light_used", true);
        return repaired > 0;
    }

    // 以下反向合成辅助方法与 GadgetUseHandler 中的原实现暂时重复,
    // 待后续 wave 整体删除 GadgetUseHandler 后此处成为唯一实现。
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
}
