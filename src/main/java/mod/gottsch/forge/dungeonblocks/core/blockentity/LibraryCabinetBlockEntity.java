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
package mod.gottsch.forge.dungeonblocks.core.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A library cabinet's three rows, as a chest, behind a pair of doors for LibraryCabinetRenderer to swing.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public class LibraryCabinetBlockEntity extends FurnitureContainerBlockEntity {
    public LibraryCabinetBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.LIBRARY_CABINET.get(), pos, state, 3);
    }
}
