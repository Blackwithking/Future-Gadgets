package com.futuregadgets.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class BambooHorseEntity extends AbstractHorse {
    public BambooHorseEntity(EntityType<? extends BambooHorseEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.JUMP_STRENGTH, 1.1D)
                .add(Attributes.ARMOR, 5.0D);
    }

    public void prepareAsMount(java.util.UUID owner) {
        this.setTamed(true);
        this.setOwnerUUID(owner);
        this.setPersistenceRequired();
        this.inventory.setItem(0, new ItemStack(Items.SADDLE));
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        // 竹马没有可打开的箱子/装备界面：潜行右键也直接骑上去。
        if (this.isTamed() && player.isSecondaryUseActive()) {
            if (!this.isVehicle()) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAMBOO_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAMBOO_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAMBOO_BREAK;
    }

    @Override
    protected float getSoundVolume() {
        return 0.9F;
    }

    @Override
    protected int getInventorySize() {
        return 1;
    }
}
