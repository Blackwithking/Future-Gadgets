package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.List;

/**
 * 卡拉OK大王：便携卡拉OK机，内藏自动评分，且评分马屁程度可调。
 * MC 化：对附近玩家播报一段「谄媚评分」，并播放音符盒演奏；纯娱乐。
 */
public final class KaraokeKingGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.KARAOKE_KING;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        ServerPlayer player = ctx.player();
        if (!ctx.spendEnergy()) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        int score = 75 + player.getRandom().nextInt(26);
        for (int i = 0; i < 4; i++) {
            level.playSound(null,
                    player.getX() + (i % 2 == 0 ? 0.4D : -0.4D),
                    player.getY() + 1.0D,
                    player.getZ() + (i < 2 ? 0.4D : -0.4D),
                    SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.9F, 1.0F + i * 0.2F);
        }
        level.sendParticles(ParticleTypes.NOTE,
                player.getX(), player.getY() + 1.6D, player.getZ(),
                24, 0.6D, 0.4D, 0.6D, 1.0D);
        Component message = Component.translatable(
                "message.futuregadgets.karaoke_king_used", player.getDisplayName(), score);
        player.displayClientMessage(message, false);
        List<ServerPlayer> listeners = level.getPlayers(other -> other != player
                && other.distanceToSqr(player) < 256.0D);
        for (ServerPlayer listener : listeners) {
            listener.displayClientMessage(message, false);
        }
        ctx.setCooldown();
        return true;
    }
}
