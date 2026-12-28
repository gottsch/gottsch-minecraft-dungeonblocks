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

import mod.gottsch.forge.dungeonblocks.core.blockentity.DeskBlockEntity;
import mod.gottsch.forge.dungeonblocks.core.blockentity.FurnitureContainerBlockEntity;
import mod.gottsch.forge.dungeonblocks.core.state.properties.BenchPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * A writing desk with a leather top. Desks of the same wood facing the same way join side by side:
 * two make a desk with a pedestal of drawers at each end and a kneehole between, more make a long
 * reading table. One alone is a small desk, drawers one side and a panel leg the other. Each
 * pedestal's drawers hold one row in a DeskBlockEntity, and the top one is DeskRenderer's to draw.
 * The top is flat at the block's full height, so a tome or a lamp stands on it.
 *
 * <p>FACING is the side with the drawers, where someone sits. PART comes from the neighbours, as a
 * bench's does, START being the left end and END the right as seen from that side.
 *
 * <p>The models are blockbench/desk.bbmodel, a template per PART that datagen fills with each wood;
 * the tops are tools/gen_desk_textures.py's.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class DeskBlock extends JoinedFurnitureBlock implements EntityBlock {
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

    public DeskBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING)).get(state.getValue(PART));
    }

    /** Whether this part of a desk has a pedestal of drawers: all but the middle of a long one. */
    public static boolean hasDrawers(BlockState state) {
        return state.getValue(PART) != BenchPart.MIDDLE;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return hasDrawers(state) ? new DeskBlockEntity(pos, state) : null;
    }

    /**
     * The drawers open from the front, or from anywhere empty-handed. With something in hand the rest
     * of the desk leaves the click to it, to set things on top or carry the desk on from its end.
     */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean holding = !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty());
        if (!hasDrawers(state) || holding && hit.getDirection() != state.getValue(FACING)) {
            return InteractionResult.PASS;
        }
        return FurnitureContainerBlockEntity.use(level, pos, player);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        FurnitureContainerBlockEntity.recheckOpen(level, pos);
    }

    @Override
    public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        return FurnitureContainerBlockEntity.event(level, pos, id, param);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        FurnitureContainerBlockEntity.name(level, pos, stack);
    }

    /** Drops what the drawers hold when the desk goes, or when desks on both sides leave it without any. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        boolean gone = !state.is(newState.getBlock());
        if (hasDrawers(state) && (gone || !hasDrawers(newState))) {
            FurnitureContainerBlockEntity.spill(state, level, pos);
        }
        if (gone || !hasDrawers(newState)) {
            level.removeBlockEntity(pos);
        }
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
}
