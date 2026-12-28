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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * A brass floor candelabra two blocks tall: four branches round a middle candle. It is placed, lit,
 * put out and broken as the huge candle is; only its shape and its flames are its own. It looks the
 * same from every side, so it has no facing. The model is blockbench/standing_candelabra_lower.bbmodel
 * and standing_candelabra_upper.bbmodel.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public class StandingCandelabraBlock extends HugeCandleBlock {
    private static final VoxelShape LOWER = Shapes.or(Block.box(4, 0, 4, 12, 2, 12), Block.box(6, 2, 6, 10, 16, 10));
    private static final VoxelShape UPPER = Shapes.or(Block.box(6, 0, 6, 10, 15, 10), Block.box(1, 3, 6, 15, 12, 10),
            Block.box(6, 3, 1, 10, 12, 15));
    /** Half a pixel above each wick: the four on the branches and the taller one in the middle. */
    private static final List<Vec3> FLAMES = List.of(flame(3, 13.5, 8), flame(13, 13.5, 8), flame(8, 13.5, 3),
            flame(8, 13.5, 13), flame(8, 16.5, 8));

    public StandingCandelabraBlock(Properties properties) {
        super(properties);
    }

    private static Vec3 flame(double x, double y, double z) {
        return new Vec3(x / 16.0, y / 16.0, z / 16.0);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER : UPPER;
    }

    @Override
    protected Iterable<Vec3> getParticleOffsets(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? FLAMES : List.of();
    }
}
