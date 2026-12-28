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
import com.mojang.math.Axis;
import mod.gottsch.forge.dungeonblocks.DungeonBlocks;
import mod.gottsch.forge.dungeonblocks.core.blockentity.BookCofferBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Lifts a book coffer's lid on its back edge.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public class BookCofferRenderer extends FurnitureRenderer<BookCofferBlockEntity> {
    /** Short of upright, so that all but the straps' corners stay out of a wall behind the coffer. */
    private static final float OPEN_ANGLE = 70F;
    /** The hinge in the model: the lid's lower back edge. */
    private static final float HINGE_Y = 7F / 16F, HINGE_Z = 12F / 16F;

    public BookCofferRenderer(BlockEntityRendererProvider.Context context) {
    }

    /** The additional model holding the lid, for ClientSetup to register. */
    public static ResourceLocation lidModel(ResourceLocation blockId) {
        return new ResourceLocation(DungeonBlocks.MOD_ID, "block/" + blockId.getPath() + "_lid");
    }

    @Override
    protected void parts(BookCofferBlockEntity be, Direction facing, float open, PoseStack pose, MultiBufferSource buffers,
                         int light, int overlay) {
        Rotation turn = turn(facing);
        pose.translate(0, HINGE_Y, HINGE_Z);
        pose.mulPose(Axis.XP.rotationDegrees(OPEN_ANGLE * open));
        pose.translate(0, -HINGE_Y, -HINGE_Z);
        draw(be, lidModel(ForgeRegistries.BLOCKS.getKey(be.getBlockState().getBlock())), turn::rotate, side -> turn.rotate(lifted(side)), OPEN_ANGLE / 90F * open, pose, buffers, light, overlay);
    }

    /** The way a face of the shut lid looks once the lid is upright, facing north. */
    private static Direction lifted(Direction side) {
        return switch (side) {
            case UP -> Direction.SOUTH;
            case SOUTH -> Direction.DOWN;
            case DOWN -> Direction.NORTH;
            case NORTH -> Direction.UP;
            default -> side;
        };
    }
}
