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

import java.util.EnumMap;
import java.util.Map;

import mod.gottsch.forge.dungeonblocks.core.state.properties.BenchPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A writing desk with a leather top. Desks of the same wood facing the same way join side by side:
 * two make a desk with a pedestal of drawers at each end and a kneehole between, more make a long
 * reading table. One alone is a small desk, drawers one side and a panel leg the other. The drawers
 * are for show; the top is flat at the block's full height, so a tome or a lamp stands on it.
 *
 * <p>FACING is the side with the drawers, where someone sits. PART comes from the neighbours, as a
 * bench's does, START being the left end and END the right as seen from that side.
 *
 * <p>The models are blockbench/desk.bbmodel, a template per PART that datagen fills with each wood;
 * the tops are tools/gen_desk_textures.py's.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class DeskBlock extends Block implements SimpleWaterloggedBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<BenchPart> PART = EnumProperty.create("part", BenchPart.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final Map<Direction, Map<BenchPart, VoxelShape>> SHAPES = new EnumMap<>(Direction.class);

    static {
        // the model's boxes, facing north, so the left end as seen from in front is at x 16
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Map<BenchPart, VoxelShape> shapes = new EnumMap<>(BenchPart.class);
            VoxelShape run = Shapes.or(turned(facing, 0, 14, 0, 16, 16, 16), turned(facing, 0, 3, 14, 16, 14, 15));
            shapes.put(BenchPart.MIDDLE, run);
            shapes.put(BenchPart.SINGLE, Shapes.or(turned(facing, 0, 14, 0, 16, 16, 16), turned(facing, 1, 3, 14, 15, 14, 15),
                    turned(facing, 9, 0, 2, 15, 14, 15), turned(facing, 1, 0, 3, 3, 14, 15)));
            shapes.put(BenchPart.START, Shapes.or(turned(facing, 0, 14, 0, 16, 16, 16), turned(facing, 0, 3, 14, 15, 14, 15),
                    turned(facing, 6, 0, 2, 15, 14, 15)));
            shapes.put(BenchPart.END, Shapes.or(turned(facing, 0, 14, 0, 16, 16, 16), turned(facing, 1, 3, 14, 16, 14, 15),
                    turned(facing, 1, 0, 2, 10, 14, 15)));
            SHAPES.put(facing, shapes);
        }
    }

    /** A box as authored facing north, turned to `facing`. */
    private static VoxelShape turned(Direction facing, double x0, double y0, double z0, double x1, double y1, double z1) {
        return switch (facing) {
            case SOUTH -> box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
            case WEST -> box(z0, y0, 16 - x1, z1, y1, 16 - x0);
            case EAST -> box(16 - z1, y0, x0, 16 - z0, y1, x1);
            default -> box(x0, y0, z0, x1, y1, z1);
        };
    }

    public DeskBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, BenchPart.SINGLE)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING)).get(state.getValue(PART));
    }

    /** The drawers face the player; placed against the end of a desk, it carries that desk on. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockState against = context.getLevel().getBlockState(pos.relative(face.getOpposite()));
        if (face.getAxis().isHorizontal() && against.is(this) && against.getValue(FACING).getAxis() != face.getAxis()) {
            facing = against.getValue(FACING);
        }
        return defaultBlockState().setValue(FACING, facing).setValue(PART, part(context.getLevel(), pos, facing))
                .setValue(WATERLOGGED, Waterlogging.placedInWater(context));
    }

    /** This block's part of a run, from the desks to its left and right as seen from in front. */
    private BenchPart part(LevelAccessor level, BlockPos pos, Direction facing) {
        return BenchPart.of(joins(level.getBlockState(pos.relative(facing.getClockWise())), facing),
                joins(level.getBlockState(pos.relative(facing.getCounterClockWise())), facing));
    }

    private boolean joins(BlockState state, Direction facing) {
        return state.is(this) && state.getValue(FACING) == facing;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                  BlockPos pos, BlockPos neighbourPos) {
        Waterlogging.tickWater(state, level, pos);
        Direction facing = state.getValue(FACING);
        // only the neighbour handed over is looked at; the other side's join is already in PART
        BenchPart part = state.getValue(PART);
        if (direction == facing.getClockWise()) {
            state = state.setValue(PART, BenchPart.of(joins(neighbour, facing), !part.hasPositiveSupport()));
        } else if (direction == facing.getCounterClockWise()) {
            state = state.setValue(PART, BenchPart.of(!part.hasNegativeSupport(), joins(neighbour, facing)));
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    /** A mirrored desk's ends change places. */
    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }
        BenchPart part = state.getValue(PART);
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)))
                .setValue(PART, BenchPart.of(!part.hasPositiveSupport(), !part.hasNegativeSupport()));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return Waterlogging.fluid(state, super.getFluidState(state));
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }
}
