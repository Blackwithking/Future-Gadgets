package com.futuregadgets.block;

import com.futuregadgets.item.WeatherCardItem;
import com.futuregadgets.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * 天气箱方块：用对应卡片右键即可把本维度天气切换成 晴 / 雨 / 雷。
 * 天气按维度全局结算，与原著“附近天气”的差异见 tooltip。
 */
public final class WeatherBoxBlock extends Block {
    private static final int WEATHER_TICKS = 6000;

    public WeatherBoxBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof WeatherCardItem card)) {
            player.displayClientMessage(
                    Component.translatable("message.futuregadgets.weather_box_hint"), true);
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }

        switch (card.kind()) {
            case CLEAR -> serverLevel.setWeatherParameters(WEATHER_TICKS, 0, false, false);
            case RAIN -> serverLevel.setWeatherParameters(0, WEATHER_TICKS, true, false);
            case THUNDER -> serverLevel.setWeatherParameters(0, WEATHER_TICKS, true, true);
        }

        serverLevel.sendParticles(ParticleTypes.CLOUD,
                pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D,
                16, 0.6D, 0.4D, 0.6D, 0.02D);
        serverLevel.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.8F, 1.2F);
        player.displayClientMessage(Component.translatable(card.kind().messageKey()), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state,
                                    net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        return List.of(new ItemStack(ModBlocks.WEATHER_BOX_BLOCK.get()));
    }
}
