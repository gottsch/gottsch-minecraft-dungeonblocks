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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Wood panelling for a wall, the same on all four sides. A stack of it makes one wall from floor to
 * ceiling: a plinth, a square panel and a dado rail in the lowest block, a raised panel in each one
 * above, all in one tall sunk frame, and a cornice on the highest. The cornice and plinth are the
 * {@link GrandBookcaseBlock}'s, so they run straight on along a bookcase of the same height.
 *
 * <p>UP and DOWN are true where the panelling carries on. Nothing else is needed: the blocks beside
 * one always meet it at a stile. They follow the neighbours in {@code updateShape}, which looks only
 * at the neighbour it is handed, so world generation is safe, and turning a structure changes nothing.
 *
 * <p>Textures from tools/gen_panelling_textures.py; models from ModBlockStateProvider#panelling.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class PanellingBlock extends Block {
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;

    public PanellingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(UP, false).setValue(DOWN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        return defaultBlockState().setValue(UP, context.getLevel().getBlockState(pos.above()).is(this))
                .setValue(DOWN, context.getLevel().getBlockState(pos.below()).is(this));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                  BlockPos pos, BlockPos neighbourPos) {
        if (direction.getAxis() == Direction.Axis.Y) {
            state = state.setValue(direction == Direction.UP ? UP : DOWN, neighbour.is(this));
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    /** Burns as vanilla's planks do. */
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 20;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }
}
