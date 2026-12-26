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
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * A ladder for tall bookcases: vanilla's in every way but its look. The highest block of a run hangs from
 * a brass rail and the lowest stands on brass castors. UP and DOWN are true where the run carries on, a
 * ladder of this kind facing the same way; they follow the neighbours in {@code updateShape}, which looks
 * only at the neighbour it is handed.
 *
 * <p>The models are blockbench/library_ladder.bbmodel. Climbing comes from the climbable tag.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class LibraryLadderBlock extends LadderBlock {
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;

    public LibraryLadderBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(UP, false).setValue(DOWN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        BlockPos pos = context.getClickedPos();
        return state.setValue(UP, joins(state, context.getLevel().getBlockState(pos.above())))
                .setValue(DOWN, joins(state, context.getLevel().getBlockState(pos.below())));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                  BlockPos pos, BlockPos neighbourPos) {
        BlockState updated = super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
        if (direction.getAxis() != Direction.Axis.Y || !updated.is(this)) {
            return updated;
        }
        return updated.setValue(direction == Direction.UP ? UP : DOWN, joins(updated, neighbour));
    }

    private boolean joins(BlockState state, BlockState neighbour) {
        return neighbour.is(this) && neighbour.getValue(FACING) == state.getValue(FACING);
    }
}
