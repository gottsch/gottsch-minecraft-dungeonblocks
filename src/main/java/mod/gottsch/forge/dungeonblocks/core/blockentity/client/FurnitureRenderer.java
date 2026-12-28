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

import java.util.function.UnaryOperator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mod.gottsch.forge.dungeonblocks.core.blockentity.FurnitureContainerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.data.ModelData;

/**
 * Draws the moving part of a piece of furniture, always: shut, open and moving between. The block's
 * own model is the rest of it, so the part never passes between the chunk and this renderer, which is
 * what made the sarcophagus lid flicker. Parts are modelled shut and facing north.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public abstract class FurnitureRenderer<T extends FurnitureContainerBlockEntity> implements BlockEntityRenderer<T> {
    private static final Direction[] SIDES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH,
            Direction.WEST, Direction.EAST, null};

    /** Draws the parts `open` (0 shut, 1 open), with `pose` already turned to `facing`. */
    protected abstract void parts(T be, Direction facing, float open, PoseStack pose, MultiBufferSource buffers, int light, int overlay);

    @Override
    public void render(T be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = be.getBlockState();
        if (be.getLevel() == null || !state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return;
        }
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-((facing.toYRot() + 180F) % 360F)));
        pose.translate(-0.5, 0, -0.5);
        parts(be, facing, be.openness(be.getLevel().getGameTime() + partialTick), pose, buffers, light, overlay);
        pose.popPose();
    }

    /**
     * Draws a model shaded per side as the chunk renderer shades a baked block. A part that turns is
     * shaded between the ways its faces look at `from` and `to`, by `turned`.
     */
    protected static void draw(FurnitureContainerBlockEntity be, ResourceLocation model, Rotation from, Rotation to, float turned,
                               PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        draw(be, model, (UnaryOperator<Direction>) from::rotate, to::rotate, turned, pose, buffers, light, overlay);
    }

    /** The same, for a part that turns some other way, as a lid does. */
    protected static void draw(FurnitureContainerBlockEntity be, ResourceLocation model, UnaryOperator<Direction> from,
                               UnaryOperator<Direction> to, float turned, PoseStack pose, MultiBufferSource buffers,
                               int light, int overlay) {
        BakedModel baked = Minecraft.getInstance().getModelManager().getModel(model);
        var consumer = buffers.getBuffer(RenderType.solid());
        RandomSource random = RandomSource.create(42L);
        for (Direction side : SIDES) {
            for (BakedQuad quad : baked.getQuads(be.getBlockState(), side, random, ModelData.EMPTY, RenderType.solid())) {
                float shade = Mth.lerp(turned,
                        be.getLevel().getShade(from.apply(quad.getDirection()), quad.isShade()),
                        be.getLevel().getShade(to.apply(quad.getDirection()), quad.isShade()));
                consumer.putBulkData(pose.last(), quad, shade, shade, shade, light, overlay);
            }
        }
    }

    /** The horizontal turn the blockstate gives a north-authored model facing `facing`. */
    protected static Rotation turn(Direction facing) {
        return switch (facing) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }
}
