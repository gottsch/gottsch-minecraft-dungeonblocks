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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.WoodType;

/**
 * A full block of a tall wooden case, as the {@link GrandBookcaseBlock} and {@link LibraryCabinetBlock}
 * are. Cases of any kind in the same wood and facing the same way join into one piece of furniture: the frame is drawn only
 * round the outside, with a cornice along the top, a plinth along the bottom and an upright at each
 * end. The kinds share the frame's models.
 *
 * <p>LEFT, RIGHT, UP and DOWN are true where the case carries on, left and right as seen from in
 * front. They follow the neighbours in {@code updateShape}, which looks only at the neighbour it is
 * handed and never reads the level, so world generation is safe.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public abstract class JoinedCaseBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");

    private final WoodType wood;

    protected JoinedCaseBlock(WoodType wood, Properties properties) {
        super(properties);
        this.wood = wood;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(LEFT, false).setValue(RIGHT, false).setValue(UP, false).setValue(DOWN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT, RIGHT, UP, DOWN);
    }

    /** The front faces the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        for (Direction side : Direction.values()) {
            state = join(state, side, context.getLevel().getBlockState(context.getClickedPos().relative(side)));
        }
        return state;
    }

    /** How far along a case facing `facing` a block is, counting to the right as seen from in front. */
    protected static int along(BlockPos pos, Direction facing) {
        Direction right = facing.getCounterClockWise();
        return pos.getX() * right.getStepX() + pos.getZ() * right.getStepZ();
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                  BlockPos pos, BlockPos neighbourPos) {
        return super.updateShape(join(state, direction, neighbour), direction, neighbour, level, pos, neighbourPos);
    }

    /** The state with `side` joined, or not, to the block there; the front and back never join. */
    private BlockState join(BlockState state, Direction side, BlockState neighbour) {
        Direction facing = state.getValue(FACING);
        if (side.getAxis() == facing.getAxis()) {
            return state;
        }
        BooleanProperty property = side == Direction.UP ? UP : side == Direction.DOWN ? DOWN
                : side == facing.getClockWise() ? LEFT : RIGHT;
        return state.setValue(property, neighbour.getBlock() instanceof JoinedCaseBlock other && other.wood == wood
                && neighbour.getValue(FACING) == facing);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    /** Left and right change places. */
    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)))
                .setValue(LEFT, state.getValue(RIGHT)).setValue(RIGHT, state.getValue(LEFT));
    }

    /** Burns as vanilla's bookshelf does. */
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 20;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 30;
    }
}
