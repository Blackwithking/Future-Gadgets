package com.futuregadgets.pocket;

import com.futuregadgets.block.AnywhereDoorBlock;
import com.futuregadgets.block.entity.AnywhereDoorBlockEntity;
import com.futuregadgets.gadget.GadgetConfig;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.OpenAnywhereDoorPacket;
import com.futuregadgets.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

public final class AnywhereDoorManager {
    private static final String REF_A = "FutureGadgetsDoorA";
    private static final String REF_B = "FutureGadgetsDoorB";

    private AnywhereDoorManager() {
    }

    public static boolean useDoor(ServerPlayer player, PocketData data, long now) {
        List<PortalRef> refs = getRefs(player);
        boolean creative = player.isCreative() || player.isSpectator();

        if (player.isShiftKeyDown()) {
            if (refs.isEmpty()) {
                PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_none", false);
                return false;
            }
            removeDoors(player, refs);
            setRefs(player, List.of());
            PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_recalled", true);
            return true;
        }

        if (refs.size() >= 2) {
            PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_max", false);
            return false;
        }

        if (!creative && !data.spendEnergy(GadgetConfig.resolvedEnergy(GadgetType.ANYWHERE_DOOR))) {
            PocketHelper.feedback(player, "message.futuregadgets.no_energy", false);
            return false;
        }

        BlockPos pos = findPlacement(player);
        if (pos == null) {
            PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_no_space", false);
            return false;
        }

        ServerLevel level = player.serverLevel();
        Direction facing = player.getDirection().getOpposite();
        BlockState state = ModBlocks.ANYWHERE_DOOR.get().defaultBlockState()
                .setValue(AnywhereDoorBlock.FACING, facing);
        level.setBlockAndUpdate(pos, state);

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof AnywhereDoorBlockEntity door)) {
            level.removeBlock(pos, false);
            PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_no_space", false);
            return false;
        }

        door.setOwner(player.getUUID());
        door.setEnergy(AnywhereDoorBlockEntity.CAPACITY);
        PortalRef current = new PortalRef(level.dimension().location(), pos);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                30, 0.4D, 0.9D, 0.4D, 0.08D);
        level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.25F);

        if (refs.size() == 1) {
            PortalRef firstRef = refs.get(0);
            ServerLevel firstLevel = level.getServer().getLevel(firstRef.dimensionKey());
            if (firstLevel != null
                    && firstLevel.getBlockEntity(firstRef.pos()) instanceof AnywhereDoorBlockEntity firstDoor) {
                firstDoor.setPartner(current);
                door.setPartner(firstRef);
                setRefs(player, List.of(firstRef, current));
                PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_linked", true);
            } else {
                setRefs(player, List.of(current));
                PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_first", true);
            }
        } else {
            setRefs(player, List.of(current));
            PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_first", true);
        }

        if (!creative) {
            data.setCooldown(GadgetType.ANYWHERE_DOOR, now + GadgetType.ANYWHERE_DOOR.cooldownTicks());
        }
        return true;
    }

    @Nullable
    private static BlockPos findPlacement(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<BlockPos> candidates = new ArrayList<>();
        HitResult hit = player.pick(6.0D, 1.0F, false);
        if (hit instanceof BlockHitResult blockHit) {
            candidates.add(blockHit.getBlockPos().relative(blockHit.getDirection()));
        }
        Direction facing = player.getDirection();
        BlockPos base = player.blockPosition();
        candidates.add(base.relative(facing, 2));
        candidates.add(base.relative(facing, 3));
        candidates.add(base.above());
        candidates.add(base.relative(facing, 1).above());

        for (BlockPos pos : candidates) {
            if (!canPlace(level, player, pos)) {
                continue;
            }
            return pos;
        }
        return null;
    }

    private static boolean canPlace(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() instanceof AnywhereDoorBlock
                || level.getBlockState(pos.above()).getBlock() instanceof AnywhereDoorBlock) {
            return false;
        }
        if (!level.getBlockState(pos).canBeReplaced() || !level.getBlockState(pos.above()).canBeReplaced()) {
            return false;
        }
        AABB doorBox = new AABB(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0D, pos.getY() + 2.0D, pos.getZ() + 1.0D);
        return !player.getBoundingBox().intersects(doorBox);
    }

    public static void openGui(ServerPlayer player, AnywhereDoorBlockEntity door) {
        PortalRef partner = door.getPartner();
        ModNetwork.sendToPlayer(player, new OpenAnywhereDoorPacket(
                door.getBlockPos(),
                door.getEnergy(),
                partner == null ? "" : partner.dimension().toString(),
                partner == null ? BlockPos.ZERO : partner.pos(),
                partner != null,
                listDimensions(player)
        ));
    }

    public static List<String> listDimensions(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return List.of();
        }
        List<String> dimensions = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            dimensions.add(level.dimension().location().toString());
        }
        return dimensions;
    }

    public static void teleport(ServerPlayer player, AnywhereDoorBlockEntity door) {
        if (!(player.level() instanceof ServerLevel sourceLevel)) {
            return;
        }
        if (!door.isOwner(player) && !player.isCreative()) {
            fail(player, "message.futuregadgets.not_owner");
            return;
        }
        PortalRef partner = door.getPartner();
        if (partner == null) {
            fail(player, "message.futuregadgets.anywhere_door_unlinked");
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerLevel targetLevel = server.getLevel(partner.dimensionKey());
        if (targetLevel == null) {
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }
        if (!targetLevel.hasChunksAt(partner.pos().offset(-1, -1, -1), partner.pos().offset(1, 2, 1))
                || !isWithinDoorFootprint(targetLevel, partner.pos())) {
            door.setPartner(null);
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }

        BlockEntity targetEntity = targetLevel.getBlockEntity(partner.pos());
        if (!(targetEntity instanceof AnywhereDoorBlockEntity targetDoor)
                || !(targetLevel.getBlockState(partner.pos()).getBlock() instanceof AnywhereDoorBlock)) {
            door.setPartner(null);
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }
        PortalRef sourceRef = new PortalRef(sourceLevel.dimension().location(), door.getBlockPos());
        if (targetDoor.getPartner() == null || !targetDoor.getPartner().isSameBlock(sourceRef)) {
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }
        doTeleport(player, door, targetLevel, partner.pos(), true);
    }

    public static void teleportTo(ServerPlayer player, AnywhereDoorBlockEntity door,
                                  String dimension, int x, int y, int z) {
        if (!door.isOwner(player) && !player.isCreative()) {
            fail(player, "message.futuregadgets.not_owner");
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        net.minecraft.resources.ResourceLocation dimensionId =
                net.minecraft.resources.ResourceLocation.tryParse(dimension);
        if (dimensionId == null) {
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }
        ServerLevel targetLevel = server.getLevel(
                net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.DIMENSION, dimensionId));
        if (targetLevel == null) {
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }
        int minY = targetLevel.getMinBuildHeight();
        int maxY = targetLevel.getMaxBuildHeight() - 2;
        if (y < minY || y > maxY) {
            fail(player, "message.futuregadgets.anywhere_door_void");
            return;
        }
        BlockPos arrival = new BlockPos(x, y, z);
        if (!isWithinDoorFootprint(targetLevel, arrival)) {
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }
        if (!targetLevel.hasChunksAt(arrival.offset(-1, -1, -1), arrival.offset(1, 2, 1))) {
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }
        if (!isOldPartnerChunkLoaded(server, door)) {
            fail(player, "message.futuregadgets.anywhere_door_invalid");
            return;
        }
        if (!hasGroundBelow(targetLevel, arrival)) {
            fail(player, "message.futuregadgets.anywhere_door_void");
            return;
        }
        boolean creative = player.isCreative() || player.isSpectator();
        if (!creative && !door.spendEnergy(AnywhereDoorBlockEntity.TELEPORT_COST)) {
            fail(player, "message.futuregadgets.anywhere_door_no_energy");
            return;
        }

        ServerLevel sourceLevel = player.serverLevel();
        discardPartner(sourceLevel, door);
        clearArrivalArea(targetLevel, arrival, false);
        ensurePlatform(targetLevel, arrival);

        BlockPos destinationPos = findDoorSpot(targetLevel, arrival);
        if (destinationPos == null) {
            destinationPos = forceDoorSpot(targetLevel, arrival);
        }
        AnywhereDoorBlockEntity destination = destinationPos == null
                ? null
                : createDoor(targetLevel, destinationPos, player);
        PortalRef sourceRef = new PortalRef(sourceLevel.dimension().location(), door.getBlockPos());
        if (destination != null && destinationPos != null) {
            PortalRef destinationRef = new PortalRef(targetLevel.dimension().location(), destinationPos);
            door.setPartner(destinationRef);
            destination.setPartner(sourceRef);
            setRefs(player, List.of(sourceRef, destinationRef));
            sourceLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    destinationPos.getX() + 0.5D, destinationPos.getY() + 1.0D, destinationPos.getZ() + 0.5D,
                    30, 0.4D, 0.9D, 0.4D, 0.08D);
            PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_created_destination", true);
        } else {
            setRefs(player, List.of(sourceRef));
            PocketHelper.feedback(player, "message.futuregadgets.anywhere_door_no_destination_space", false);
        }

        sourceLevel.sendParticles(ParticleTypes.PORTAL,
                door.getBlockPos().getX() + 0.5D, door.getBlockPos().getY() + 1.0D, door.getBlockPos().getZ() + 0.5D,
                40, 0.4D, 0.9D, 0.4D, 0.25D);
        targetLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                arrival.getX() + 0.5D, arrival.getY() + 1.0D, arrival.getZ() + 0.5D,
                50, 0.45D, 1.0D, 0.45D, 0.2D);
        sourceLevel.playSound(null, door.getBlockPos(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.5F, 1.0F);
        targetLevel.playSound(null, arrival, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.5F, 1.0F);

        player.stopRiding();
        player.teleportTo(targetLevel,
                arrival.getX() + 0.5D,
                arrival.getY(),
                arrival.getZ() + 0.5D,
                player.getYRot(),
                player.getXRot());
        player.setPortalCooldown(60);
        player.resetFallDistance();
        player.displayClientMessage(Component.translatable("message.futuregadgets.anywhere_door_traveled"), true);
    }

    private static void discardPartner(ServerLevel sourceLevel, AnywhereDoorBlockEntity sourceDoor) {
        PortalRef old = sourceDoor.getPartner();
        if (old == null || old.isSameBlock(new PortalRef(sourceLevel.dimension().location(), sourceDoor.getBlockPos()))) {
            sourceDoor.setPartner(null);
            return;
        }
        sourceDoor.setPartner(null);
        ServerLevel oldLevel = sourceLevel.getServer().getLevel(old.dimensionKey());
        if (oldLevel == null) {
            return;
        }
        if (oldLevel.getBlockEntity(old.pos()) instanceof AnywhereDoorBlockEntity oldDoor) {
            oldDoor.setPartner(null);
            oldDoor.setChanged();
        }
        if (oldLevel.getBlockState(old.pos()).getBlock() instanceof AnywhereDoorBlock) {
            oldLevel.removeBlock(old.pos(), false);
            oldLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    old.pos().getX() + 0.5D, old.pos().getY() + 1.0D, old.pos().getZ() + 0.5D,
                    24, 0.35D, 0.8D, 0.35D, 0.06D);
        }
    }

    private static boolean hasGroundBelow(ServerLevel level, BlockPos pos) {
        for (int y = pos.getY() - 1; y >= level.getMinBuildHeight(); y--) {
            BlockState state = level.getBlockState(new BlockPos(pos.getX(), y, pos.getZ()));
            if (!state.isAir() && state.getFluidState().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static void ensurePlatform(ServerLevel level, BlockPos arrival) {
        BlockPos below = arrival.below();
        if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            return;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = below.offset(dx, 0, dz);
                BlockState state = level.getBlockState(pos);
                if (state.hasBlockEntity()) {
                    continue;
                }
                if (state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty()) {
                    level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                }
            }
        }
        level.sendParticles(ParticleTypes.CLOUD,
                arrival.getX() + 0.5D, below.getY() + 1.0D, arrival.getZ() + 0.5D,
                16, 0.6D, 0.1D, 0.6D, 0.02D);
    }

    @Nullable
    private static BlockPos findDoorSpot(ServerLevel level, BlockPos arrival) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                BlockPos pos = arrival.offset(dx, 0, dz);
                if (canPlaceDoorAt(level, pos, arrival)) {
                    return pos;
                }
            }
        }
        return null;
    }

    @Nullable
    private static BlockPos forceDoorSpot(ServerLevel level, BlockPos arrival) {
        int[][] offsets = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        for (int[] offset : offsets) {
            BlockPos pos = arrival.offset(offset[0], 0, offset[1]);
            BlockState state = level.getBlockState(pos);
            BlockState above = level.getBlockState(pos.above());
            if (canReplaceForDoor(level, pos, state) && canReplaceForDoor(level, pos.above(), above)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean canReplaceForDoor(ServerLevel level, BlockPos pos, BlockState state) {
        return !state.hasBlockEntity()
                && state.getFluidState().isEmpty()
                && state.getDestroySpeed(level, pos) >= 0.0F
                && state.canBeReplaced();
    }

    private static boolean isWithinDoorFootprint(ServerLevel level, BlockPos arrival) {
        return level.getWorldBorder().isWithinBounds(arrival.offset(-1, 0, -1))
                && level.getWorldBorder().isWithinBounds(arrival.offset(1, 0, 1));
    }

    private static boolean isOldPartnerChunkLoaded(MinecraftServer server, AnywhereDoorBlockEntity door) {
        PortalRef partner = door.getPartner();
        if (partner == null) {
            return true;
        }
        ServerLevel partnerLevel = server.getLevel(partner.dimensionKey());
        return partnerLevel != null && partnerLevel.hasChunkAt(partner.pos());
    }

    private static boolean canPlaceDoorAt(ServerLevel level, BlockPos pos, BlockPos arrival) {
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 2;
        if (pos.getY() < minY || pos.getY() > maxY) {
            return false;
        }
        if (!level.getBlockState(pos).canBeReplaced() || !level.getBlockState(pos.above()).canBeReplaced()) {
            return false;
        }
        AABB arrivalBox = new AABB(arrival.getX() + 0.2D, arrival.getY(), arrival.getZ() + 0.2D,
                arrival.getX() + 0.8D, arrival.getY() + 1.8D, arrival.getZ() + 0.8D);
        AABB doorBox = new AABB(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0D, pos.getY() + 2.0D, pos.getZ() + 1.0D);
        return !arrivalBox.intersects(doorBox);
    }

    @Nullable
    private static AnywhereDoorBlockEntity createDoor(ServerLevel level, BlockPos pos, ServerPlayer player) {
        BlockState state = ModBlocks.ANYWHERE_DOOR.get().defaultBlockState()
                .setValue(AnywhereDoorBlock.FACING, player.getDirection().getOpposite());
        level.setBlockAndUpdate(pos, state);
        if (level.getBlockEntity(pos) instanceof AnywhereDoorBlockEntity door) {
            door.setOwner(player.getUUID());
            door.setEnergy(AnywhereDoorBlockEntity.CAPACITY);
            level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.25F);
            return door;
        }
        return null;
    }

    private static void doTeleport(ServerPlayer player, AnywhereDoorBlockEntity door,
                                   ServerLevel targetLevel, BlockPos targetPos, boolean skipCenter) {
        if (!(player.level() instanceof ServerLevel sourceLevel)) {
            return;
        }
        if (!(player.isCreative() || player.isSpectator())
                && !door.spendEnergy(AnywhereDoorBlockEntity.TELEPORT_COST)) {
            fail(player, "message.futuregadgets.anywhere_door_no_energy");
            return;
        }

        clearArrivalArea(targetLevel, targetPos, skipCenter);
        sourceLevel.sendParticles(ParticleTypes.PORTAL,
                door.getBlockPos().getX() + 0.5D, door.getBlockPos().getY() + 1.0D, door.getBlockPos().getZ() + 0.5D,
                40, 0.4D, 0.9D, 0.4D, 0.25D);
        targetLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                targetPos.getX() + 0.5D, targetPos.getY() + 1.0D, targetPos.getZ() + 0.5D,
                50, 0.45D, 1.0D, 0.45D, 0.2D);
        sourceLevel.playSound(null, door.getBlockPos(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.5F, 1.0F);
        targetLevel.playSound(null, targetPos, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.5F, 1.0F);

        player.stopRiding();
        player.teleportTo(targetLevel,
                targetPos.getX() + 0.5D,
                targetPos.getY(),
                targetPos.getZ() + 0.5D,
                player.getYRot(),
                player.getXRot());
        player.setPortalCooldown(60);
        player.resetFallDistance();
        player.displayClientMessage(Component.translatable("message.futuregadgets.anywhere_door_traveled"), true);
    }

    private static void fail(ServerPlayer player, String messageKey) {
        PocketHelper.feedback(player, messageKey, false);
        player.setPortalCooldown(20);
    }

    /**
     * 出口被方块堵住时，清理周围 3x3x3 的一小片区域。
     * 跳过方块实体、流体与不可破坏方块，避免误删箱子/基岩。
     * 配对传送跳过门方块本身；自定义坐标允许清理目标位置。
     */
    private static void clearArrivalArea(ServerLevel level, BlockPos center, boolean skipCenter) {
        BlockPos min = center.offset(-1, 0, -1);
        BlockPos max = center.offset(1, 2, 1);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (skipCenter && pos.equals(center)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.getBlock() instanceof AnywhereDoorBlock
                    || !state.getFluidState().isEmpty()
                    || state.hasBlockEntity()
                    || state.getDestroySpeed(level, pos) < 0.0F) {
                continue;
            }
            level.destroyBlock(pos, false);
        }
    }

    public static List<PortalRef> getRefs(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        List<PortalRef> refs = new ArrayList<>(2);
        addRefFromTag(tag, REF_A, refs);
        addRefFromTag(tag, REF_B, refs);
        List<PortalRef> valid = new ArrayList<>(2);
        for (PortalRef ref : refs) {
            if (isValidRef(player, ref) && valid.stream().noneMatch(ref::isSameBlock)) {
                valid.add(ref);
            }
        }
        if (valid.size() != refs.size()) {
            setRefs(player, valid);
        }
        return valid;
    }

    private static void addRefFromTag(CompoundTag tag, String key, List<PortalRef> refs) {
        if (tag.contains(key)) {
            PortalRef ref = PortalRef.load(tag.getCompound(key));
            if (ref != null) {
                refs.add(ref);
            }
        }
    }

    private static boolean isValidRef(ServerPlayer player, PortalRef ref) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        ServerLevel level = server.getLevel(ref.dimensionKey());
        if (level == null || !level.hasChunkAt(ref.pos())) {
            return false;
        }
        BlockState state = level.getBlockState(ref.pos());
        if (!(state.getBlock() instanceof AnywhereDoorBlock)) {
            return false;
        }
        return level.getBlockEntity(ref.pos()) instanceof AnywhereDoorBlockEntity door
                && (door.getOwner() == null || door.getOwner().equals(player.getUUID()));
    }

    public static void setRefs(ServerPlayer player, List<PortalRef> refs) {
        CompoundTag tag = player.getPersistentData();
        tag.remove(REF_A);
        tag.remove(REF_B);
        for (int i = 0; i < Math.min(2, refs.size()); i++) {
            tag.put(i == 0 ? REF_A : REF_B, refs.get(i).save());
        }
    }

    public static void copyRefs(ServerPlayer from, ServerPlayer to) {
        CompoundTag fromTag = from.getPersistentData();
        CompoundTag toTag = to.getPersistentData();
        if (fromTag.contains(REF_A)) {
            toTag.put(REF_A, fromTag.getCompound(REF_A).copy());
        }
        if (fromTag.contains(REF_B)) {
            toTag.put(REF_B, fromTag.getCompound(REF_B).copy());
        }
        List<PortalRef> refs = getRefs(to);
        setRefs(to, refs);
    }

    private static void removeDoors(ServerPlayer player, List<PortalRef> refs) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        for (PortalRef ref : refs) {
            ServerLevel level = server.getLevel(ref.dimensionKey());
            if (level == null || !(level.getBlockState(ref.pos()).getBlock() instanceof AnywhereDoorBlock)) {
                continue;
            }
            if (level.getBlockEntity(ref.pos()) instanceof AnywhereDoorBlockEntity door) {
                door.removePartnerAndSelfLink();
            }
            level.removeBlock(ref.pos(), false);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    ref.pos().getX() + 0.5D, ref.pos().getY() + 1.0D, ref.pos().getZ() + 0.5D,
                    20, 0.35D, 0.8D, 0.35D, 0.08D);
        }
    }

    public static void clearRefsFor(ServerPlayer player) {
        setRefs(player, List.of());
    }

    public static Block getDoorBlock() {
        return ModBlocks.ANYWHERE_DOOR.get();
    }
}
