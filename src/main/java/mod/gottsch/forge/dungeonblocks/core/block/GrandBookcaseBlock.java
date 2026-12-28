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
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * A full block of a tall bookcase, joining as every {@link JoinedCaseBlock} does, with rows of books
 * that run on from block to block.
 *
 * <p>COLUMN and LAYER pick this block's slice of the books, three blocks wide and three high, from its
 * position when placed. COLUMN counts to the right as seen from in front, so a structure that turns a
 * bookcase turns its FACING and nothing else.
 *
 * <p>Textures from tools/gen_bookcase_textures.py; models from ModBlockStateProvider#bookcase.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class GrandBookcaseBlock extends JoinedCaseBlock {
    /** The books' repeat in blocks, both ways. */
    public static final int SPAN = 3;
    public static final IntegerProperty COLUMN = IntegerProperty.create("column", 0, SPAN - 1);
    public static final IntegerProperty LAYER = IntegerProperty.create("layer", 0, SPAN - 1);

    public GrandBookcaseBlock(WoodType wood, Properties properties) {
        super(wood, properties);
        registerDefaultState(defaultBlockState().setValue(COLUMN, 0).setValue(LAYER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLUMN, LAYER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        BlockPos pos = context.getClickedPos();
        return state.setValue(COLUMN, Math.floorMod(along(pos, state.getValue(FACING)), SPAN))
                .setValue(LAYER, Math.floorMod(pos.getY(), SPAN));
    }

    /** A mirrored bookcase's columns count the other way. */
    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = super.mirror(state, mirror);
        return mirror == Mirror.NONE ? mirrored : mirrored.setValue(COLUMN, Math.floorMod(-state.getValue(COLUMN), SPAN));
    }
}
