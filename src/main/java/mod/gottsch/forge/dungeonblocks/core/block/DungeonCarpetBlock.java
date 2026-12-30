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
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * A full block of carpet: a {@link PatternTileBlock} field, with a woven border along every side that
 * has no carpet of the same kind beside it. Any rectangle laid by hand comes out as one rug with its
 * border all the way round, and a strip one block wide as a runner.
 *
 * <p>Carpets of one weave are one kind, so a threadbare block joins into a rug with the carpet it is a
 * worn version of, and their patterns meet.
 *
 * <p>NORTH, EAST, SOUTH and WEST are true where the carpet carries on, as a fence's are. Unlike TILE
 * they follow the neighbours in {@code updateShape}, which is safe in world generation because it
 * looks only at the neighbour it is handed and never reads the level.
 *
 * <p>Only the four sides are tracked, not the diagonals, so at the inside corner of an L-shaped
 * carpet the two borders stop short of each other by the border's own width.
 *
 * <p>Textures from tools/gen_carpet_textures.py; models from ModBlockStateProvider#carpet.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class DungeonCarpetBlock extends PatternTileBlock {
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;

    private final DyeColor weave;

    /** @param weave which carpets it joins: those of the same weave */
    public DungeonCarpetBlock(DyeColor weave, Properties properties) {
        super(properties);
        this.weave = weave;
        registerDefaultState(defaultBlockState().setValue(NORTH, false).setValue(EAST, false)
                .setValue(SOUTH, false).setValue(WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            state = state.setValue(joined(side),
                    joins(context.getLevel().getBlockState(context.getClickedPos().relative(side))));
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                  BlockPos pos, BlockPos neighbourPos) {
        if (direction.getAxis().isHorizontal()) {
            state = state.setValue(joined(direction), joins(neighbour));
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    private boolean joins(BlockState neighbour) {
        return neighbour.getBlock() instanceof DungeonCarpetBlock carpet && carpet.weave == weave;
    }

    /** The property that says whether the carpet carries on past a horizontal side. */
    public static BooleanProperty joined(Direction side) {
        return PipeBlock.PROPERTY_BY_DIRECTION.get(side);
    }

    /** Turns the joined sides, and TILE as BlockPos#rotate turns a position, so the pattern stays whole. */
    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        int x = state.getValue(TILE) % SPAN;
        int z = state.getValue(TILE) / SPAN;
        BlockState turned = switch (rotation) {
            case CLOCKWISE_90 -> withColumn(state, -z, x);
            case CLOCKWISE_180 -> withColumn(state, -x, -z);
            case COUNTERCLOCKWISE_90 -> withColumn(state, z, -x);
            case NONE -> state;
        };
        for (Direction side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(joined(rotation.rotate(side)), state.getValue(joined(side)));
        }
        return turned;
    }

    /** As StructureTemplate mirrors a position: LEFT_RIGHT negates z, FRONT_BACK negates x. */
    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        int x = state.getValue(TILE) % SPAN;
        int z = state.getValue(TILE) / SPAN;
        BlockState turned = switch (mirror) {
            case LEFT_RIGHT -> withColumn(state, x, -z);
            case FRONT_BACK -> withColumn(state, -x, z);
            case NONE -> state;
        };
        for (Direction side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(joined(mirror.mirror(side)), state.getValue(joined(side)));
        }
        return turned;
    }

    private static BlockState withColumn(BlockState state, int x, int z) {
        return state.setValue(TILE, Math.floorMod(x, SPAN) + SPAN * Math.floorMod(z, SPAN));
    }

    /** Burns as vanilla's wool does. */
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 60;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 30;
    }
}
