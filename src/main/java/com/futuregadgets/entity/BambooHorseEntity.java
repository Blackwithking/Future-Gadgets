package com.futuregadgets.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
 * 竹马：玩家正前方立着一根 3 格高的竹子，玩家踩在实体中心上方的横向短竹踏板上，
 * 手持胡萝卜钓竿时每隔一小段时间沿玩家朝向跳跃一次。
 * <p>
 * 跳跃使用真实物理：落地且冷却结束时只赋予一个初始速度（向上 + 向前），
 * 空中轨迹完全交给原版重力和摩擦计算，就像原版马的跳跃一样；
 * 服务端通过速度包把初速度同步给客户端，客户端用原版 lerp 平滑跟随，
 * 不再用脚本逐 tick setPos，跳跃动画因此不再僵硬。
 */
public class BambooHorseEntity extends Mob {
    private static final int HOP_COOLDOWN_TICKS = 14;
    private static final double HOP_FORWARD_SPEED = 0.30D;
    private static final double HOP_UPWARD_SPEED = 0.42D;
    /** 金胡萝卜加速：持续 2 分钟，跳得更远也更频繁。 */
    private static final int BOOST_TICKS = 2 * 60 * 20;
    private static final double BOOST_FORWARD_SPEED = 0.48D;
    private static final int BOOST_HOP_COOLDOWN_TICKS = 10;

    @Nullable
    private UUID owner;
    private int hopCooldown;
    private int boostTicks;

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
        if (this.isAlive() && !this.level().isClientSide) {
            this.resetFallDistance();
            if (this.hopCooldown > 0) {
                this.hopCooldown--;
            }
            if (this.boostTicks > 0) {
                this.boostTicks--;
            }
            this.tryHop();
        }
    }

    /** 是否处于金胡萝卜加速中。 */
    public boolean isBoosted() {
        return this.boostTicks > 0;
    }

    // Forge 骑乘姿势钩子：返回 false 让玩家骑乘时保持站立（默认是坐姿），
    // 玩家正好站在横向短竹竿上，像踩高跷一样骑竹马。
    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    /**
     * 落地、被骑、骑手手持胡萝卜钓竿且冷却结束时起跳：
     * 只设置一次初速度，随后的抛物线由原版物理在两端各自模拟，动画自然。
     * 金胡萝卜加速期间跳得更远、间隔更短。
     */
    private void tryHop() {
        if (this.hopCooldown > 0 || !this.onGround() || !this.isVehicle()) {
            return;
        }
        if (!(this.getFirstPassenger() instanceof Player player) || !isCarrot(player)) {
            return;
        }
        boolean boosted = this.isBoosted();
        double forwardSpeed = boosted ? BOOST_FORWARD_SPEED : HOP_FORWARD_SPEED;
        this.setYRot(player.getYRot());
        this.setYHeadRot(player.getYRot());
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.getYRot());
        this.setDeltaMovement(
                forward.x * forwardSpeed,
                HOP_UPWARD_SPEED,
                forward.z * forwardSpeed);
        // hasImpulse 让服务端立刻广播速度包，客户端同步预测同一条抛物线；
        // 不用 hurtMarked（强制传送包会绕过插值，正是之前动画僵硬的原因之一）。
        this.hasImpulse = true;
        this.hopCooldown = boosted ? BOOST_HOP_COOLDOWN_TICKS : HOP_COOLDOWN_TICKS;
        this.playSound(SoundEvents.BAMBOO_STEP, 0.8F, boosted ? 1.3F : 1.15F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.1D, this.getZ(),
                    6, 0.2D, 0.05D, 0.2D, 0.01D);
            if (boosted) {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.8D, this.getZ(),
                        2, 0.15D, 0.1D, 0.15D, 0.02D);
            }
        }
    }

    private static boolean isCarrot(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return main.is(Items.CARROT_ON_A_STICK) || off.is(Items.CARROT_ON_A_STICK);
    }

    // 不再 override getControllingPassenger：Mob 默认对玩家乘客返回 null，
    // 客户端因此不进入“本地接管”模式，而是像普通远程生物一样用 lerp 平滑跟随服务端位置。

    @Override
    protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) {
        return this.getPassengers().isEmpty()
                && passenger instanceof Player player
                && (this.owner == null || this.owner.equals(player.getUUID()));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        boolean ownerOk = this.owner == null || this.owner.equals(player.getUUID());
        // 喂金胡萝卜：竹马加速 2 分钟。未骑乘时喂食后不自动骑乘（再右键一次才骑）；
        // 骑乘中骑手也可以直接喂自己脚下的竹马。
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.GOLDEN_CARROT) && ownerOk
                && (!this.isVehicle() || this.getFirstPassenger() == player)) {
            if (!this.level().isClientSide) {
                this.boostTicks = BOOST_TICKS;
                if (!player.isCreative()) {
                    held.shrink(1);
                }
                this.playSound(SoundEvents.HORSE_EAT, 1.0F, 1.2F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            this.getX(), this.getY() + 1.4D, this.getZ(),
                            8, 0.35D, 0.5D, 0.35D, 0.05D);
                }
                player.displayClientMessage(
                        Component.translatable("message.futuregadgets.bamboo_horse_fed"), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.isVehicle() || !ownerOk) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            player.startRiding(this);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public double getPassengersRidingOffset() {
        // 与渲染的横向短竹踏板顶面一致：玩家脚底正好踩在踏板上。
        return 0.5D;
    }

    @Override
    protected void positionRider(net.minecraft.world.entity.Entity passenger,
                                 net.minecraft.world.entity.Entity.MoveFunction moveFunction) {
        if (this.hasPassenger(passenger)) {
            // 玩家立在实体中心的踏板上（原版骑马式跟随，由原版每 tick 调用）。
            moveFunction.accept(passenger,
                    this.getX(),
                    this.getY() + 0.5D,
                    this.getZ());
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
        if (this.boostTicks > 0) {
            tag.putInt("BoostTicks", this.boostTicks);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        this.boostTicks = tag.contains("BoostTicks") ? tag.getInt("BoostTicks") : 0;
    }
}
