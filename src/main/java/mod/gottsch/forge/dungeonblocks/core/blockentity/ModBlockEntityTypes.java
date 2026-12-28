/*
 * This file is part of  DungeonBlocks.
 * Copyright (c) 2026 Mark Gottschling (gottsch)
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

import mod.gottsch.forge.dungeonblocks.core.block.ModBlocks;
import mod.gottsch.forge.dungeonblocks.core.setup.Registration;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

import java.util.stream.Stream;

/**
 * @author Mark Gottschling on Jul 26, 2026
 */
public class ModBlockEntityTypes {

	public static final RegistryObject<BlockEntityType<SwingingChainBlockEntity>> SWINGING_CHAIN =
			Registration.BLOCK_ENTITY_TYPES.register("swinging_chain",
					() -> BlockEntityType.Builder
							.of(SwingingChainBlockEntity::new, ModBlocks.SWINGING_CHAIN.get())
							.build(null));

	/**
	 * <b>One type for every banner variant.</b> The variants differ only by texture, and the
	 * renderer derives that from the block's own id - so registering a type per variant would buy
	 * nothing and would need a matching renderer registration each time. Valid blocks are read from
	 * {@link ModBlocks#BANNERS} inside the supplier, which runs after the block registry is filled.
	 */
	public static final RegistryObject<BlockEntityType<DungeonBannerBlockEntity>> DUNGEON_BANNER =
			Registration.BLOCK_ENTITY_TYPES.register("dungeon_banner",
					() -> BlockEntityType.Builder
							.of(DungeonBannerBlockEntity::new, ModBlocks.BANNERS.stream()
									.map(RegistryObject::get)
									.toArray(net.minecraft.world.level.block.Block[]::new))
							.build(null));

	/**
	 * Both sarcophagi and every coffin, both halves: the lid's animation for the renderer, and the
	 * tomb's sealed contents. A coffin is a sarcophagus in wood.
	 */
	public static final RegistryObject<BlockEntityType<SarcophagusBlockEntity>> SARCOPHAGUS =
			Registration.BLOCK_ENTITY_TYPES.register("sarcophagus",
					() -> BlockEntityType.Builder
							.of(SarcophagusBlockEntity::new, Stream.concat(
									Stream.of(ModBlocks.STONE_SARCOPHAGUS, ModBlocks.DEEPSLATE_SARCOPHAGUS),
									ModBlocks.COFFINS.stream())
									.map(RegistryObject::get)
									.toArray(net.minecraft.world.level.block.Block[]::new))
							.build(null));

	/** A tomb door's lower half: where TombDoorRenderer keeps the slab's slide. */
	public static final RegistryObject<BlockEntityType<TombDoorBlockEntity>> TOMB_DOOR =
			Registration.BLOCK_ENTITY_TYPES.register("tomb_door",
					() -> BlockEntityType.Builder.of(TombDoorBlockEntity::new, ModBlocks.TOMB_DOOR.get()).build(null));

	/** A saw trap: where SawTrapRenderer keeps how far out the blade is. */
	public static final RegistryObject<BlockEntityType<SawTrapBlockEntity>> SAW_TRAP =
			Registration.BLOCK_ENTITY_TYPES.register("saw_trap",
					() -> BlockEntityType.Builder.of(SawTrapBlockEntity::new, ModBlocks.SAW_TRAPS.stream()
							.map(RegistryObject::get)
							.toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

	/** A large chandelier's core: only there for LargeChandelierRenderer to draw it. */
	public static final RegistryObject<BlockEntityType<LargeChandelierBlockEntity>> LARGE_CHANDELIER =
			Registration.BLOCK_ENTITY_TYPES.register("large_chandelier",
					() -> BlockEntityType.Builder.of(LargeChandelierBlockEntity::new, ModBlocks.LARGE_CHANDELIER.get(),
							ModBlocks.LARGE_BONE_CHANDELIER.get()).build(null));

	/** The weapons on a weapon rack, for WeaponRackRenderer to draw. */
	public static final RegistryObject<BlockEntityType<WeaponRackBlockEntity>> WEAPON_RACK =
			Registration.BLOCK_ENTITY_TYPES.register("weapon_rack",
					() -> BlockEntityType.Builder
							.of(WeaponRackBlockEntity::new, ModBlocks.WEAPON_RACK.get())
							.build(null));

	/** What a library cabinet holds. */
	public static final RegistryObject<BlockEntityType<LibraryCabinetBlockEntity>> LIBRARY_CABINET =
			Registration.BLOCK_ENTITY_TYPES.register("library_cabinet",
					() -> BlockEntityType.Builder
							.of(LibraryCabinetBlockEntity::new, ModBlocks.LIBRARY_CABINET.get(), ModBlocks.SPRUCE_LIBRARY_CABINET.get())
							.build(null));

	/** What a side table's drawer holds, in every wood. */
	public static final RegistryObject<BlockEntityType<SideTableBlockEntity>> SIDE_TABLE =
			Registration.BLOCK_ENTITY_TYPES.register("side_table",
					() -> BlockEntityType.Builder.of(SideTableBlockEntity::new, ModBlocks.SIDE_TABLES.stream()
							.map(table -> table.block().get())
							.toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

	/** What the drawers at a desk's ends hold, in every wood. */
	public static final RegistryObject<BlockEntityType<DeskBlockEntity>> DESK =
			Registration.BLOCK_ENTITY_TYPES.register("desk",
					() -> BlockEntityType.Builder.of(DeskBlockEntity::new, ModBlocks.DESKS.stream()
							.map(desk -> desk.block().get())
							.toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

	/** What a book coffer holds. */
	public static final RegistryObject<BlockEntityType<BookCofferBlockEntity>> BOOK_COFFER =
			Registration.BLOCK_ENTITY_TYPES.register("book_coffer",
					() -> BlockEntityType.Builder
							.of(BookCofferBlockEntity::new, ModBlocks.BOOK_COFFER.get(), ModBlocks.SPRUCE_BOOK_COFFER.get())
							.build(null));

	/** The scrolls in a scroll rack, for ScrollRackModel to draw. */
	public static final RegistryObject<BlockEntityType<ScrollRackBlockEntity>> SCROLL_RACK =
			Registration.BLOCK_ENTITY_TYPES.register("scroll_rack",
					() -> BlockEntityType.Builder
							.of(ScrollRackBlockEntity::new, ModBlocks.SCROLL_RACK.get(), ModBlocks.SPRUCE_SCROLL_RACK.get())
							.build(null));

	/** What stands on a pedestal or lies in a display case, for PedestalRenderer to draw. */
	public static final RegistryObject<BlockEntityType<PedestalBlockEntity>> PEDESTAL =
			Registration.BLOCK_ENTITY_TYPES.register("pedestal",
					() -> BlockEntityType.Builder
							.of(PedestalBlockEntity::new, ModBlocks.PEDESTAL.get(), ModBlocks.BLACKSTONE_PEDESTAL.get(),
									ModBlocks.DISPLAY_CASE.get(), ModBlocks.SPRUCE_DISPLAY_CASE.get())
							.build(null));

	/** The chains on a chain anchor, for ChainRenderer to draw. */
	public static final RegistryObject<BlockEntityType<ChainAnchorBlockEntity>> CHAIN_ANCHOR =
			Registration.BLOCK_ENTITY_TYPES.register("chain_anchor",
					() -> BlockEntityType.Builder
							.of(ChainAnchorBlockEntity::new, ModBlocks.CHAIN_ANCHOR.get())
							.build(null));

	public static void register(IEventBus bus) {
		Registration.registerBlockEntityTypes(bus);
	}
}
