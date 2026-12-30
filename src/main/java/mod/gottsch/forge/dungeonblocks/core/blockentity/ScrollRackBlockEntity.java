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

import mod.gottsch.forge.dungeonblocks.core.block.ScrollRackBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Clearable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

/**
 * The scrolls in a scroll rack: {@link ScrollRackBlock#DEPTH} places for each slot, slot by slot,
 * filled in order. It does not tick and has no renderer: it tells ScrollRackModel which places are taken,
 * and the chunk is rebuilt when that changes.
 *
 * <p>Clearable, as the weapon rack is, so a structure or /setblock that replaces a rack empties it first.
 *
 * @author Mark Gottschling on 12/26/2026
 */
public class ScrollRackBlockEntity extends BlockEntity implements Clearable {
    /** The places taken, a bit for each: bit slot * DEPTH + place. */
    public static final ModelProperty<Integer> TAKEN = new ModelProperty<>();

    private final NonNullList<ItemStack> items =
            NonNullList.withSize(ScrollRackBlock.SLOTS * ScrollRackBlock.DEPTH, ItemStack.EMPTY);

    public ScrollRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.SCROLL_RACK.get(), pos, state);
    }

    public NonNullList<ItemStack> getItems() {
        return items;
    }

    /** How many scrolls lie in a slot. */
    public int count(int slot) {
        int count = 0;
        while (count < ScrollRackBlock.DEPTH && !items.get(slot * ScrollRackBlock.DEPTH + count).isEmpty()) {
            count++;
        }
        return count;
    }

    /** Lays a scroll on a slot that has room for it. */
    public void add(int slot, ItemStack scroll) {
        set(slot * ScrollRackBlock.DEPTH + count(slot), scroll);
    }

    /** Takes the last scroll laid in a slot that has one. */
    public ItemStack take(int slot) {
        int place = slot * ScrollRackBlock.DEPTH + count(slot) - 1;
        ItemStack scroll = items.get(place);
        set(place, ItemStack.EMPTY);
        return scroll;
    }

    private void set(int place, ItemStack stack) {
        items.set(place, stack);
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public ModelData getModelData() {
        int taken = 0;
        for (int place = 0; place < items.size(); place++) {
            if (!items.get(place).isEmpty()) {
                taken |= 1 << place;
            }
        }
        return ModelData.builder().with(TAKEN, taken).build();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        // cleared first: an update that no longer lists a place means it was emptied
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items, true);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    /** On the client: the state has not changed, so the chunk must be told to redraw. */
    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        super.onDataPacket(connection, packet);
        if (level != null) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
