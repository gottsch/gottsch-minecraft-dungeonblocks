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

import mod.gottsch.forge.dungeonblocks.core.blockentity.SideTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A small square table with a shelf below and a drawer that holds one row of items. FACING is the
 * drawer's side, towards the player who places it.
 *
 * <p>Used on its top with something in hand, it leaves the click to the item, so a tome can be laid
 * flat or a candle set down without sneaking. Anywhere else, or empty-handed, it opens the drawer.
 *
 * <p>The model is blockbench/side_table.bbmodel, one shape that datagen fills with each wood; the
 * drawer is SideTableRenderer's to draw.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public class SideTableBlock extends StorageFurnitureBlock {
    /** The same every way round, but for the drawer's 1px front. */
    private static final VoxelShape SHAPE = Shapes.or(box(1, 14, 1, 15, 16, 15), box(2, 9, 2, 14, 14, 14),
            box(3, 3, 3, 13, 4, 13), box(2, 0, 2, 4, 9, 4), box(12, 0, 2, 14, 9, 4),
            box(2, 0, 12, 4, 9, 14), box(12, 0, 12, 14, 9, 14));

    public SideTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SideTableBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hit.getDirection() == Direction.UP && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty())) {
            return InteractionResult.PASS;
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}
