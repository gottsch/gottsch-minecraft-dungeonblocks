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
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

/**
 * What a piece of furniture holds, in rows of nine, with a chest's LootTable and LootTableSeed tags
 * for a structure to fill it by; and how far open its doors or drawer are drawn. It does not tick.
 *
 * <p>It opens as a chest does: it counts who is using it, a block event tells the clients, and the
 * renderer moves the part from wherever it is drawn. The block, which needs a HORIZONTAL_FACING,
 * hands its interactions to the static methods here.
 *
 * @author Mark Gottschling on 12/27/2026
 */
public abstract class FurnitureContainerBlockEntity extends RandomizableContainerBlockEntity {
    /** The block event that carries how many players have it open. */
    private static final int EVENT_OPENERS = 1;
    /** As long as a chest's lid takes. */
    private static final float MOVE_TICKS = 10F;

    private final int rows;
    private NonNullList<ItemStack> items;

    // client only: whether anyone has it open; which way the part is moving; where and when (game time
    // with partial tick) that move started; and where it was drawn last, 0 (shut) to 1 (open)
    private boolean open;
    private boolean shownOpen;
    private float movedFrom;
    private double moveStart = Double.NEGATIVE_INFINITY;
    private float shown;

    private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            playSound(state, SoundEvents.BARREL_OPEN);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            playSound(state, SoundEvents.BARREL_CLOSE);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int before, int after) {
            level.blockEvent(pos, state.getBlock(), EVENT_OPENERS, after);
        }

        @Override
        protected boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == FurnitureContainerBlockEntity.this;
        }
    };

    /** `rows` is 1 or 3. */
    protected FurnitureContainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int rows) {
        super(type, pos, state);
        this.rows = rows;
        this.items = NonNullList.withSize(rows * 9, ItemStack.EMPTY);
    }

    /** Opens the furniture at `pos` for `player`. */
    public static InteractionResult use(Level level, BlockPos pos, Player player) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FurnitureContainerBlockEntity furniture) {
            player.openMenu(furniture);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** From the block's scheduled tick: closes it if whoever opened it has gone. */
    public static void recheckOpen(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof FurnitureContainerBlockEntity furniture && !furniture.remove) {
            furniture.openers.recheckOpeners(level, pos, furniture.getBlockState());
        }
    }

    /** From the block's triggerEvent: hands the event on, as vanilla's BaseEntityBlock does. */
    public static boolean event(Level level, BlockPos pos, int id, int param) {
        return level.getBlockEntity(pos) instanceof FurnitureContainerBlockEntity furniture && furniture.triggerEvent(id, param);
    }

    /** From the block's setPlacedBy: furniture named on an anvil keeps its name. */
    public static void name(Level level, BlockPos pos, ItemStack stack) {
        if (stack.hasCustomHoverName() && level.getBlockEntity(pos) instanceof FurnitureContainerBlockEntity furniture) {
            furniture.setCustomName(stack.getHoverName());
        }
    }

    /** From the block's onRemove, once it is really gone and before super: drops what it holds. */
    public static void spill(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof FurnitureContainerBlockEntity furniture) {
            Containers.dropContents(level, pos, furniture);
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }

    /** Client only: how far open to draw it at `now`, 0 (shut) to 1 (open), eased at both ends. */
    public float openness(double now) {
        if (shownOpen != open) {
            // sent the other way: move from wherever it is drawn now
            shownOpen = open;
            movedFrom = shown;
            moveStart = now;
        }
        float t = Mth.clamp((float) ((now - moveStart) / MOVE_TICKS), 0F, 1F);
        shown = Mth.lerp(t * t * (3F - 2F * t), movedFrom, open ? 1F : 0F);
        return shown;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, items);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, items);
        }
    }

    @Override
    public int getContainerSize() {
        return rows * 9;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new ChestMenu(rows == 1 ? MenuType.GENERIC_9x1 : MenuType.GENERIC_9x3, id, inventory, this, rows);
    }

    @Override
    public void startOpen(Player player) {
        if (!remove && !player.isSpectator()) {
            openers.incrementOpeners(player, getLevel(), getBlockPos(), getBlockState());
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (!remove && !player.isSpectator()) {
            openers.decrementOpeners(player, getLevel(), getBlockPos(), getBlockState());
        }
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == EVENT_OPENERS) {
            open = param > 0;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    /** Doors and drawers come out in front, and a lid lifts, beyond the block's own bounds. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1, 0, 1).expandTowards(0, 0.5, 0);
    }

    /** From the front, not the middle of the block. */
    private void playSound(BlockState state, SoundEvent sound) {
        Direction front = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        level.playSound(null, worldPosition.getX() + 0.5 + front.getStepX() / 2.0, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5 + front.getStepZ() / 2.0, sound, SoundSource.BLOCKS, 0.5F,
                level.random.nextFloat() * 0.1F + 0.9F);
    }
}
