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

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import mod.gottsch.forge.dungeonblocks.core.blockentity.ScrollRackBlockEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * The scroll rack's model: the empty rack, and a scroll for each place that ScrollRackBlockEntity says is
 * taken. It is built into the chunk like any block's, so a full rack costs no more per frame than an empty
 * one of the same faces.
 *
 * <p>models/block/scroll_rack.json uses it through the loader "dungeonblocks:scroll_rack", naming the
 * rack's model ("frame") and one for each place in order ("scrolls").
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class ScrollRackModel extends BakedModelWrapper<BakedModel> {
    /** Reads the model file; registered in ClientSetup as "scroll_rack". */
    public static final IGeometryLoader<Geometry> LOADER = Geometry::read;

    private final List<BakedModel> scrolls;

    private ScrollRackModel(BakedModel frame, List<BakedModel> scrolls) {
        super(frame);
        this.scrolls = scrolls;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                    ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> frame = super.getQuads(state, side, random, data, renderType);
        Integer taken = data.get(ScrollRackBlockEntity.TAKEN);
        if (taken == null || taken == 0) {
            return frame;
        }
        // a new list: the frame's own is shared by every rack
        List<BakedQuad> quads = new ArrayList<>(frame);
        for (int place = 0; place < scrolls.size(); place++) {
            if ((taken & 1 << place) != 0) {
                quads.addAll(scrolls.get(place).getQuads(state, side, random, ModelData.EMPTY, renderType));
            }
        }
        return quads;
    }

    /** The model as its file names it, before baking. */
    public record Geometry(ResourceLocation frame, List<ResourceLocation> scrolls) implements IUnbakedGeometry<Geometry> {

        static Geometry read(JsonObject json, JsonDeserializationContext context) {
            List<ResourceLocation> scrolls = new ArrayList<>();
            for (JsonElement scroll : GsonHelper.getAsJsonArray(json, "scrolls")) {
                scrolls.add(new ResourceLocation(scroll.getAsString()));
            }
            return new Geometry(new ResourceLocation(GsonHelper.getAsString(json, "frame")), scrolls);
        }

        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> models, IGeometryBakingContext context) {
            models.apply(frame).resolveParents(models);
            scrolls.forEach(scroll -> models.apply(scroll).resolveParents(models));
        }

        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> sprites,
                               ModelState modelState, ItemOverrides overrides, ResourceLocation name) {
            return new ScrollRackModel(baker.bake(frame, modelState, sprites),
                    scrolls.stream().map(scroll -> baker.bake(scroll, modelState, sprites)).toList());
        }
    }
}
