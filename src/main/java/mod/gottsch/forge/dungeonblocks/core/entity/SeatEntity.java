/*
 * This file is part of  DungeonBlocks.
 * Copyright (c) 2026 Mark Gottschling (gottsch)
 *
 * All rights reserved.
 *
 * DungeonBlocks is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * DungeonBlocks is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with DungeonBlocks.  If not, see <http://www.gnu.org/licenses/lgpl>.
 */
package mod.gottsch.forge.dungeonblocks.core.entity;

import mod.gottsch.forge.dungeonblocks.core.block.ArmchairBlock;
import mod.gottsch.forge.dungeonblocks.core.block.ChairBlock;
import mod.gottsch.forge.dungeonblocks.core.block.StoneBenchBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What a player sits on on a stone bench or a chair: an invisible entity they ride, one per block.
 * {@link #sit} makes one and seats the player; it removes itself as soon as no one is on it or its
 * block is no longer a seat, and it is never saved, so no empty seats are left about the world.
 * Standing up puts the player on top of the seat, or beside it if there is no room.
 *
 * @author Mark Gottschling on 11/04/2026
 */
public class SeatEntity extends Entity {
    /**
     * How far above the block the seat is. A rider's own offset (-0.35 for a player) puts their feet
     * below it, and a sitting player's seat is about 0.6 above their feet, so this sits them on the
     * bench's or chair's top at 9px. Tune in game if they float or sink.
     */
    private static final double SEAT_Y = 0.29;

    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    /** A block's `use`: an empty main hand sits the player down on it, if no one is sitting there. */
    public static InteractionResult use(Level level, BlockPos pos, Player player, InteractionHand hand) {
        // main hand only: otherwise an item in the main hand passes, and the empty off hand sits
        if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty() || player.isShiftKeyDown()
                || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return sit(level, pos, player) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    /** Seats the player on the seat at `pos`, unless someone already sits there. */
    public static boolean sit(Level level, BlockPos pos, Player player) {
        if (!level.getEntitiesOfClass(SeatEntity.class, new AABB(pos)).isEmpty()) {
            return false;
        }
        SeatEntity seat = new SeatEntity(ModEntityTypes.SEAT.get(), level);
        seat.setPos(pos.getX() + 0.5, pos.getY() + SEAT_Y, pos.getZ() + 0.5);
        if (!level.addFreshEntity(seat)) {
            return false;
        }
        if (!player.startRiding(seat)) {
            seat.discard();
            return false;
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (getPassengers().isEmpty()
                || !isSeat(level().getBlockState(blockPosition()).getBlock()))) {
            ejectPassengers();
            discard();
        }
    }

    private static boolean isSeat(Block block) {
        return block instanceof StoneBenchBlock || block instanceof ChairBlock
                || block instanceof ArmchairBlock;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0;
    }

    /** Stand up on the seat where there is headroom, else on a free spot beside it. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        BlockPos pos = blockPosition();
        Vec3 on = DismountHelper.findSafeDismountLocation(passenger.getType(), level(), pos, false);
        if (on != null) {
            return on;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Vec3 beside = DismountHelper.findSafeDismountLocation(passenger.getType(), level(), pos.relative(side), false);
            if (beside != null) {
                return beside;
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    /** Never saved: a seat only exists while someone sits on it. */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
