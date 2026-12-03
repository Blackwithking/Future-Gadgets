package com.futuregadgets.pocket;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

public record BarrierFilter(
        boolean monsters,
        boolean animals,
        boolean players,
        boolean items,
        boolean projectiles,
        boolean breakBlocks
) {
    public static BarrierFilter defaults() {
        return new BarrierFilter(true, true, false, false, true, false);
    }

    public boolean shouldRepel(Entity entity, Player owner) {
        if (entity == owner) {
            return false;
        }
        if (entity instanceof Mob mob && CharmedMobs.isCharmedBy(mob, owner)) {
            return false;
        }
        if (entity instanceof Player) {
            return this.players;
        }
        if (entity instanceof Projectile) {
            return this.projectiles;
        }
        if (entity instanceof ItemEntity) {
            return this.items;
        }
        if (entity instanceof Animal) {
            return this.animals;
        }
        if (entity instanceof Enemy) {
            return this.monsters;
        }
        if (entity instanceof Mob) {
            return this.monsters || this.animals;
        }
        return false;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.monsters);
        buf.writeBoolean(this.animals);
        buf.writeBoolean(this.players);
        buf.writeBoolean(this.items);
        buf.writeBoolean(this.projectiles);
        buf.writeBoolean(this.breakBlocks);
    }

    public static BarrierFilter decode(FriendlyByteBuf buf) {
        return new BarrierFilter(
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean()
        );
    }
}
