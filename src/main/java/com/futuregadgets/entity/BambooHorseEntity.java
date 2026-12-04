package com.futuregadgets.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;

/**
 * 竹马：一根立起来的竹子。玩家骑在顶端，用胡萝卜钓竿指方向，
 * 每隔一小段时间向前跳一次。
 */
public class BambooHorseEntity extends Mob {
    private static final int HOP_INTERVAL = 10;
    @Nullable
    private UUID owner;

    public BambooHorseEntity(EntityType<? extends BambooHorseEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    public void prepareAsMount(UUID owner) {
        this.owner = owner;
        this.setPersistenceRequired();
        this.setHealth(this.getMaxHealth());
    }

    @Nullable
    public UUID getOwner() {
        return owner;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !this.isAlive()) {
            return;
        }
        this.resetFallDistance();
        if (!this.isVehicle() || this.tickCount % HOP_INTERVAL != 0) {
            return;
        }
        if (!(this.getControllingPassenger() instanceof Player player) || !isCarrot(player)) {
            return;
        }

        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0.0D, look.z);
        if (horizontal.lengthSqr() < 0.001D) {
            horizontal = new Vec3(player.getDirection().getStepX(), 0.0D, player.getDirection().getStepZ());
        }
        horizontal = horizontal.normalize().scale(0.55D);
        this.setDeltaMovement(horizontal.x, 0.55D, horizontal.z);
        this.hasImpulse = true;
        this.hurtMarked = true;
        this.setYRot(player.getYRot());
        this.yRotO = this.getYRot();
        this.setYHeadRot(player.getYRot());
        this.playSound(SoundEvents.BAMBOO_STEP, 0.8F, 1.15F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.1D, this.getZ(),
                    6, 0.2D, 0.05D, 0.2D, 0.01D);
        }
    }

    private static boolean isCarrot(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return main.is(Items.CARROT_ON_A_STICK) || off.is(Items.CARROT_ON_A_STICK);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) {
        return this.getPassengers().isEmpty()
                && passenger instanceof Player player
                && (this.owner == null || this.owner.equals(player.getUUID()));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isVehicle() || (this.owner != null && !this.owner.equals(player.getUUID()))) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public double getPassengersRidingOffset() {
        return 1.7D;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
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
        return 0.8F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.owner != null) {
            tag.putUUID("Owner", this.owner);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }
}
