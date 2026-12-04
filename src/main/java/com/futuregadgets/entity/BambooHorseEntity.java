package com.futuregadgets.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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
    private static final int HOP_TICKS = 8;
    private static final int HOP_PAUSE = 8;
    private static final double HOP_DISTANCE = 2.0D;
    private static final double HOP_HEIGHT = 1.2D;
    @Nullable
    private UUID owner;
    private int hopCooldown;
    private int hopTicks;
    private Vec3 hopStart = Vec3.ZERO;
    private Vec3 hopEnd = Vec3.ZERO;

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
        if (this.isAlive()) {
            if (!this.level().isClientSide) {
                this.resetFallDistance();
            }
            this.tickHop();
        }
    }

    /**
     * 服务端脚本化跳跃：每 16 tick 沿玩家视线方向跳 2 格。
     * 不依赖实体 physics/onGround，避免骑乘时服务端不再 travel 导致的平移或不动。
     */
    private void tickHop() {
        if (this.hopCooldown > 0) {
            this.hopCooldown--;
        }
        if (this.hopTicks > 0) {
            this.hopTicks--;
            float progress = 1.0F - this.hopTicks / (float) HOP_TICKS;
            double x = this.hopStart.x + (this.hopEnd.x - this.hopStart.x) * progress;
            double z = this.hopStart.z + (this.hopEnd.z - this.hopStart.z) * progress;
            double y = this.hopStart.y + Math.sin(Math.PI * progress) * HOP_HEIGHT;
            this.setPos(x, y, z);
            this.setDeltaMovement(Vec3.ZERO);
            this.hurtMarked = true;
            this.updateRiderPosition();
            if (this.hopTicks <= 0) {
                this.hopCooldown = HOP_PAUSE;
            }
            return;
        }
        if (this.hopCooldown > 0 || !this.isVehicle()) {
            return;
        }
        if (!(this.getControllingPassenger() instanceof Player player) || !isCarrot(player)) {
            return;
        }

        this.setYRot(player.getYRot());
        this.yRotO = this.getYRot();
        this.setYHeadRot(player.getYRot());
        Vec3 forward = this.getForward();
        Vec3 target = this.position().add(forward.x * HOP_DISTANCE, 0.0D, forward.z * HOP_DISTANCE);
        net.minecraft.world.phys.AABB targetBox = this.getBoundingBox().move(
                forward.x * HOP_DISTANCE, 0.0D, forward.z * HOP_DISTANCE);
        if (!this.level().noCollision(this, targetBox)) {
            this.hopCooldown = HOP_PAUSE;
            return;
        }
        this.hopStart = this.position();
        this.hopEnd = target;
        this.hopTicks = HOP_TICKS;
        this.hopCooldown = HOP_TICKS + HOP_PAUSE;
        this.playSound(SoundEvents.BAMBOO_STEP, 0.8F, 1.15F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.1D, this.getZ(),
                    6, 0.2D, 0.05D, 0.2D, 0.01D);
        }
    }

    private void updateRiderPosition() {
        Vec3 forward = this.getForward().scale(0.55D);
        double x = this.getX() + forward.x;
        double y = this.getY() + 0.5D;
        double z = this.getZ() + forward.z;
        for (Entity passenger : this.getPassengers()) {
            passenger.setPos(x, y, z);
            passenger.setDeltaMovement(Vec3.ZERO);
            passenger.hurtMarked = true;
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
        return 0.5D;
    }

    @Override
    protected void positionRider(net.minecraft.world.entity.Entity passenger,
                                 net.minecraft.world.entity.Entity.MoveFunction moveFunction) {
        if (this.hasPassenger(passenger)) {
            Vec3 forward = this.getForward().scale(0.55D);
            moveFunction.accept(passenger,
                    this.getX() + forward.x,
                    this.getY() + 0.5D,
                    this.getZ() + forward.z);
        }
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
