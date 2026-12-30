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

import mod.gottsch.forge.dungeonblocks.core.entity.SeatEntity;
import mod.gottsch.forge.dungeonblocks.core.state.properties.BenchPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.EnumMap;
import java.util.Map;

/**
 * A deep armchair in buttoned green leather, with an arm at each end it does not join: two make a
 * settee, and more a longer one. It sits a player as the benches and chairs do.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public class ArmchairBlock extends JoinedFurnitureBlock {
    private static final Map<Direction, Map<BenchPart, VoxelShape>> SHAPES = new EnumMap<>(Direction.class);

    static {
        // the model's boxes, facing north; the seat is SeatEntity's 9px
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Map<BenchPart, VoxelShape> shapes = new EnumMap<>(BenchPart.class);
            for (BenchPart part : BenchPart.values()) {
                VoxelShape shape = Shapes.or(turned(facing, 0, 2, 1, 16, 9, 15), turned(facing, 0, 9, 11, 16, 16, 15));
                if (part.hasNegativeSupport()) {
                    shape = Shapes.or(shape, turned(facing, 13, 0, 1, 16, 12, 15));
                }
                if (part.hasPositiveSupport()) {
                    shape = Shapes.or(shape, turned(facing, 0, 0, 1, 3, 12, 15));
                }
                shapes.put(part, shape);
            }
            SHAPES.put(facing, shapes);
        }
    }

    public ArmchairBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING)).get(state.getValue(PART));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        return SeatEntity.use(level, pos, player, hand);
    }
}
