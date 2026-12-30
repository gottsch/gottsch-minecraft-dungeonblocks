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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;

/**
 * A 6px root that joins its neighbours in all six directions, as a chorus plant does, for roots
 * crossing a passage or bending round a corner.
 * <p>
 * It joins every other gnarled root and the Thick Root on its own. A solid face it joins only
 * when it is placed against it (the face clicked), and it keeps that join for as long as the face
 * stays sturdy, so a root run along a ceiling does not sprout stubs into the floor and walls.
 *
 * @author Mark Gottschling on 12/06/2026
 */
public class GnarledRootBlock extends PipeBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public GnarledRootBlock(Properties properties) {
        super(0.1875F, properties);
        BlockState state = stateDefinition.any().setValue(WATERLOGGED, false);
        for (BooleanProperty side : PROPERTY_BY_DIRECTION.values()) {
            state = state.setValue(side, false);
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction against = context.getClickedFace().getOpposite();
        BlockState state = defaultBlockState().setValue(WATERLOGGED, Waterlogging.placedInWater(context));
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            BlockState neighbour = level.getBlockState(next);
            boolean join = isRoot(neighbour)
                    || direction == against && neighbour.isFaceSturdy(level, next, direction.getOpposite());
            state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), join);
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                  BlockPos pos, BlockPos neighbourPos) {
        Waterlogging.tickWater(state, level, pos);
        BooleanProperty side = PROPERTY_BY_DIRECTION.get(direction);
        boolean join = isRoot(neighbour)
                || state.getValue(side) && neighbour.isFaceSturdy(level, neighbourPos, direction.getOpposite());
        return state.setValue(side, join);
    }

    private static boolean isRoot(BlockState state) {
        return state.getBlock() instanceof GnarledRootBlock || state.is(ModBlocks.THICK_ROOT.get());
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return Waterlogging.fluid(state, super.getFluidState(state));
    }
}
