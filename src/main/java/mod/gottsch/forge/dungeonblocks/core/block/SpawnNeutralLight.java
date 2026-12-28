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

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A block whose light monsters spawn in as if it were dark, such as a brazier of black flames. The
 * light itself is ordinary block light, so rooms, shaders and other mods treat it as such; only the
 * monster darkness check ({@code MonsterMixin}) asks here.
 *
 * @author Mark Gottschling on 12/28/2026
 */
public interface SpawnNeutralLight {
    /**
     * The brightest such a light may be. A monster also refuses a spot of light 13 or more
     * ({@code Monster#getWalkTargetValue}), which nothing here lifts, and {@link #isOnlyLight} takes
     * anything brighter than this for another light.
     */
    int MAX_LEVEL = 12;

    /** Whether {@code state}'s light leaves monsters free to spawn. */
    boolean isSpawnNeutral(BlockState state);

    /**
     * Whether {@code pos} has block light, and all of it comes from spawn-neutral blocks.
     *
     * <p>Follows the light uphill, from each block to every neighbour it could have come from, until
     * it reaches the sources. One ordinary source among them and the answer is no. That is exact where
     * a distance would not be: light on the far side of a wall is never mistaken for a flame's. A
     * weaker light drowned out by the flame leaves no trace, so it does not count.
     */
    static boolean isOnlyLight(ServerLevel level, BlockPos pos) {
        int start = level.getBrightness(LightLayer.BLOCK, pos);
        if (start == 0 || start > MAX_LEVEL) {
            return false;
        }
        LongOpenHashSet seen = new LongOpenHashSet();
        Deque<BlockPos> open = new ArrayDeque<>();
        seen.add(pos.asLong());
        open.push(pos.immutable());
        boolean found = false;
        while (!open.isEmpty()) {
            BlockPos at = open.pop();
            if (!level.isLoaded(at)) {
                return false;
            }
            int light = level.getBrightness(LightLayer.BLOCK, at);
            if (light > MAX_LEVEL) {
                return false;
            }
            BlockState state = level.getBlockState(at);
            if (state.getLightEmission(level, at) >= light) {
                if (!(state.getBlock() instanceof SpawnNeutralLight neutral) || !neutral.isSpawnNeutral(state)) {
                    return false;
                }
                found = true;
            }
            // light loses at least 1 entering a block, more entering water or leaves
            int from = light + Math.max(1, state.getLightBlock(level, at));
            for (Direction direction : Direction.values()) {
                BlockPos next = at.relative(direction);
                if (level.getBrightness(LightLayer.BLOCK, next) == from && seen.add(next.asLong())) {
                    open.push(next);
                }
            }
        }
        return found;
    }
}
