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
package mod.gottsch.forge.dungeonblocks.core.blockentity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import mod.gottsch.forge.dungeonblocks.DungeonBlocks;
import mod.gottsch.forge.dungeonblocks.core.block.DeskBlock;
import mod.gottsch.forge.dungeonblocks.core.blockentity.DeskBlockEntity;
import mod.gottsch.forge.dungeonblocks.core.state.properties.BenchPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Slides out the top drawer of a desk's pedestal. The middle of a long desk has none.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public class DeskRenderer extends FurnitureRenderer<DeskBlockEntity> {
    /** How far the drawer comes out, in blocks: clear of the desk's top, and short of its own back. */
    private static final float OPEN_SLIDE = 7F / 16F;

    public DeskRenderer(BlockEntityRendererProvider.Context context) {
    }

    /** The additional model holding a pedestal's top drawer, for ClientSetup to register. */
    public static ResourceLocation drawerModel(ResourceLocation blockId, BenchPart part) {
        return new ResourceLocation(DungeonBlocks.MOD_ID, "block/" + blockId.getPath() + "_" + part.getSerializedName() + "_drawer");
    }

    @Override
    protected void parts(DeskBlockEntity be, Direction facing, float open, PoseStack pose, MultiBufferSource buffers,
                         int light, int overlay) {
        BlockState state = be.getBlockState();
        if (!DeskBlock.hasDrawers(state)) {
            return;
        }
        Rotation turn = turn(facing);
        pose.translate(0, 0, -OPEN_SLIDE * open);
        draw(be, drawerModel(ForgeRegistries.BLOCKS.getKey(state.getBlock()), state.getValue(DeskBlock.PART)), turn, turn, 0F,
                pose, buffers, light, overlay);
    }
}
