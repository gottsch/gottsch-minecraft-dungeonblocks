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
import mod.gottsch.forge.dungeonblocks.core.blockentity.LibraryCabinetBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Swings a library cabinet's two doors on their outer edges. The light is that of the block in
 * front, since a cabinet is solid and dark inside.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public class LibraryCabinetRenderer extends FurnitureRenderer<LibraryCabinetBlockEntity> {
    /** A little past square, so the shelves are clear. */
    private static final float OPEN_ANGLE = 100F;
    /** The hinges in the model, the outer edges of ModBlockStateProvider#cabinetDoor's doors. */
    private static final float LEFT_HINGE = 13F / 16F, RIGHT_HINGE = 3F / 16F;

    public LibraryCabinetRenderer(BlockEntityRendererProvider.Context context) {
    }

    /** The additional model holding one door, for ClientSetup to register. */
    public static ResourceLocation doorModel(ResourceLocation blockId, boolean left) {
        return new ResourceLocation(DungeonBlocks.MOD_ID, "block/" + blockId.getPath() + "_door_" + (left ? "left" : "right"));
    }

    @Override
    protected void parts(LibraryCabinetBlockEntity be, Direction facing, float open, PoseStack pose, MultiBufferSource buffers,
                         int light, int overlay) {
        int lit = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(facing));
        Rotation shut = turn(facing);
        for (boolean left : new boolean[] {true, false}) {
            float hinge = left ? LEFT_HINGE : RIGHT_HINGE;
            pose.pushPose();
            pose.translate(hinge, 0, 0);
            pose.mulPose(Axis.YP.rotationDegrees((left ? -OPEN_ANGLE : OPEN_ANGLE) * open));
            pose.translate(-hinge, 0, 0);
            draw(be, doorModel(ForgeRegistries.BLOCKS.getKey(be.getBlockState().getBlock()), left), shut,
                    shut.getRotated(left ? Rotation.CLOCKWISE_90 : Rotation.COUNTERCLOCKWISE_90), open, pose, buffers, lit, overlay);
            pose.popPose();
        }
    }
}
