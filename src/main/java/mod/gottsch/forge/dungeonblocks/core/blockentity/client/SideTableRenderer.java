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
import mod.gottsch.forge.dungeonblocks.core.blockentity.SideTableBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Slides a side table's drawer out of its front.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public class SideTableRenderer extends FurnitureRenderer<SideTableBlockEntity> {
    /** How far the drawer comes out, in blocks: short of its back, which stays inside. */
    private static final float OPEN_SLIDE = 5F / 16F;

    public SideTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    /** The additional model holding a table's drawer, for ClientSetup to register. */
    public static ResourceLocation drawerModel(ResourceLocation blockId) {
        return new ResourceLocation(DungeonBlocks.MOD_ID, "block/" + blockId.getPath() + "_drawer");
    }

    @Override
    protected void parts(SideTableBlockEntity be, Direction facing, float open, PoseStack pose, MultiBufferSource buffers,
                         int light, int overlay) {
        Rotation turn = turn(facing);
        pose.translate(0, 0, -OPEN_SLIDE * open);
        draw(be, drawerModel(ForgeRegistries.BLOCKS.getKey(be.getBlockState().getBlock())), turn, turn, 0F, pose, buffers, light, overlay);
    }
}
