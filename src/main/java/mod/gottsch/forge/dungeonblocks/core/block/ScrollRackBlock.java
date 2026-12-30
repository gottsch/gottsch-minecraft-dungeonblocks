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
package mod.gottsch.forge.dungeonblocks.core.block;

import mod.gottsch.forge.dungeonblocks.core.blockentity.ScrollRackBlockEntity;
import mod.gottsch.forge.dungeonblocks.core.item.ScrollItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * An open wooden rack with an X of boards across it, making four slots of three scrolls each. Use a
 * scroll on a slot to lay it there; use an empty hand to take the last one laid in it back. If that slot
 * is full (or, taking, empty) the next nearest is used. Breaking the rack drops what it holds.
 *
 * <p>The scrolls live in {@link ScrollRackBlockEntity}, not in the blockstate, which would need over a
 * thousand states to count them. ScrollRackModel adds them to the rack's own model when the chunk
 * is built, so they cost nothing per frame. Every design looks the same rolled up, so the model needs to
 * know only which places are taken.
 *
 * <p>Slots are numbered round the X from the top, by where they lie in the model facing north: top, +x,
 * bottom, -x. The model is blockbench/scroll_rack.bbmodel.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class ScrollRackBlock extends HorizontalDirectionalBlock implements EntityBlock, SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final int SLOTS = 4;
    /** How many scrolls a slot holds. */
    public static final int DEPTH = 3;

    /** The case alone; the scrolls stick out in front of it. */
    private static final VoxelShape NORTH = Block.box(0, 0, 3, 16, 16, 16);
    private static final VoxelShape SOUTH = Block.box(0, 0, 0, 16, 16, 13);
    private static final VoxelShape WEST = Block.box(3, 0, 0, 16, 16, 16);
    private static final VoxelShape EAST = Block.box(0, 0, 0, 13, 16, 16);

    public ScrollRackBlock(Properties properties) {
        super(properties);
        // WATERLOGGED set explicitly: stateDefinition.any() would leave it true
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ScrollRackBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    /** The front faces the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, Waterlogging.placedInWater(context));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hit.getDirection() == state.getValue(FACING).getOpposite()
                || !(level.getBlockEntity(pos) instanceof ScrollRackBlockEntity rack)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        int aimed = aimedSlot(state, pos, hit.getLocation());
        if (held.getItem() instanceof ScrollItem) {
            int slot = nearestSlot(rack, aimed, true);
            if (slot < 0) {
                // full: not PASS, which would lay the scroll on the floor in front
                return InteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                player.awardStat(Stats.ITEM_USED.get(held.getItem()));
                rack.add(slot, held.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_INSERT, SoundSource.BLOCKS, 1.0F, 1.2F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        // main hand only: with anything in the main hand, the off hand must not take a scroll
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND) {
            int slot = nearestSlot(rack, aimed, false);
            if (slot < 0) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                player.setItemInHand(hand, rack.take(slot));
                level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.BLOCKS, 1.0F, 1.2F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    /** The slot clicked: which side of both boards of the X, in the model facing north. */
    private static int aimedSlot(BlockState state, BlockPos pos, Vec3 hit) {
        double x = hit.x - pos.getX();
        double z = hit.z - pos.getZ();
        double across = switch (state.getValue(FACING)) {
            case SOUTH -> 1 - x;
            case EAST -> z;
            case WEST -> 1 - z;
            default -> x;
        } - 0.5;
        double up = hit.y - pos.getY() - 0.5;
        if (Math.abs(up) >= Math.abs(across)) {
            return up > 0 ? 0 : 2;
        }
        return across > 0 ? 1 : 3;
    }

    /** The slot at or nearest `aimed` with room (or, for `room` false, with a scroll in it); -1 if none. */
    private static int nearestSlot(ScrollRackBlockEntity rack, int aimed, boolean room) {
        for (int turn : new int[] {0, 1, 3, 2}) {
            int slot = (aimed + turn) % SLOTS;
            int count = rack.count(slot);
            if (room ? count < DEPTH : count > 0) {
                return slot;
            }
        }
        return -1;
    }

    /** Breaking the rack drops what it holds. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof ScrollRackBlockEntity rack) {
                Containers.dropContents(level, pos, rack.getItems());
            }
            super.onRemove(state, level, pos, newState, moved);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                  BlockPos pos, BlockPos neighbourPos) {
        Waterlogging.tickWater(state, level, pos);
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return Waterlogging.fluid(state, super.getFluidState(state));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    /** Burns as a bookshelf does, unless it stands in water. */
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(WATERLOGGED) ? 0 : 20;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(WATERLOGGED) ? 0 : 30;
    }
}
