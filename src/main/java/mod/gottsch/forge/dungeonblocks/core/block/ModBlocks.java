/*
 * This file is part of  DungeonBlocks.
 * Copyright (c) 2021 Mark Gottschling (gottsch)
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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.google.common.collect.Maps;

import mod.gottsch.forge.dungeonblocks.core.setup.Registration;
import mod.gottsch.forge.gottschcore.block.FacingBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.RegistryObject;

/**
 * @author Mark Gottschling on Jan 12, 2020
 */
public class ModBlocks {
    public static final Map<RegistryObject<Block>, RegistryObject<Item>> MAP = Maps.newHashMap();

    /**
     * Every banner variant, in registration order. One BlockEntityType and one renderer cover the
     * whole list (see ModBlockEntityTypes and DungeonBannerRenderer), and the datagen providers
     * iterate it - so a new banner is one {@link #banner} call here plus its two PNGs, with nothing
     * else to touch.
     */
    public static final List<RegistryObject<Block>> BANNERS = new ArrayList<>();

    /**
     * The mod's own stone blocks that are neither decorative types ({@link #DECOR}) nor in a list
     * of their own (capstones, niches, crumbling floors, hidden doors): its square, large and mossy
     * bricks with their stairs and slabs, the greek blocks, the square-brick facades and the slab
     * tables. Datagen tags them for a pickaxe. Register one with {@link #stone}, and it is tagged.
     */
    public static final List<RegistryObject<? extends Block>> STONE_BLOCKS = new ArrayList<>();

    private static Properties rootProperties() {
        return Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS)
                .strength(2.0F).sound(SoundType.MANGROVE_ROOTS);
    }

    private static <B extends Block> RegistryObject<B> stone(String id, Supplier<B> block) {
        RegistryObject<B> registered = Registration.BLOCKS.register(id, block);
        STONE_BLOCKS.add(registered);
        return registered;
    }

    // ------------------------------------------------------------------
    // Copper helpers. The copper families themselves are CopperFamily.register
    // calls below; these are the grate's own properties, which most of the
    // other copper shapes copy.
    // ------------------------------------------------------------------

    private static Properties copperGrateProperties() {
        return Properties.of().strength(3.0F, 6.0F).sound(SoundType.COPPER).mapColor(MapColor.WARPED_STEM).noOcclusion()
                .requiresCorrectToolForDrops().isValidSpawn((a, b, c, d) -> false).isRedstoneConductor((a, b, c) -> false)
                .isSuffocating((a, b, c) -> false).isViewBlocking((a, b, c) -> false);
    }

    /** The grate's map colour at each later age (the unaffected grate's is in its properties). */
    private static MapColor copperGrateColor(WeatherState age) {
        return switch (age) {
            case EXPOSED -> MapColor.TERRACOTTA_LIGHT_GRAY;
            case WEATHERED -> MapColor.COLOR_ORANGE;
            case OXIDIZED -> MapColor.WARPED_NYLIUM;
            default -> MapColor.WARPED_STEM;
        };
    }

    // wall sconce
    public static final RegistryObject<Block> TORCH_SCONCE = Registration.BLOCKS.register("torch_sconce_block",
            () -> new TorchSconceBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)
                    .noCollission().lightLevel((light) -> {
                        return 14;
                    }).sound(SoundType.WOOD)));

    // purely decorative corner webbing - no vanilla cobweb slowdown/break behavior, see AngleCobwebBlock
    //
    // Properties are spelled out rather than copied from Blocks.COBWEB, which carries
    // requiresCorrectToolForDrops() and cannot have it unset - Properties has a setter for it but no
    // clearer. Inheriting it made these unusable: nothing is ever the "correct" tool, because these
    // blocks are in no mineable tag, and SwordItem.isCorrectToolForDrops hardcodes Blocks.COBWEB. So
    // hasCorrectToolForDrops was always false, which both blocked the drop entirely and put the
    // 4.0 hardness over the 100x no-correct-tool divisor: 1.0 / 4.0 / 100 = 20 seconds to break.
    //
    // Vanilla cobweb only feels quick because SwordItem.getDestroySpeed special-cases
    // Blocks.COBWEB to 15.0F, giving 15.0 / 4.0 / 30 = 8 ticks. A modded web cannot reach that
    // branch, so the same 8 ticks is reached from the block side instead: 0.4 hardness, no tool
    // requirement, and SWORD_EFFICIENT (1.5F for swords) = 1.5 / 0.4 / 30. Anything else takes
    // 12 ticks, which keeps a decorative block removable without a specific tool in hand.
    private static final Supplier<Properties> ANGLE_COBWEB_PROPS = () -> Properties.of()
            .mapColor(Blocks.COBWEB.defaultMapColor())
            .sound(Blocks.COBWEB.defaultBlockState().getSoundType())
            .noCollission()
            .strength(0.4F)
            .pushReaction(PushReaction.DESTROY);

    public static final RegistryObject<Block> ANGLE_COBWEB_1 = Registration.BLOCKS.register("angle_cobweb_1",
            () -> new AngleCobwebBlock(ANGLE_COBWEB_PROPS.get()));
    public static final RegistryObject<Block> ANGLE_COBWEB_2 = Registration.BLOCKS.register("angle_cobweb_2",
            () -> new AngleCobwebBlock(ANGLE_COBWEB_PROPS.get()));

    public static final RegistryObject<Block> CANDLE_SCONCE = Registration.BLOCKS.register("candle_sconce_block",
            () -> new SconceBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F).noOcclusion().lightLevel(SconceBlock.LIGHT_EMISSION)));
    public static final RegistryObject<Block> DUNGEON_LANTERN = Registration.BLOCKS.register("dungeon_lantern", () -> new DungeonLanternBlock(Properties.of().mapColor(MapColor.METAL)
            .forceSolidOn().requiresCorrectToolForDrops().strength(3.5F).sound(SoundType.LANTERN).lightLevel(DungeonLanternBlock.LIGHT_EMISSION).noOcclusion().pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> BRAZIER = Registration.BLOCKS.register("brazier_block", () -> new BrazierBlock(Properties.of().mapColor(MapColor.METAL)
            .forceSolidOn().strength(3.5F).sound(SoundType.METAL).lightLevel(BrazierBlock.LIGHT_EMISSION).noOcclusion()));

    // ------------------------------------------------------------------
    // Slab tables. Bed-like two-block furniture, so they are registered explicitly rather than
    // through the ModMaterials.STONE loop - a table per material would add two blockstates and an
    // item for all ~30 stones. Adding one is a register(...) line here plus a slabTableBlock(...)
    // line in ModBlockStateProvider and a slabTableItem(...) line in ItemModelsProvider.
    // PushReaction.DESTROY keeps a piston from separating the halves.
    // ------------------------------------------------------------------
    private static RegistryObject<Block> slabTable(String id, Block propsFrom) {
        return stone(id, () -> new SlabTableBlock(
                Properties.copy(propsFrom).noOcclusion().pushReaction(PushReaction.DESTROY)));
    }

    public static final RegistryObject<Block> STONE_SLAB_TABLE = slabTable("stone_slab_table", Blocks.STONE);
    public static final RegistryObject<Block> STONE_BRICKS_SLAB_TABLE = slabTable("stone_bricks_slab_table", Blocks.STONE_BRICKS);
    public static final RegistryObject<Block> MOSSY_STONE_BRICKS_SLAB_TABLE = slabTable("mossy_stone_bricks_slab_table", Blocks.MOSSY_STONE_BRICKS);
    public static final RegistryObject<Block> SMOOTH_STONE_SLAB_TABLE = slabTable("smooth_stone_slab_table", Blocks.SMOOTH_STONE);
    public static final RegistryObject<Block> SMOOTH_SANDSTONE_SLAB_TABLE = slabTable("smooth_sandstone_slab_table", Blocks.SMOOTH_SANDSTONE);
    public static final RegistryObject<Block> OSSUARY_BRICKS_SLAB_TABLE = slabTable("ossuary_bricks_slab_table", Blocks.STONE_BRICKS);

    // Dark iron grates in their rust stages. Separate blocks, not a weathering chain (see
    // AgedIronFamily): a builder places whichever stage they want. Same properties as the plain grate -
    // rust is only the texture (tools/gen_rusted_dark_iron_textures.py).
    public static final AgedIronFamily DARK_IRON_GRATES = AgedIronFamily.register("dark_iron_grate", AgedIronFamily.ALL_AGES,
            age -> age == AgedIronFamily.Age.PLAIN
                    ? Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F).noOcclusion()
                    : Properties.copy(ModBlocks.DARK_IRON_GRATES.get(AgedIronFamily.Age.PLAIN).get()),
            HeavyGrateBlock::new);

    // Copper families: 4 weathering ages plus a waxed twin of each (CopperFamily). Properties are
    // always copied from an EXPLICIT source family named right here, so a waxed block can never
    // copy the wrong age. The grate is the root most of the others borrow from.
    public static final CopperFamily COPPER_GRATES = CopperFamily.register("copper_grate",
            age -> age == WeatherState.UNAFFECTED ? copperGrateProperties()
                    : ModBlocks.COPPER_GRATES.props(WeatherState.UNAFFECTED).mapColor(copperGrateColor(age)),
            WeatheringCopperGrateBlock::new,
            age -> ModBlocks.COPPER_GRATES.props(age), WaterloggedCubeBlock::new);
    public static final CopperFamily COPPER_HEAVY_GRATES = CopperFamily.register("copper_heavy_grate",
            COPPER_GRATES::props, WeatheringHeavyGrateBlock::new, COPPER_GRATES::props, HeavyGrateBlock::new);
    public static final CopperFamily COPPER_VALVE_WHEELS = CopperFamily.register("copper_valve_wheel",
            COPPER_GRATES::props, WeatheringCopperValveWheelBlock::new, COPPER_GRATES::props, ValveWheelBlock::new);
    public static final CopperFamily COPPER_TRAPDOORS = CopperFamily.register("copper_trapdoor",
            COPPER_GRATES::props, WeatheringCopperTrapDoorBlock::new,
            COPPER_GRATES::props, p -> new TrapDoorBlock(p, BlockSetType.DARK_OAK));

    // dark iron heavy trapdoors in their rust stages - see the dark iron grates above
    public static final AgedIronFamily DARK_IRON_HEAVY_TRAPDOORS = AgedIronFamily.register("dark_iron_heavy_trapdoor", AgedIronFamily.ALL_AGES,
            age -> age == AgedIronFamily.Age.PLAIN
                    ? Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F).noOcclusion()
                    : Properties.copy(ModBlocks.DARK_IRON_HEAVY_TRAPDOORS.get(AgedIronFamily.Age.PLAIN).get()),
            HeavyTrapDoorBlock::new);
    public static final CopperFamily COPPER_HEAVY_TRAPDOORS = CopperFamily.register("copper_heavy_trapdoor",
            COPPER_TRAPDOORS::props, WeatheringHeavyTrapDoorBlock::new, COPPER_TRAPDOORS::props, HeavyTrapDoorBlock::new);

    public static final RegistryObject<Block> SQUARE_STONE_BRICK = stone("square_stone_brick", () -> {
        return new Block(Properties.copy(Blocks.STONE_BRICKS));
    });
    // A floor of irregular flagstones, a pattern three blocks square whose stones cross block edges:
    // each block shows the TILE its position picks. Stone bricks' properties.
    public static final RegistryObject<Block> FLAGSTONES = stone("flagstones",
            () -> new StackedPatternTileBlock(Properties.copy(Blocks.STONE_BRICKS)));
    // its weathered twins, the same pattern with the same TILE, so a weathering rule can swap them
    public static final RegistryObject<Block> CRACKED_FLAGSTONES = stone("cracked_flagstones",
            () -> new StackedPatternTileBlock(Properties.copy(Blocks.CRACKED_STONE_BRICKS)));

    // Saw traps: a floor block with a circular saw inside that rises, after a click and a short delay,
    // to cut whatever stands on it. Only a slot across the top gives it away. Drawn by SawTrapRenderer.
    public static final List<RegistryObject<? extends SawTrapBlock>> SAW_TRAPS = new ArrayList<>();
    public static final RegistryObject<SawTrapBlock> STONE_BRICK_SAW_TRAP = sawTrap("stone_brick",
            () -> new SawTrapBlock(Properties.copy(Blocks.STONE_BRICKS)));
    // the grave slab one keeps the pavement's TILE and LAYER, so it shows the floor's own slice
    public static final RegistryObject<SawTrapBlock> GRAVE_SLAB_SAW_TRAP = sawTrap("grave_slab",
            () -> new PatternSawTrapBlock(Properties.copy(Blocks.STONE_BRICKS)));

    private static RegistryObject<SawTrapBlock> sawTrap(String stone, Supplier<SawTrapBlock> block) {
        RegistryObject<SawTrapBlock> trap = stone(stone + "_saw_trap", block);
        SAW_TRAPS.add(trap);
        return trap;
    }
    public static final RegistryObject<Block> MOSSY_FLAGSTONES = stone("mossy_flagstones",
            () -> new StackedPatternTileBlock(Properties.copy(Blocks.MOSSY_STONE_BRICKS)));
    // A floor of small setts laid in overlapping arcs, fan paving, on the same three-block pattern
    // as the flagstones: the arcs cross block edges, and bulge toward FACING, any of four ways.
    // Cobblestone's properties.
    public static final RegistryObject<Block> FAN_COBBLES = stone("fan_cobbles",
            () -> new FacingPatternTileBlock(Properties.copy(Blocks.COBBLESTONE)));
    // its mossy twin, the same setts with the same TILE and FACING, so a rule can swap them
    public static final RegistryObject<Block> MOSSY_FAN_COBBLES = stone("mossy_fan_cobbles",
            () -> new FacingPatternTileBlock(Properties.copy(Blocks.MOSSY_COBBLESTONE)));
    // A floor of squared sandstone blocks laid in courses, on the same three-block pattern: the
    // joints cross block edges, and the courses run across FACING, so either way. Cut sandstone's
    // properties.
    public static final RegistryObject<Block> SANDSTONE_ASHLAR = stone("sandstone_ashlar",
            () -> new FacingPatternTileBlock(Properties.copy(Blocks.CUT_SANDSTONE)));
    // its aged twin, sand blown into the joints, the same stones with the same TILE and FACING, so
    // a rule can swap them
    public static final RegistryObject<Block> DRIFTED_SANDSTONE_ASHLAR = stone("drifted_sandstone_ashlar",
            () -> new FacingPatternTileBlock(Properties.copy(Blocks.CUT_SANDSTONE)));
    // A ritual circle chalked on a slab of polished deepslate or blackstone, three blocks across:
    // kept where its author drew it by structures, which only turn it (RitualCircleBlock).
    public static final RegistryObject<Block> DEEPSLATE_RITUAL_CIRCLE = stone("deepslate_ritual_circle",
            () -> new RitualCircleBlock(Properties.copy(Blocks.POLISHED_DEEPSLATE)));
    public static final RegistryObject<Block> BLACKSTONE_RITUAL_CIRCLE = stone("blackstone_ritual_circle",
            () -> new RitualCircleBlock(Properties.copy(Blocks.POLISHED_BLACKSTONE)));
    public static final RegistryObject<Block> MOSSY_SQUARE_STONE_BRICK = stone("mossy_square_stone_brick", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    // square_mud_brick is square_stone_brick's texture remapped onto the vanilla mud brick
    // palette, so its properties come from MUD_BRICKS rather than STONE_BRICKS.
    public static final RegistryObject<Block> SQUARE_MUD_BRICK = stone("square_mud_brick", () -> {
        return new Block(Properties.copy(Blocks.MUD_BRICKS));
    });

    // ------------------------------------------------------------------
    // square brick stairs / facades.
    // Registered explicitly rather than as ModMaterials.STONE entries: a Material there produces
    // all eleven stone block-types, and only stairs, facade and quarter facade are wanted here.
    // Datagen lists these facades by name (they are not DecorType blocks), and stone(...) tags
    // them for a pickaxe.
    // ------------------------------------------------------------------
    public static final RegistryObject<StairBlock> SQUARE_STONE_BRICK_STAIRS = stone("square_stone_brick_stairs", () -> {
        return new StairBlock(SQUARE_STONE_BRICK.get().defaultBlockState(), Properties.copy(Blocks.STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<StairBlock> SQUARE_MUD_BRICK_STAIRS = stone("square_mud_brick_stairs", () -> {
        return new StairBlock(SQUARE_MUD_BRICK.get().defaultBlockState(), Properties.copy(Blocks.MUD_BRICK_STAIRS));
    });
    // The mossy counterpart of SQUARE_STONE_BRICK_STAIRS; Dungeons2's weathering rules age square stone
    // brick stairs into it. Follows MOSSY_LARGE_BRICK_STAIRS -- mossy stone brick stairs' properties
    // over the mossy full block's state, and the mossy full block's texture.
    public static final RegistryObject<StairBlock> MOSSY_SQUARE_STONE_BRICK_STAIRS = stone("mossy_square_stone_brick_stairs", () -> {
        return new StairBlock(MOSSY_SQUARE_STONE_BRICK.get().defaultBlockState(), Properties.copy(Blocks.MOSSY_STONE_BRICK_STAIRS));
    });

    // Square stone brick slabs - the mod's first SlabBlock. A double slab drops two items, which
    // the blanket dropSelf in ModBlockLootTables would not do; see the SlabBlock branch there.
    public static final RegistryObject<SlabBlock> SQUARE_STONE_BRICK_SLAB = stone("square_stone_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.STONE_BRICK_SLAB));
    });
    public static final RegistryObject<SlabBlock> MOSSY_SQUARE_STONE_BRICK_SLAB = stone("mossy_square_stone_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.MOSSY_STONE_BRICK_SLAB));
    });

    public static final RegistryObject<Block> SQUARE_STONE_BRICK_FACADE_BLOCK = stone("square_stone_brick_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.STONE_BRICKS), DecorType.FACADE);
    });
    public static final RegistryObject<Block> SQUARE_MUD_BRICK_FACADE_BLOCK = stone("square_mud_brick_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.MUD_BRICKS), DecorType.FACADE);
    });
    public static final RegistryObject<Block> SQUARE_STONE_BRICK_QUARTER_FACADE_BLOCK = stone("square_stone_brick_quarter_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.STONE_BRICKS), DecorType.QUARTER_FACADE);
    });
    public static final RegistryObject<Block> SQUARE_MUD_BRICK_QUARTER_FACADE_BLOCK = stone("square_mud_brick_quarter_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.MUD_BRICKS), DecorType.QUARTER_FACADE);
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_STONE_BRICK_FACADE_BLOCK = stone("mossy_square_stone_brick_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.MOSSY_STONE_BRICKS), DecorType.FACADE);
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_STONE_BRICK_QUARTER_FACADE_BLOCK = stone("mossy_square_stone_brick_quarter_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.MOSSY_STONE_BRICKS), DecorType.QUARTER_FACADE);
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_MUD_BRICK_FACADE_BLOCK = stone("mossy_square_mud_brick_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.MUD_BRICKS), DecorType.FACADE);
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_MUD_BRICK_QUARTER_FACADE_BLOCK = stone("mossy_square_mud_brick_quarter_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.MUD_BRICKS), DecorType.QUARTER_FACADE);
    });
    public static final RegistryObject<Block> LEFT_LARGE_STONE_BRICK = stone("left_large_stone_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.STONE_BRICKS));
    });
    public static final RegistryObject<Block> RIGHT_LARGE_STONE_BRICK = stone("right_large_stone_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.STONE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_LEFT_LARGE_STONE_BRICK = stone("mossy_left_large_stone_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.STONE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_RIGHT_LARGE_STONE_BRICK = stone("mossy_right_large_stone_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.STONE_BRICKS));
    });

    // the two halves of one large brick spanning two blocks, in the mud brick palette
    public static final RegistryObject<Block> LEFT_LARGE_MUD_BRICK = stone("left_large_mud_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.MUD_BRICKS));
    });
    public static final RegistryObject<Block> RIGHT_LARGE_MUD_BRICK = stone("right_large_mud_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.MUD_BRICKS));
    });

    // Mossy mud bricks take their properties from MUD_BRICKS - vanilla has no mossy mud brick to
    // copy - and their moss is the mod's usual overlay, unchanged from the stone and clay variants.
    public static final RegistryObject<Block> MOSSY_SQUARE_MUD_BRICK = stone("mossy_square_mud_brick", () -> {
        return new Block(Properties.copy(Blocks.MUD_BRICKS));
    });
    public static final RegistryObject<StairBlock> MOSSY_SQUARE_MUD_BRICK_STAIRS = stone("mossy_square_mud_brick_stairs", () -> {
        return new StairBlock(MOSSY_SQUARE_MUD_BRICK.get().defaultBlockState(), Properties.copy(Blocks.MUD_BRICK_STAIRS));
    });
    public static final RegistryObject<Block> MOSSY_LEFT_LARGE_MUD_BRICK = stone("mossy_left_large_mud_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.MUD_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_RIGHT_LARGE_MUD_BRICK = stone("mossy_right_large_mud_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.MUD_BRICKS));
    });

    // The square / large brick set in the deepslate brick palette - the same textures as the stone
    // set, per-shade remapped onto vanilla deepslate_bricks' seven shades (see
    // tools/gen_deepslate_brick_textures.py).
    public static final RegistryObject<Block> SQUARE_DEEPSLATE_BRICK = stone("square_deepslate_brick", () -> {
        return new Block(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });
    // As with the mud bricks above, vanilla has no mossy deepslate brick to copy, so the mossy
    // variants take their properties from the plain DEEPSLATE_BRICKS family.
    public static final RegistryObject<Block> MOSSY_SQUARE_DEEPSLATE_BRICK = stone("mossy_square_deepslate_brick", () -> {
        return new Block(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });
    public static final RegistryObject<StairBlock> SQUARE_DEEPSLATE_BRICK_STAIRS = stone("square_deepslate_brick_stairs", () -> {
        return new StairBlock(SQUARE_DEEPSLATE_BRICK.get().defaultBlockState(), Properties.copy(Blocks.DEEPSLATE_BRICK_STAIRS));
    });
    public static final RegistryObject<StairBlock> MOSSY_SQUARE_DEEPSLATE_BRICK_STAIRS = stone("mossy_square_deepslate_brick_stairs", () -> {
        return new StairBlock(MOSSY_SQUARE_DEEPSLATE_BRICK.get().defaultBlockState(), Properties.copy(Blocks.DEEPSLATE_BRICK_STAIRS));
    });
    public static final RegistryObject<SlabBlock> SQUARE_DEEPSLATE_BRICK_SLAB = stone("square_deepslate_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.DEEPSLATE_BRICK_SLAB));
    });
    public static final RegistryObject<SlabBlock> MOSSY_SQUARE_DEEPSLATE_BRICK_SLAB = stone("mossy_square_deepslate_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.DEEPSLATE_BRICK_SLAB));
    });
    // Unlike the stone and mud square bricks, which have plain facades only, these come in mossy
    // too - the mossy texture already exists for the full block, so the facade costs only the
    // registration and the DataGenMaps texture entry the facade generators look the material up by.
    public static final RegistryObject<Block> SQUARE_DEEPSLATE_BRICK_FACADE_BLOCK = stone("square_deepslate_brick_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS), DecorType.FACADE);
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_DEEPSLATE_BRICK_FACADE_BLOCK = stone("mossy_square_deepslate_brick_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS), DecorType.FACADE);
    });
    public static final RegistryObject<Block> SQUARE_DEEPSLATE_BRICK_QUARTER_FACADE_BLOCK = stone("square_deepslate_brick_quarter_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS), DecorType.QUARTER_FACADE);
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_DEEPSLATE_BRICK_QUARTER_FACADE_BLOCK = stone("mossy_square_deepslate_brick_quarter_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS), DecorType.QUARTER_FACADE);
    });
    public static final RegistryObject<Block> LEFT_LARGE_DEEPSLATE_BRICK = stone("left_large_deepslate_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });
    public static final RegistryObject<Block> RIGHT_LARGE_DEEPSLATE_BRICK = stone("right_large_deepslate_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_LEFT_LARGE_DEEPSLATE_BRICK = stone("mossy_left_large_deepslate_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_RIGHT_LARGE_DEEPSLATE_BRICK = stone("mossy_right_large_deepslate_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });

    // Chiseled Deepslate Bricks: vanilla's chiseled STONE BRICK carving retoned onto the deepslate
    // brick palette. Distinct from vanilla's own CHISELED_DEEPSLATE, which carries a different
    // carving and is a darker stone - this one is a member of the deepslate BRICK family and sits at
    // that family's brightness, so a course of it reads as part of a deepslate brick wall.
    // Plural, like Polished Andesite Bricks and vanilla's Chiseled Stone Bricks: the face shows
    // several bricks, unlike the square/large bricks which are one brick per block.
    public static final RegistryObject<Block> CHISELED_DEEPSLATE_BRICKS = stone("chiseled_deepslate_bricks", () -> {
        return new Block(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_CHISELED_DEEPSLATE_BRICKS = stone("mossy_chiseled_deepslate_bricks", () -> {
        return new Block(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });

    // Base blocks for the three mossy deepslate material families in ModMaterials.STONE. Vanilla
    // has no mossy deepslate to source them from, so the full block is registered here by hand
    // while the eleven decorative types come off the STONE loop.
    // Properties come from the plain block the moss grows on; only the texture differs.
    public static final RegistryObject<Block> MOSSY_DEEPSLATE_BRICKS = stone("mossy_deepslate_bricks", () -> {
        return new Block(Properties.copy(Blocks.DEEPSLATE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_DEEPSLATE_TILES = Registration.BLOCKS.register("mossy_deepslate_tiles", () -> {
        return new Block(Properties.copy(Blocks.DEEPSLATE_TILES));
    });
    public static final RegistryObject<Block> MOSSY_COBBLED_DEEPSLATE = Registration.BLOCKS.register("mossy_cobbled_deepslate", () -> {
        return new Block(Properties.copy(Blocks.COBBLED_DEEPSLATE));
    });
    // Mossy tuff: a single full block only, not a ModMaterials.STONE family. Properties from plain
    // tuff; texture from tools/gen_mossy_textures.py.
    public static final RegistryObject<Block> MOSSY_TUFF = Registration.BLOCKS.register("mossy_tuff", () -> {
        return new Block(Properties.copy(Blocks.TUFF));
    });
    // Stairs are not one of the eleven STONE block-types, so this is registered explicitly the way
    // MOSSY_POLISHED_ANDESITE_BRICK_STAIRS is - vanilla deepslate brick stairs' properties over the
    // mossy full block's state.
    public static final RegistryObject<StairBlock> MOSSY_DEEPSLATE_BRICK_STAIRS = stone("mossy_deepslate_brick_stairs", () -> {
        return new StairBlock(MOSSY_DEEPSLATE_BRICKS.get().defaultBlockState(), Properties.copy(Blocks.DEEPSLATE_BRICK_STAIRS));
    });

    // Ossuary Bricks: the vanilla stone brick pattern re-toned to a dirty bone, for the catacombs.
    public static final RegistryObject<Block> OSSUARY_BRICKS = stone("ossuary_bricks", () -> {
        return new Block(Properties.copy(Blocks.STONE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_OSSUARY_BRICKS = stone("mossy_ossuary_bricks", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    public static final RegistryObject<Block> CRACKED_OSSUARY_BRICKS = stone("cracked_ossuary_bricks", () -> {
        return new Block(Properties.copy(Blocks.CRACKED_STONE_BRICKS));
    });

    // Hewn Tufa: soft tunnel rock with pick marks, for catacomb walls that were dug rather than built.
    public static final RegistryObject<Block> HEWN_TUFA = stone("hewn_tufa", () -> {
        return new Block(Properties.copy(Blocks.TUFF));
    });
    public static final RegistryObject<Block> MOSSY_HEWN_TUFA = stone("mossy_hewn_tufa", () -> {
        return new Block(Properties.copy(Blocks.TUFF));
    });

    public static final RegistryObject<StairBlock> OSSUARY_BRICK_STAIRS = stone("ossuary_brick_stairs", () -> {
        return new StairBlock(OSSUARY_BRICKS.get().defaultBlockState(), Properties.copy(Blocks.STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<StairBlock> MOSSY_OSSUARY_BRICK_STAIRS = stone("mossy_ossuary_brick_stairs", () -> {
        return new StairBlock(MOSSY_OSSUARY_BRICKS.get().defaultBlockState(), Properties.copy(Blocks.MOSSY_STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<StairBlock> HEWN_TUFA_STAIRS = stone("hewn_tufa_stairs", () -> {
        return new StairBlock(HEWN_TUFA.get().defaultBlockState(), Properties.copy(Blocks.TUFF));
    });
    public static final RegistryObject<StairBlock> MOSSY_HEWN_TUFA_STAIRS = stone("mossy_hewn_tufa_stairs", () -> {
        return new StairBlock(MOSSY_HEWN_TUFA.get().defaultBlockState(), Properties.copy(Blocks.TUFF));
    });
    // slabs and walls for the catacombs' bricks and rock, as Ossuary Cobblestone has
    public static final RegistryObject<SlabBlock> OSSUARY_BRICK_SLAB = stone("ossuary_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.STONE_BRICK_SLAB));
    });
    public static final RegistryObject<WallBlock> OSSUARY_BRICK_WALL = stone("ossuary_brick_wall", () -> {
        return new WallBlock(Properties.copy(Blocks.STONE_BRICK_WALL));
    });
    public static final RegistryObject<SlabBlock> MOSSY_OSSUARY_BRICK_SLAB = stone("mossy_ossuary_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.MOSSY_STONE_BRICK_SLAB));
    });
    public static final RegistryObject<WallBlock> MOSSY_OSSUARY_BRICK_WALL = stone("mossy_ossuary_brick_wall", () -> {
        return new WallBlock(Properties.copy(Blocks.MOSSY_STONE_BRICK_WALL));
    });
    public static final RegistryObject<SlabBlock> HEWN_TUFA_SLAB = stone("hewn_tufa_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.TUFF));
    });
    public static final RegistryObject<WallBlock> HEWN_TUFA_WALL = stone("hewn_tufa_wall", () -> {
        return new WallBlock(Properties.copy(Blocks.TUFF).forceSolidOn());
    });

    public static final RegistryObject<Block> SQUARE_OSSUARY_BRICK = stone("square_ossuary_brick", () -> {
        return new Block(Properties.copy(Blocks.STONE_BRICKS));
    });
    public static final RegistryObject<StairBlock> SQUARE_OSSUARY_BRICK_STAIRS = stone("square_ossuary_brick_stairs", () -> {
        return new StairBlock(SQUARE_OSSUARY_BRICK.get().defaultBlockState(), Properties.copy(Blocks.STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_OSSUARY_BRICK = stone("mossy_square_ossuary_brick", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    public static final RegistryObject<StairBlock> MOSSY_SQUARE_OSSUARY_BRICK_STAIRS = stone("mossy_square_ossuary_brick_stairs", () -> {
        return new StairBlock(MOSSY_SQUARE_OSSUARY_BRICK.get().defaultBlockState(), Properties.copy(Blocks.MOSSY_STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<Block> LEFT_LARGE_OSSUARY_BRICK = stone("left_large_ossuary_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.STONE_BRICKS));
    });
    public static final RegistryObject<Block> RIGHT_LARGE_OSSUARY_BRICK = stone("right_large_ossuary_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.STONE_BRICKS));
    });
    // large tufa bricks: the large stone brick pair retoned to hewn tufa's palette, plain and mossy;
    // tuff's properties, as hewn tufa's
    public static final RegistryObject<Block> LEFT_LARGE_TUFA_BRICK = stone("left_large_tufa_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.TUFF));
    });
    public static final RegistryObject<Block> RIGHT_LARGE_TUFA_BRICK = stone("right_large_tufa_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.TUFF));
    });
    public static final RegistryObject<Block> MOSSY_LEFT_LARGE_TUFA_BRICK = stone("mossy_left_large_tufa_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.TUFF));
    });
    public static final RegistryObject<Block> MOSSY_RIGHT_LARGE_TUFA_BRICK = stone("mossy_right_large_tufa_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.TUFF));
    });
    // the square stone brick retoned to hewn tufa's palette, as the large tufa bricks are
    public static final RegistryObject<Block> SQUARE_TUFA_BRICK = stone("square_tufa_brick", () -> {
        return new Block(Properties.copy(Blocks.TUFF));
    });

    // Packed Skulls: a wall of skulls crammed together on tufa, a pattern three blocks square.
    public static final RegistryObject<Block> PACKED_SKULLS = stone("packed_skulls",
            () -> new WallPatternBlock(Properties.copy(Blocks.BONE_BLOCK)));

    // Jumbled Femurs: a wall of femurs thrown together on tufa, a pattern three blocks square.
    public static final RegistryObject<Block> JUMBLED_FEMURS = stone("jumbled_femurs",
            () -> new WallPatternBlock(Properties.copy(Blocks.BONE_BLOCK)));
    public static final RegistryObject<Block> CRUMBLING_BONE_WALL = stone("crumbling_bone_wall",
            () -> new CrumblingBoneWallBlock(Properties.copy(Blocks.BONE_BLOCK)));

    // Grave Slab Pavement: a floor of worn, faintly carved slabs in tufa's colours, on the same
    // three-block pattern as the flagstones: the joints cross block edges. Stone bricks' properties.
    public static final RegistryObject<Block> GRAVE_SLAB_PAVEMENT = stone("grave_slab_pavement",
            () -> new StackedPatternTileBlock(Properties.copy(Blocks.STONE_BRICKS)));
    // its weathered twin, the same pattern with the same TILE, so a weathering rule can swap them.
    // Pavement weathers cracked -> rubble | dirt, never to a cobblestone: it is one layer of slabs.
    public static final RegistryObject<Block> CRACKED_GRAVE_SLAB_PAVEMENT = stone("cracked_grave_slab_pavement",
            () -> new StackedPatternTileBlock(Properties.copy(Blocks.CRACKED_STONE_BRICKS)));

    // Ossuary Cobblestone: vanilla cobblestone re-toned to the ossuary bricks' dirty bone, what they
    // weather down to (bricks -> cracked | mossy -> cobblestone | mossy cobblestone -> rubble | dirt),
    // so the decay reads as one stone; vanilla's grey cobblestone beside them looked patched in.
    public static final RegistryObject<Block> OSSUARY_COBBLESTONE = stone("ossuary_cobblestone", () -> {
        return new Block(Properties.copy(Blocks.COBBLESTONE));
    });
    public static final RegistryObject<Block> MOSSY_OSSUARY_COBBLESTONE = stone("mossy_ossuary_cobblestone", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_COBBLESTONE));
    });
    public static final RegistryObject<StairBlock> OSSUARY_COBBLESTONE_STAIRS = stone("ossuary_cobblestone_stairs", () -> {
        return new StairBlock(OSSUARY_COBBLESTONE.get().defaultBlockState(), Properties.copy(Blocks.COBBLESTONE_STAIRS));
    });
    public static final RegistryObject<StairBlock> MOSSY_OSSUARY_COBBLESTONE_STAIRS = stone("mossy_ossuary_cobblestone_stairs", () -> {
        return new StairBlock(MOSSY_OSSUARY_COBBLESTONE.get().defaultBlockState(), Properties.copy(Blocks.MOSSY_COBBLESTONE_STAIRS));
    });
    public static final RegistryObject<SlabBlock> OSSUARY_COBBLESTONE_SLAB = stone("ossuary_cobblestone_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.COBBLESTONE_SLAB));
    });
    public static final RegistryObject<SlabBlock> MOSSY_OSSUARY_COBBLESTONE_SLAB = stone("mossy_ossuary_cobblestone_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.MOSSY_COBBLESTONE_SLAB));
    });
    // the mod's first WallBlocks: they join each other and other walls through BlockTags.WALLS
    public static final RegistryObject<WallBlock> OSSUARY_COBBLESTONE_WALL = stone("ossuary_cobblestone_wall", () -> {
        return new WallBlock(Properties.copy(Blocks.COBBLESTONE_WALL));
    });
    public static final RegistryObject<WallBlock> MOSSY_OSSUARY_COBBLESTONE_WALL = stone("mossy_ossuary_cobblestone_wall", () -> {
        return new WallBlock(Properties.copy(Blocks.MOSSY_COBBLESTONE_WALL));
    });

    // Knucklebone Paving: a dark pebble floor with small bones set in as a mosaic, on the same
    // three-block pattern. Cobblestone's properties.
    public static final RegistryObject<Block> KNUCKLEBONE_PAVING = stone("knucklebone_paving",
            () -> new StackedPatternTileBlock(Properties.copy(Blocks.COBBLESTONE)));

    // Opus Reticulatum: small square tufa stones set on the diagonal, a net of joints, for the
    // Roman walls of the Catacombs' first level (texture: tools/gen_opus_reticulatum_texture.py). Tuff's properties.
    public static final RegistryObject<Block> OPUS_RETICULATUM = stone("opus_reticulatum",
            () -> new Block(Properties.copy(Blocks.TUFF)));

    // Roots grown large, where the catacombs run close under the surface (textures:
    // tools/gen_root_textures.py): a full log-like root on any axis, and a 6px root that joins its
    // neighbours. Properties spelled out, not copied from a log - a log's map colour reads AXIS.
    public static final RegistryObject<Block> THICK_ROOT = Registration.BLOCKS.register("thick_root",
            () -> new RotatedPillarBlock(rootProperties()));
    public static final RegistryObject<Block> GNARLED_ROOT = Registration.BLOCKS.register("gnarled_root",
            () -> new GnarledRootBlock(rootProperties().noOcclusion()));

    // Carpet as a full block, for a library or a great hall: a three-block pattern with a border that
    // draws itself wherever the carpet ends (textures: tools/gen_carpet_textures.py). Wool's properties.
    // Each carpet, and the wool it is woven from. A colour is a line here and a row in the script.
    public static final Map<RegistryObject<Block>, Block> CARPETS = new LinkedHashMap<>();
    public static final RegistryObject<Block> CRIMSON_CARPET = carpet("crimson_carpet", DyeColor.RED, Blocks.RED_WOOL);
    public static final RegistryObject<Block> DEEP_BLUE_CARPET = carpet("deep_blue_carpet", DyeColor.BLUE, Blocks.BLUE_WOOL);
    public static final RegistryObject<Block> FOREST_GREEN_CARPET = carpet("forest_green_carpet", DyeColor.GREEN, Blocks.GREEN_WOOL);

    // Each threadbare carpet, and the carpet it is worn down from and joins into one rug with.
    public static final Map<RegistryObject<Block>, RegistryObject<Block>> THREADBARE_CARPETS = new LinkedHashMap<>();
    public static final RegistryObject<Block> THREADBARE_CRIMSON_CARPET = threadbare(CRIMSON_CARPET, DyeColor.RED);
    public static final RegistryObject<Block> THREADBARE_DEEP_BLUE_CARPET = threadbare(DEEP_BLUE_CARPET, DyeColor.BLUE);
    public static final RegistryObject<Block> THREADBARE_FOREST_GREEN_CARPET = threadbare(FOREST_GREEN_CARPET, DyeColor.GREEN);

    private static RegistryObject<Block> carpet(String name, DyeColor weave, Block wool) {
        RegistryObject<Block> block = carpet(name, weave);
        CARPETS.put(block, wool);
        return block;
    }

    private static RegistryObject<Block> threadbare(RegistryObject<Block> carpet, DyeColor weave) {
        RegistryObject<Block> block = carpet("threadbare_" + carpet.getId().getPath(), weave);
        THREADBARE_CARPETS.put(block, carpet);
        return block;
    }

    private static RegistryObject<Block> carpet(String name, DyeColor weave) {
        return Registration.BLOCKS.register(name,
                () -> new DungeonCarpetBlock(weave, Properties.of().mapColor(weave).instrument(NoteBlockInstrument.GUITAR)
                        .strength(0.8F).sound(SoundType.WOOL).ignitedByLava()));
    }

    // A tall bookcase as a full block, for a library: books and frame run across every bookcase facing
    // the same way (textures: tools/gen_bookcase_textures.py). The bookshelf's properties.
    public static final RegistryObject<Block> GRAND_BOOKCASE = Registration.BLOCKS.register("grand_bookcase",
            () -> new GrandBookcaseBlock(WoodType.DARK_OAK, Properties.copy(Blocks.BOOKSHELF)));
    public static final RegistryObject<Block> SPRUCE_GRAND_BOOKCASE = Registration.BLOCKS.register("spruce_grand_bookcase",
            () -> new GrandBookcaseBlock(WoodType.SPRUCE, Properties.copy(Blocks.BOOKSHELF)));

    // A cupboard that joins into a wall of Grand Bookcases and holds what a chest does
    // (textures: tools/gen_cabinet_textures.py). The barrel's properties.
    public static final RegistryObject<Block> LIBRARY_CABINET = Registration.BLOCKS.register("library_cabinet",
            () -> new LibraryCabinetBlock(WoodType.DARK_OAK, Properties.copy(Blocks.BARREL)));
    public static final RegistryObject<Block> SPRUCE_LIBRARY_CABINET = Registration.BLOCKS.register("spruce_library_cabinet",
            () -> new LibraryCabinetBlock(WoodType.SPRUCE, Properties.copy(Blocks.BARREL)));

    // A low iron-bound chest for books, with the cabinet's strength (model: blockbench/book_coffer.bbmodel).
    public static final RegistryObject<Block> BOOK_COFFER = Registration.BLOCKS.register("book_coffer",
            () -> new BookCofferBlock(Properties.copy(Blocks.BARREL).noOcclusion()));
    public static final RegistryObject<Block> SPRUCE_BOOK_COFFER = Registration.BLOCKS.register("spruce_book_coffer",
            () -> new BookCofferBlock(Properties.copy(Blocks.BARREL).noOcclusion()));

    // A glass-topped case that shows one thing, as a pedestal does (model: blockbench/display_case.bbmodel).
    public static final RegistryObject<Block> DISPLAY_CASE = Registration.BLOCKS.register("display_case",
            () -> new DisplayCaseBlock(Properties.copy(Blocks.BARREL).noOcclusion()));
    public static final RegistryObject<Block> SPRUCE_DISPLAY_CASE = Registration.BLOCKS.register("spruce_display_case",
            () -> new DisplayCaseBlock(Properties.copy(Blocks.BARREL).noOcclusion()));

    // An open rack that holds twelve of the mod's scrolls (model: blockbench/scroll_rack.bbmodel;
    // the scrolls' texture: tools/gen_scroll_rack_textures.py). The bookshelf's properties.
    public static final RegistryObject<Block> SCROLL_RACK = Registration.BLOCKS.register("scroll_rack",
            () -> new ScrollRackBlock(Properties.copy(Blocks.BOOKSHELF)));
    public static final RegistryObject<Block> SPRUCE_SCROLL_RACK = Registration.BLOCKS.register("spruce_scroll_rack",
            () -> new ScrollRackBlock(Properties.copy(Blocks.BOOKSHELF)));

    // Panelling for the walls between the bookcases, with their cornice and plinth
    // (textures: tools/gen_panelling_textures.py)
    public static final RegistryObject<Block> DARK_OAK_PANELLING = Registration.BLOCKS.register("dark_oak_panelling",
            () -> new PanellingBlock(Properties.copy(Blocks.DARK_OAK_PLANKS)));
    public static final RegistryObject<Block> SPRUCE_PANELLING = Registration.BLOCKS.register("spruce_panelling",
            () -> new PanellingBlock(Properties.copy(Blocks.SPRUCE_PLANKS)));
    // Pillars to go with it, with the same cornice and plinth
    public static final RegistryObject<Block> DARK_OAK_PANELLED_PILLAR = Registration.BLOCKS.register("dark_oak_panelled_pillar",
            () -> new PanelledPillarBlock(Properties.copy(Blocks.DARK_OAK_PLANKS)));
    public static final RegistryObject<Block> SPRUCE_PANELLED_PILLAR = Registration.BLOCKS.register("spruce_panelled_pillar",
            () -> new PanelledPillarBlock(Properties.copy(Blocks.SPRUCE_PLANKS)));

    // A ceiling of sunk panels, one to a block, between beams that run on from block to block
    // (texture: tools/gen_ceiling_textures.py)
    public static final RegistryObject<Block> DARK_OAK_COFFERED_CEILING = Registration.BLOCKS.register("dark_oak_coffered_ceiling",
            () -> new Block(Properties.copy(Blocks.DARK_OAK_PLANKS)));
    public static final RegistryObject<Block> SPRUCE_COFFERED_CEILING = Registration.BLOCKS.register("spruce_coffered_ceiling",
            () -> new Block(Properties.copy(Blocks.SPRUCE_PLANKS)));

    // Herringbone floors, each to set off furniture in the other wood
    // (textures: tools/gen_parquet_textures.py)
    public static final RegistryObject<Block> SPRUCE_PARQUET = Registration.BLOCKS.register("spruce_parquet",
            () -> new ParquetBlock(Properties.copy(Blocks.SPRUCE_PLANKS)));
    public static final RegistryObject<Block> DARK_OAK_PARQUET = Registration.BLOCKS.register("dark_oak_parquet",
            () -> new ParquetBlock(Properties.copy(Blocks.DARK_OAK_PLANKS)));

    /** A desk or chair and the wood it is made of, named as vanilla names it. */
    public record WoodFurniture(RegistryObject<Block> block, String wood, Block planks, Block slab) {}

    // Writing desks with leather tops that join side by side (DeskBlock). Their planks' properties.
    public static final List<WoodFurniture> DESKS = new ArrayList<>();
    public static final RegistryObject<Block> DARK_OAK_DESK = desk("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB);
    public static final RegistryObject<Block> SPRUCE_DESK = desk("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB);

    private static RegistryObject<Block> desk(String wood, Block planks, Block slab) {
        RegistryObject<Block> block = Registration.BLOCKS.register(wood + "_desk",
                () -> new DeskBlock(Properties.copy(planks).noOcclusion()));
        DESKS.add(new WoodFurniture(block, wood, planks, slab));
        return block;
    }

    // Tables with the desks' leather tops, that grow in every direction (LibraryTableBlock).
    public static final List<WoodFurniture> LIBRARY_TABLES = new ArrayList<>();
    public static final RegistryObject<Block> DARK_OAK_LIBRARY_TABLE = libraryTable("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB);
    public static final RegistryObject<Block> SPRUCE_LIBRARY_TABLE = libraryTable("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB);

    private static RegistryObject<Block> libraryTable(String wood, Block planks, Block slab) {
        RegistryObject<Block> block = Registration.BLOCKS.register(wood + "_library_table",
                () -> new LibraryTableBlock(Properties.copy(planks).noOcclusion()));
        LIBRARY_TABLES.add(new WoodFurniture(block, wood, planks, slab));
        return block;
    }

    // Small tables with a drawer that holds things (SideTableBlock). Their planks' properties.
    public static final List<WoodFurniture> SIDE_TABLES = new ArrayList<>();
    public static final RegistryObject<Block> DARK_OAK_SIDE_TABLE = sideTable("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB);
    public static final RegistryObject<Block> SPRUCE_SIDE_TABLE = sideTable("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB);

    private static RegistryObject<Block> sideTable(String wood, Block planks, Block slab) {
        RegistryObject<Block> block = Registration.BLOCKS.register(wood + "_side_table",
                () -> new SideTableBlock(Properties.copy(planks).noOcclusion()));
        SIDE_TABLES.add(new WoodFurniture(block, wood, planks, slab));
        return block;
    }

    // High-backed chairs to go with the desks, which can be sat on (ChairBlock).
    public static final List<WoodFurniture> CHAIRS = new ArrayList<>();
    public static final RegistryObject<Block> DARK_OAK_CHAIR = chair("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB);
    public static final RegistryObject<Block> SPRUCE_CHAIR = chair("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB);

    private static RegistryObject<Block> chair(String wood, Block planks, Block slab) {
        RegistryObject<Block> block = Registration.BLOCKS.register(wood + "_chair",
                () -> new ChairBlock(Properties.copy(planks).noOcclusion()));
        CHAIRS.add(new WoodFurniture(block, wood, planks, slab));
        return block;
    }

    // Leather armchairs, which join side by side into a settee (ArmchairBlock).
    public static final List<WoodFurniture> ARMCHAIRS = new ArrayList<>();
    public static final RegistryObject<Block> DARK_OAK_ARMCHAIR = armchair("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB);
    public static final RegistryObject<Block> SPRUCE_ARMCHAIR = armchair("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB);

    private static RegistryObject<Block> armchair(String wood, Block planks, Block slab) {
        RegistryObject<Block> block = Registration.BLOCKS.register(wood + "_armchair",
                () -> new ArmchairBlock(Properties.copy(planks).noOcclusion()));
        ARMCHAIRS.add(new WoodFurniture(block, wood, planks, slab));
        return block;
    }

    // The library's props (textures: tools/gen_library_prop_textures.py)
    public static final RegistryObject<Block> GLOBE = globe("globe");
    public static final RegistryObject<Block> SPRUCE_GLOBE = globe("spruce_globe");
    public static final RegistryObject<Block> LIBRARY_LADDER = Registration.BLOCKS.register("library_ladder",
            () -> new LibraryLadderBlock(Properties.copy(Blocks.LADDER)));
    public static final RegistryObject<Block> DARK_OAK_LIBRARY_LADDER = Registration.BLOCKS.register("dark_oak_library_ladder",
            () -> new LibraryLadderBlock(Properties.copy(Blocks.LADDER)));

    private static RegistryObject<Block> globe(String name) {
        return Registration.BLOCKS.register(name,
                () -> new LibraryPropBlock(Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion(),
                        new double[] {3, 0, 3, 13, 2, 13}, new double[] {2, 3, 3, 14, 15, 13}));
    }

    /** The library's blocks in one wood, named as vanilla names it. The blocks made first keep ids with no wood in them. */
    public record LibrarySet(String wood, Block planks, Block slab, RegistryObject<Block> bookcase, RegistryObject<Block> cabinet,
                             RegistryObject<Block> coffer, RegistryObject<Block> displayCase, RegistryObject<Block> scrollRack,
                             RegistryObject<Block> panelling, RegistryObject<Block> pillar, RegistryObject<Block> ceiling, RegistryObject<Block> parquet,
                             RegistryObject<Block> globe, RegistryObject<Block> ladder) {
        public List<RegistryObject<Block>> all() {
            return List.of(bookcase, cabinet, coffer, displayCase, scrollRack, panelling, pillar, ceiling, parquet, globe, ladder);
        }
    }

    public static final List<LibrarySet> LIBRARY_SETS = List.of(
            new LibrarySet("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_SLAB, GRAND_BOOKCASE, LIBRARY_CABINET, BOOK_COFFER,
                    DISPLAY_CASE, SCROLL_RACK, DARK_OAK_PANELLING, DARK_OAK_PANELLED_PILLAR, DARK_OAK_COFFERED_CEILING, DARK_OAK_PARQUET, GLOBE, DARK_OAK_LIBRARY_LADDER),
            new LibrarySet("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_SLAB, SPRUCE_GRAND_BOOKCASE, SPRUCE_LIBRARY_CABINET, SPRUCE_BOOK_COFFER,
                    SPRUCE_DISPLAY_CASE, SPRUCE_SCROLL_RACK, SPRUCE_PANELLING, SPRUCE_PANELLED_PILLAR, SPRUCE_COFFERED_CEILING, SPRUCE_PARQUET, SPRUCE_GLOBE, LIBRARY_LADDER));

    // Epitaph plaques: small marble tablets on a wall over a grave, carved and painted red - a wide
    // epitaph and two square signs (textures: tools/gen_epitaph_plaque_textures.py). Calcite's properties.
    public static final RegistryObject<Block> EPITAPH_PLAQUE = stone("epitaph_plaque",
            () -> new EpitaphPlaqueBlock(Properties.copy(Blocks.CALCITE).noOcclusion(), 12, 4, 12));
    public static final RegistryObject<Block> CHI_RHO_PLAQUE = stone("chi_rho_plaque",
            () -> new EpitaphPlaqueBlock(Properties.copy(Blocks.CALCITE).noOcclusion(), 10, 3, 13));
    public static final RegistryObject<Block> ANCHOR_PLAQUE = stone("anchor_plaque",
            () -> new EpitaphPlaqueBlock(Properties.copy(Blocks.CALCITE).noOcclusion(), 10, 3, 13));

    // Polished Andesite Bricks: the vanilla stone brick pattern re-toned onto polished andesite's
    // own palette, the way vanilla derives deepslate_bricks from polished_deepslate. Plural, because
    // the texture shows several bricks - unlike square/large bricks, which are one brick per block.
    // Not a ModMaterials.STONE entry: that would produce all eleven stone block-types at once.
    public static final RegistryObject<Block> POLISHED_ANDESITE_BRICKS = stone("polished_andesite_bricks", () -> {
        return new Block(Properties.copy(Blocks.POLISHED_ANDESITE));
    });
    public static final RegistryObject<StairBlock> POLISHED_ANDESITE_BRICK_STAIRS = stone("polished_andesite_brick_stairs", () -> {
        return new StairBlock(POLISHED_ANDESITE_BRICKS.get().defaultBlockState(), Properties.copy(Blocks.POLISHED_ANDESITE_STAIRS));
    });
    // Vanilla has no mossy polished andesite to copy properties from, so - as with mossy_bricks/
    // mossy_large_bricks above - these take their properties from MOSSY_STONE_BRICKS instead.
    public static final RegistryObject<Block> MOSSY_POLISHED_ANDESITE_BRICKS = stone("mossy_polished_andesite_bricks", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    public static final RegistryObject<StairBlock> MOSSY_POLISHED_ANDESITE_BRICK_STAIRS = stone("mossy_polished_andesite_brick_stairs", () -> {
        return new StairBlock(MOSSY_POLISHED_ANDESITE_BRICKS.get().defaultBlockState(), Properties.copy(Blocks.MOSSY_STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<Block> MOSSY_BRICKS = stone("mossy_bricks", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    // vanilla has no cracked red bricks; texture from tools/gen_cracked_bricks_texture.py
    public static final RegistryObject<Block> CRACKED_BRICKS = stone("cracked_bricks", () -> {
        return new Block(Properties.copy(Blocks.BRICKS));
    });
    // red bricks laid flat in a herringbone, for floors; texture from tools/gen_herringbone_bricks_texture.py
    public static final RegistryObject<Block> HERRINGBONE_BRICKS = stone("herringbone_bricks", () -> {
        return new Block(Properties.copy(Blocks.BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_HERRINGBONE_BRICKS = stone("mossy_herringbone_bricks", () -> {
        return new Block(Properties.copy(Blocks.BRICKS));
    });
    // squared stones of mixed sizes in one repeating block, the one-block form of mixed ashlar;
    // texture from tools/gen_mixed_ashlar_texture.py
    public static final RegistryObject<Block> MIXED_ASHLAR = stone("mixed_ashlar", () -> {
        return new Block(Properties.copy(Blocks.STONE_BRICKS));
    });
    // moss grown in its own joints (the same script); no cracked twin, since one block's cracks
    // would repeat on every block of a floor
    public static final RegistryObject<Block> MOSSY_MIXED_ASHLAR = stone("mossy_mixed_ashlar", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    public static final RegistryObject<StairBlock> MOSSY_BRICK_STAIRS =stone("mossy_brick_stairs", () -> {
        return new StairBlock(Blocks.BRICKS.defaultBlockState(), Properties.copy(Blocks.MOSSY_STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<Block> LARGE_BRICKS = stone("large_bricks", () -> {
        return new Block(Properties.copy(Blocks.STONE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_LARGE_BRICKS = stone("mossy_large_bricks", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    public static final RegistryObject<StairBlock> LARGE_BRICK_STAIRS = stone("large_brick_stairs", () -> {
        return new StairBlock(LARGE_BRICKS.get().defaultBlockState(), Properties.copy(Blocks.STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<StairBlock> MOSSY_LARGE_BRICK_STAIRS = stone("mossy_large_brick_stairs", () -> {
        return new StairBlock(MOSSY_LARGE_BRICKS.get().defaultBlockState(), Properties.copy(Blocks.MOSSY_STONE_BRICK_STAIRS));
    });
    public static final RegistryObject<Block> SQUARE_BRICK = stone("square_brick", () -> {
        return new Block(Properties.copy(Blocks.BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_BRICK = stone("mossy_square_brick", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    // square brick stairs, plain and mossy, as the stone and deepslate square bricks have
    public static final RegistryObject<StairBlock> SQUARE_BRICK_STAIRS = stone("square_brick_stairs", () -> {
        return new StairBlock(SQUARE_BRICK.get().defaultBlockState(), Properties.copy(Blocks.BRICK_STAIRS));
    });
    public static final RegistryObject<StairBlock> MOSSY_SQUARE_BRICK_STAIRS = stone("mossy_square_brick_stairs", () -> {
        return new StairBlock(MOSSY_SQUARE_BRICK.get().defaultBlockState(), Properties.copy(Blocks.BRICK_STAIRS));
    });
    // slabs for the square bricks that had none, so every square brick has the full set
    public static final RegistryObject<SlabBlock> SQUARE_BRICK_SLAB = stone("square_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.BRICK_SLAB));
    });
    public static final RegistryObject<SlabBlock> MOSSY_SQUARE_BRICK_SLAB = stone("mossy_square_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.BRICK_SLAB));
    });
    public static final RegistryObject<SlabBlock> SQUARE_MUD_BRICK_SLAB = stone("square_mud_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.MUD_BRICK_SLAB));
    });
    public static final RegistryObject<SlabBlock> MOSSY_SQUARE_MUD_BRICK_SLAB = stone("mossy_square_mud_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.MUD_BRICK_SLAB));
    });
    public static final RegistryObject<SlabBlock> SQUARE_OSSUARY_BRICK_SLAB = stone("square_ossuary_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.STONE_BRICK_SLAB));
    });
    public static final RegistryObject<SlabBlock> MOSSY_SQUARE_OSSUARY_BRICK_SLAB = stone("mossy_square_ossuary_brick_slab", () -> {
        return new SlabBlock(Properties.copy(Blocks.MOSSY_STONE_BRICK_SLAB));
    });
    // square brick facades, as the stone, mud and deepslate square bricks have
    public static final RegistryObject<Block> SQUARE_BRICK_FACADE_BLOCK = stone("square_brick_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.BRICKS), DecorType.FACADE);
    });
    public static final RegistryObject<Block> SQUARE_BRICK_QUARTER_FACADE_BLOCK = stone("square_brick_quarter_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.BRICKS), DecorType.QUARTER_FACADE);
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_BRICK_FACADE_BLOCK = stone("mossy_square_brick_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.MOSSY_STONE_BRICKS), DecorType.FACADE);
    });
    public static final RegistryObject<Block> MOSSY_SQUARE_BRICK_QUARTER_FACADE_BLOCK = stone("mossy_square_brick_quarter_facade_block", () -> {
        return new FacadeShapeBlock(Properties.copy(Blocks.MOSSY_STONE_BRICKS), DecorType.QUARTER_FACADE);
    });
    public static final RegistryObject<Block> LEFT_LARGE_BRICK = stone("left_large_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.BRICKS));
    });
    public static final RegistryObject<Block> RIGHT_LARGE_BRICK = stone("right_large_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_LEFT_LARGE_BRICK = stone("mossy_left_large_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.STONE_BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_RIGHT_LARGE_BRICK = stone("mossy_right_large_brick", () -> {
        return new FacingBlock(Properties.copy(Blocks.STONE_BRICKS));
    });

    public static final RegistryObject<Block> COBBLESTONE_BRICK = stone("cobblestone_brick", () -> {
        return new Block(Properties.copy(Blocks.COBBLESTONE));
    });
    public static final RegistryObject<Block> MOSSY_COBBLESTONE_BRICK = stone("mossy_cobblestone_brick", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_COBBLESTONE));
    });
    // rubble: plain full blocks, cobblestone-grade properties
    public static final RegistryObject<Block> RUBBLE = Registration.BLOCKS.register("rubble", () -> {
        return new Block(Properties.copy(Blocks.COBBLESTONE));
    });
    public static final RegistryObject<Block> MOSSY_RUBBLE = Registration.BLOCKS.register("mossy_rubble", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_COBBLESTONE));
    });
    // rubble in red brick, plain and mossy: rubble.png recoloured (tools/gen_brick_rubble.py),
    // bricks' properties
    public static final RegistryObject<Block> BRICK_RUBBLE = stone("brick_rubble", () -> {
        return new Block(Properties.copy(Blocks.BRICKS));
    });
    public static final RegistryObject<Block> MOSSY_BRICK_RUBBLE = stone("mossy_brick_rubble", () -> {
        return new Block(Properties.copy(Blocks.BRICKS));
    });
    // a full block only - it has no material family in ModMaterials.STONE, so no decorative
    // pieces and no stonecutting recipes. Vanilla has no mossy chiseled stone bricks, so it is
    // crafted (chiseled_stone_bricks + vine; a hand-written recipe in src/main/resources).
    public static final RegistryObject<Block> MOSSY_CHISELED_STONE_BRICKS = stone("mossy_chiseled_stone_bricks", () -> {
        return new Block(Properties.copy(Blocks.MOSSY_STONE_BRICKS));
    });
    public static final RegistryObject<Block> GRAVEL_BRICK = stone("gravel_brick", () -> {
        return new GravelBlock(Properties.copy(Blocks.GRAVEL));
    });
    ///// plants /////
    // mold / moss
    public static final RegistryObject<Block> MOLD = Registration.BLOCKS.register("mold", () -> {
        return new Mold(Properties.copy(Blocks.GLOW_LICHEN).lightLevel(GlowLichenBlock.emission(0)));
    });
    public static final RegistryObject<Block> LICHEN = Registration.BLOCKS.register("lichen", () -> {
        return new Lichen(Properties.copy(Blocks.GLOW_LICHEN).lightLevel(GlowLichenBlock.emission(0)));
    });

    public static final RegistryObject<Block> ROOTS = Registration.BLOCKS.register("roots_head", () -> new RootsHeadBlock(BlockBehaviour.Properties.copy(Blocks.WEEPING_VINES)));
    public static final RegistryObject<Block> ROOTS_BODY = Registration.BLOCKS.register("roots_body", () -> new RootsBodyBlock(BlockBehaviour.Properties.copy(Blocks.WEEPING_VINES_PLANT)));

    ///// end of plants /////
    ///
    // sewer
    public static final RegistryObject<Block> WEATHERED_COPPER_SEWER = Registration.BLOCKS.register("weathered_copper_sewer_block", () -> new SewerBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));
    public static final RegistryObject<Block> TERRACOTTA_SEWER = Registration.BLOCKS.register("terracotta_sewer_block", () -> new SewerBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));

    // wall ring
    public static final RegistryObject<Block> WALL_RING = Registration.BLOCKS.register("wall_ring", () -> new WallRingBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));

    // swinging chain: one block per segment, stacked like a vanilla chain.
    // noOcclusion + noCollission because it's drawn by a BlockEntityRenderer and walked through.
    // Light comes from whatever fixture is attached, so it has to be a function of the state.
    public static final RegistryObject<Block> SWINGING_CHAIN = Registration.BLOCKS.register("swinging_chain",
            () -> new SwingingChainBlock(Properties.of().mapColor(MapColor.METAL)
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.CHAIN)
                    .noOcclusion()
                    .noCollission()
                    .lightLevel(SwingingChainBlock::lightEmission)));

    // ------------------------------------------------------------------
    // Wall banners. Every variant is the same block with a different texture - the design, the
    // grime, the tears and the bloodstains all live in the PNG, so a variant costs no code.
    //
    // Cloth, so NO requiresCorrectToolForDrops and no mineable tag (an axe only takes them down
    // faster) - a block that requires the correct tool while belonging to no tool tag can never be
    // mined for drops, and datagen now refuses to generate one.
    // ------------------------------------------------------------------

    private static Properties bannerProps(MapColor mapColor) {
        return Properties.of().mapColor(mapColor)
                .strength(1.0F)
                .sound(SoundType.WOOL)
                .noOcclusion()
                .noCollission();
    }

    /** Registers a two-block banner variant and records it in {@link #BANNERS}. */
    private static RegistryObject<Block> banner(String id, MapColor mapColor) {
        RegistryObject<Block> block = Registration.BLOCKS.register(id,
                () -> new DungeonBannerBlock(bannerProps(mapColor)));
        BANNERS.add(block);
        return block;
    }

    /**
     * Registers a one-block pennant. Also goes in {@link #BANNERS} - the list drives the datagen
     * loops and the shared BlockEntityType's valid-blocks, and both shapes want all of that. The
     * loot generator tells them apart by class instead, since only the two-block banner needs the
     * one-item-per-pair condition.
     */
    private static RegistryObject<Block> pennant(String id, MapColor mapColor) {
        RegistryObject<Block> block = Registration.BLOCKS.register(id,
                () -> new PennantBlock(bannerProps(mapColor)));
        BANNERS.add(block);
        return block;
    }

    public static final RegistryObject<Block> DUNGEON_BANNER = banner("dungeon_banner", MapColor.COLOR_RED);
    public static final RegistryObject<Block> GRIMY_BANNER = banner("grimy_banner", MapColor.COLOR_RED);
    public static final RegistryObject<Block> TATTERED_BANNER = banner("tattered_banner", MapColor.COLOR_RED);
    public static final RegistryObject<Block> ORC_BANNER = banner("orc_banner", MapColor.TERRACOTTA_GREEN);
    public static final RegistryObject<Block> TATTERED_ORC_BANNER =
            banner("tattered_orc_banner", MapColor.TERRACOTTA_GREEN);
    public static final RegistryObject<Block> BLOODSTAINED_ORC_BANNER =
            banner("bloodstained_orc_banner", MapColor.TERRACOTTA_GREEN);
    public static final RegistryObject<Block> UNDEAD_BANNER = banner("undead_banner", MapColor.COLOR_BLACK);
    public static final RegistryObject<Block> TATTERED_UNDEAD_BANNER =
            banner("tattered_undead_banner", MapColor.COLOR_BLACK);
    public static final RegistryObject<Block> BLOODSTAINED_UNDEAD_BANNER =
            banner("bloodstained_undead_banner", MapColor.COLOR_BLACK);
    public static final RegistryObject<Block> DWARVEN_BANNER = banner("dwarven_banner", MapColor.COLOR_BLUE);
    public static final RegistryObject<Block> TATTERED_DWARVEN_BANNER =
            banner("tattered_dwarven_banner", MapColor.COLOR_BLUE);
    public static final RegistryObject<Block> BLOODSTAINED_DWARVEN_BANNER =
            banner("bloodstained_dwarven_banner", MapColor.COLOR_BLUE);
    public static final RegistryObject<Block> CULT_BANNER = banner("cult_banner", MapColor.COLOR_PURPLE);
    public static final RegistryObject<Block> TATTERED_CULT_BANNER =
            banner("tattered_cult_banner", MapColor.COLOR_PURPLE);
    public static final RegistryObject<Block> BLOODSTAINED_CULT_BANNER =
            banner("bloodstained_cult_banner", MapColor.COLOR_PURPLE);
    public static final RegistryObject<Block> PLAGUE_BANNER = banner("plague_banner", MapColor.TERRACOTTA_YELLOW);
    public static final RegistryObject<Block> TATTERED_PLAGUE_BANNER =
            banner("tattered_plague_banner", MapColor.TERRACOTTA_YELLOW);
    public static final RegistryObject<Block> BLOODSTAINED_PLAGUE_BANNER =
            banner("bloodstained_plague_banner", MapColor.TERRACOTTA_YELLOW);

    // one-block pennants, pristine only for now
    public static final RegistryObject<Block> DUNGEON_PENNANT = pennant("dungeon_pennant", MapColor.COLOR_RED);
    public static final RegistryObject<Block> ORC_PENNANT = pennant("orc_pennant", MapColor.TERRACOTTA_GREEN);
    public static final RegistryObject<Block> UNDEAD_PENNANT = pennant("undead_pennant", MapColor.COLOR_BLACK);
    public static final RegistryObject<Block> DWARVEN_PENNANT = pennant("dwarven_pennant", MapColor.COLOR_BLUE);
    public static final RegistryObject<Block> CULT_PENNANT = pennant("cult_pennant", MapColor.COLOR_PURPLE);
    public static final RegistryObject<Block> PLAGUE_PENNANT =
            pennant("plague_pennant", MapColor.TERRACOTTA_YELLOW);

    // plate bracket
    public static final RegistryObject<Block> IRON_PLATE_BRACKET = Registration.BLOCKS.register("iron_plate_bracket_block", () -> new PlateBracketBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));
    public static final RegistryObject<Block> DARK_IRON_PLATE_BRACKET = Registration.BLOCKS.register("dark_iron_plate_bracket_block", () -> new PlateBracketBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));
    // weathering props from the trapdoor, waxed from the grate - as these always have been
    public static final CopperFamily COPPER_PLATE_BRACKETS = CopperFamily.register("copper_plate_bracket_block",
            COPPER_TRAPDOORS::props, WeatheringPlateBracketBlock::new, COPPER_GRATES::props, PlateBracketBlock::new);

    // angle/elbow plate bracket
    public static final RegistryObject<Block> IRON_ANGLE_PLATE_BRACKET = Registration.BLOCKS.register("iron_angle_plate_bracket_block", () -> new AnglePlateBracketBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));
    public static final RegistryObject<Block> DARK_IRON_ANGLE_PLATE_BRACKET = Registration.BLOCKS.register("dark_iron_angle_plate_bracket_block", () -> new AnglePlateBracketBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));
    // weathering props from the trapdoor, waxed from the grate - as these always have been
    public static final CopperFamily COPPER_ANGLE_PLATE_BRACKETS = CopperFamily.register("copper_angle_plate_bracket_block",
            COPPER_TRAPDOORS::props, WeatheringAnglePlateBracketBlock::new, COPPER_GRATES::props, AnglePlateBracketBlock::new);


    // corner plate bracket
    public static final RegistryObject<Block> IRON_CORNER_PLATE_BRACKET = Registration.BLOCKS.register("iron_corner_plate_bracket_block", () -> new CornerPlateBracketBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));
    public static final RegistryObject<Block> DARK_IRON_CORNER_PLATE_BRACKET = Registration.BLOCKS.register("dark_iron_corner_plate_bracket_block", () -> new CornerPlateBracketBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)));

    // weathering props from the trapdoor, waxed from the grate - as these always have been
    public static final CopperFamily COPPER_CORNER_PLATE_BRACKETS = CopperFamily.register("copper_corner_plate_bracket_block",
            COPPER_TRAPDOORS::props, WeatheringCornerPlateBracketBlock::new, COPPER_GRATES::props, CornerPlateBracketBlock::new);

    // hay patches
    public static final RegistryObject<Block> HAY_PATCH = Registration.BLOCKS.register("hay_patch_block", () -> new CarpetBlock(Properties.copy(Blocks.YELLOW_CARPET)));
    // noOcclusion: the dirty hay texture has gaps the floor shows through. A carpet otherwise counts
    // as covering the whole top face of the block under it, which stops drawing that face - and the
    // gaps then look through a hole in the ground to the sky.
    public static final RegistryObject<Block> DIRTY_HAY_PATCH = Registration.BLOCKS.register("dirty_hay_patch_block", () -> new CarpetBlock(Properties.copy(Blocks.YELLOW_CARPET).noOcclusion()));

    // greek blocks
    public static final RegistryObject<Block> STONE_GREEK_BLOCK = stone("stone_greek_block", () -> new FacingBlock(Properties.copy(Blocks.STONE)));
    public static final RegistryObject<Block> ANDESITE_GREEK_BLOCK = stone("andesite_greek_block", () -> new FacingBlock(Properties.copy(Blocks.ANDESITE)));
    public static final RegistryObject<Block> POLISHED_BASALT_GREEK_BLOCK = stone("polished_basalt_greek_block", () -> new FacingBlock(Properties.copy(Blocks.POLISHED_BASALT)));

    // Mossy polished basalt. A rotated pillar like vanilla polished basalt, so it keeps the
    // separate top and side textures rather than wrapping the side texture round every face
    // (tools/gen_mossy_textures.py).
    public static final RegistryObject<Block> MOSSY_POLISHED_BASALT = Registration.BLOCKS.register("mossy_polished_basalt", () -> {
        return new RotatedPillarBlock(Properties.copy(Blocks.POLISHED_BASALT));
    });

    // Dungeon doors: a vanilla wood's door reinforced, 2 blocks high, plus 3- and 4-high versions.
    // Ids: <wood>_dungeon_door, <wood>_dungeon_door_3, <wood>_dungeon_door_4. Registered in this
    // order - every 2-high door, then each wood's tall pair - as they always have been.
    public record DungeonDoor(String wood, Block vanillaDoor, int height, RegistryObject<Block> block) {
    }

    public static final List<DungeonDoor> DUNGEON_DOORS = new ArrayList<>();

    static {
        record Wood(String name, Block door, BlockSetType setType) {
        }
        List<Wood> woods = List.of(new Wood("spruce", Blocks.SPRUCE_DOOR, BlockSetType.SPRUCE),
                new Wood("crimson", Blocks.CRIMSON_DOOR, BlockSetType.CRIMSON),
                new Wood("dark_oak", Blocks.DARK_OAK_DOOR, BlockSetType.DARK_OAK),
                new Wood("mangrove", Blocks.MANGROVE_DOOR, BlockSetType.MANGROVE));
        for (Wood w : woods) {
            DUNGEON_DOORS.add(new DungeonDoor(w.name(), w.door(), 2, Registration.BLOCKS.register(w.name() + "_dungeon_door",
                    () -> new DungeonDoorBlock(Properties.copy(w.door()), w.setType()))));
        }
        for (Wood w : woods) {
            for (int height : new int[]{3, 4}) {
                DUNGEON_DOORS.add(new DungeonDoor(w.name(), w.door(), height, Registration.BLOCKS.register(w.name() + "_dungeon_door_" + height,
                        () -> new TallDoorBlock(Properties.copy(w.door()), w.setType(), height))));
            }
        }
    }

    public static final CopperFamily COPPER_DOORS = CopperFamily.register("copper_door",
            age -> age == WeatherState.UNAFFECTED
                    ? Properties.copy(Blocks.DARK_OAK_DOOR).mapColor(Blocks.COPPER_BLOCK.defaultMapColor()).strength(3.0F, 6.0F).sound(SoundType.COPPER)
                    : ModBlocks.COPPER_DOORS.props(WeatherState.UNAFFECTED).mapColor(COPPER_GRATES.get(age).get().defaultMapColor()),
            (age, p) -> new WeatheringCopperDoorBlock(BlockSetType.IRON, age, p),
            age -> ModBlocks.COPPER_DOORS.props(age), p -> new WaxedCopperDoorBlock(p, BlockSetType.IRON));
    // A cell door for a wall of vanilla iron bars. Vanilla iron door properties - pickaxe, 5.0
    // strength, metal sound - but it opens by hand; see IronBarsDoorBlock for why it keeps the
    // iron block set type anyway.
    public static final RegistryObject<Block> IRON_BARS_DOOR = Registration.BLOCKS.register("iron_bars_door",
            () -> new IronBarsDoorBlock(Properties.copy(Blocks.IRON_DOOR)));
    // An ossuary gate: bones in a diamond lattice in a femur frame. The iron bars door's centred
    // panel and hand-opening (villagers kept out, zombies can't break it); a bone block's sound.
    // Textures: tools/gen_bone_lattice_gate_textures.py
    public static final RegistryObject<Block> BONE_LATTICE_GATE = Registration.BLOCKS.register("bone_lattice_gate",
            () -> new IronBarsDoorBlock(Properties.of().mapColor(MapColor.SAND).strength(2.0F).sound(SoundType.BONE_BLOCK)
                    .requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.DESTROY)));

    // Dark iron bars, plain and lightly rusted, each with a matching cell door. Vanilla's own
    // IronBarsBlock, so they connect to each other and to vanilla iron bars exactly as iron bars
    // do. Textures: tools/gen_dark_iron_bars_textures.py. The tarnished pair is one light stage
    // only - rust as staining - and creative-only, like the tarnished dark iron grate.
    public static final List<AgedIronFamily.Age> BARS_AGES = List.of(AgedIronFamily.Age.PLAIN, AgedIronFamily.Age.TARNISHED);
    public static final AgedIronFamily DARK_IRON_BARS = AgedIronFamily.register("dark_iron_bars", BARS_AGES,
            age -> Properties.copy(Blocks.IRON_BARS), IronBarsBlock::new);
    // a vanilla ladder in every way but its look: a 3D model of dark iron rails and rungs, inside
    // the ladder's own shape. Iron bars' toughness, and like them it wants a pickaxe.
    public static final RegistryObject<Block> DARK_IRON_LADDER = Registration.BLOCKS.register("dark_iron_ladder",
            () -> new LadderBlock(Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops()
                    .strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
    // the bars' cell doors, one per bars age
    public static final AgedIronFamily DARK_IRON_BARS_DOORS = AgedIronFamily.register("dark_iron_bars_door", BARS_AGES,
            age -> Properties.copy(Blocks.IRON_DOOR), IronBarsDoorBlock::new);

    // Sharpened logs: the point of a palisade stake, set on the end of a log, one per vanilla wood.
    // Named after the stripped block they are crafted from, in vanilla's own words for it (log,
    // stem, block), so a creative search for "oak log" finds them. Properties are spelled out rather than copied from a log: vanilla log properties carry a map
    // colour function that reads the AXIS property, which this block does not have, so copying them
    // would crash the first time anything asked for its map colour. Values match the vanilla log -
    // strength 2, its wood's sound, its planks' map colour, and lava-flammable except the nether
    // stems. Every sharpened log is listed in SHARPENED_LOGS, which the datagen providers iterate.
    public static final List<RegistryObject<Block>> SHARPENED_LOGS = new ArrayList<>();
    // the other palisade pieces, one of each per wood, registered alongside its sharpened log
    public static final List<RegistryObject<Block>> CHEVALS_DE_FRISE = new ArrayList<>();
    public static final List<RegistryObject<Block>> WALKWAY_BRACKETS = new ArrayList<>();
    public static final RegistryObject<Block> SHARPENED_OAK_LOG = sharpened("oak_log", MapColor.WOOD, SoundType.WOOD, true);
    public static final RegistryObject<Block> SHARPENED_SPRUCE_LOG = sharpened("spruce_log", MapColor.PODZOL, SoundType.WOOD, true);
    public static final RegistryObject<Block> SHARPENED_BIRCH_LOG = sharpened("birch_log", MapColor.SAND, SoundType.WOOD, true);
    public static final RegistryObject<Block> SHARPENED_JUNGLE_LOG = sharpened("jungle_log", MapColor.DIRT, SoundType.WOOD, true);
    public static final RegistryObject<Block> SHARPENED_ACACIA_LOG = sharpened("acacia_log", MapColor.COLOR_ORANGE, SoundType.WOOD, true);
    public static final RegistryObject<Block> SHARPENED_DARK_OAK_LOG = sharpened("dark_oak_log", MapColor.COLOR_BROWN, SoundType.WOOD, true);
    public static final RegistryObject<Block> SHARPENED_MANGROVE_LOG = sharpened("mangrove_log", MapColor.COLOR_RED, SoundType.WOOD, true);
    public static final RegistryObject<Block> SHARPENED_CHERRY_LOG = sharpened("cherry_log", MapColor.TERRACOTTA_WHITE, SoundType.CHERRY_WOOD, true);
    public static final RegistryObject<Block> SHARPENED_BAMBOO_BLOCK = sharpened("bamboo_block", MapColor.COLOR_YELLOW, SoundType.BAMBOO_WOOD, true);
    public static final RegistryObject<Block> SHARPENED_CRIMSON_STEM = sharpened("crimson_stem", MapColor.CRIMSON_STEM, SoundType.STEM, false);
    public static final RegistryObject<Block> SHARPENED_WARPED_STEM = sharpened("warped_stem", MapColor.WARPED_STEM, SoundType.STEM, false);

    /**
     * Registers a wood's palisade pieces - its sharpened log, cheval-de-frise and walkway bracket -
     * so every wood always has all three. `log` is vanilla's word for the wood's log block
     * (oak_log, crimson_stem, bamboo_block); the wood's own name is what precedes its last word.
     */
    private static RegistryObject<Block> sharpened(String log, MapColor mapColor, SoundType sound, boolean burns) {
        Supplier<Properties> wood = () -> {
            Properties properties = Properties.of().mapColor(mapColor).instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F).sound(sound);
            return burns ? properties.ignitedByLava() : properties;
        };
        RegistryObject<Block> block = Registration.BLOCKS.register("sharpened_" + log, () -> new PyramidBlock(wood.get()));
        SHARPENED_LOGS.add(block);
        String name = log.substring(0, log.lastIndexOf('_'));
        CHEVALS_DE_FRISE.add(Registration.BLOCKS.register(name + "_cheval_de_frise",
                () -> new ChevalDeFriseBlock(wood.get().noOcclusion())));
        WALKWAY_BRACKETS.add(Registration.BLOCKS.register(name + "_walkway_bracket",
                () -> new WalkwayBracketBlock(wood.get())));
        return block;
    }


    // Spikes: iron bars' strength and sound. Not Properties.copy(IRON_BARS): that carries
    // noOcclusion, which would stop the plate's underside ever culling against the floor.
    public static final RegistryObject<Block> IRON_SPIKES = Registration.BLOCKS.register("iron_spikes",
            () -> new SpikesBlock(Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> DARK_IRON_SPIKES = Registration.BLOCKS.register("dark_iron_spikes",
            () -> new SpikesBlock(Properties.copy(IRON_SPIKES.get())));

    // Portcullis: lattice cells that join into a gate, and the winch above that raises it. See
    // PortcullisWinchBlock for how the two find each other. Iron bars' strength, and noOcclusion
    // on the lattice because the gate is mostly holes.
    public static final RegistryObject<Block> PORTCULLIS = Registration.BLOCKS.register("portcullis",
            () -> new PortcullisBlock(Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> PORTCULLIS_WINCH = Registration.BLOCKS.register("portcullis_winch",
            () -> new PortcullisWinchBlock(Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));

    // Dungeon furniture: props with moving parts, modelled in Blockbench (blockbench/*.bbmodel,
    // built into models by tools/bbmodel_to_block_models.py)
    public static final RegistryObject<Block> STONE_SARCOPHAGUS = Registration.BLOCKS.register("stone_sarcophagus",
            () -> new SarcophagusBlock(Properties.copy(Blocks.STONE_BRICKS)));
    public static final RegistryObject<Block> DEEPSLATE_SARCOPHAGUS = Registration.BLOCKS.register("deepslate_sarcophagus",
            () -> new SarcophagusBlock(Properties.copy(Blocks.DEEPSLATE_BRICKS)));
    // An altar three blocks wide, placed and broken as one; pistons cannot split it.
    public static final RegistryObject<Block> DEEPSLATE_ALTAR = Registration.BLOCKS.register("deepslate_altar",
            () -> new AltarBlock(Properties.copy(Blocks.POLISHED_DEEPSLATE).noOcclusion().pushReaction(PushReaction.BLOCK)));
    // An old copper bowl, green with age, that holds nothing, blood, or soul fire (light 10). Copper
    // so it reads as a vessel set on the altar, not a lump of the altar's own stone.
    public static final RegistryObject<Block> COPPER_OFFERING_BOWL = Registration.BLOCKS.register("copper_offering_bowl",
            () -> new OfferingBowlBlock(Properties.copy(Blocks.OXIDIZED_COPPER).noOcclusion()
                    .lightLevel(OfferingBowlBlock.LIGHT_EMISSION)));
    public static final RegistryObject<Block> IRON_MAIDEN = Registration.BLOCKS.register("iron_maiden",
            () -> new IronMaidenBlock(Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> GIBBET = Registration.BLOCKS.register("gibbet",
            () -> new GibbetBlock(Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
    // the pillory and the rack, dark oak, each empty and with a skeleton in it: the occupied one is
    // the same block with other models. Wood's strength and sound, and no tool needed.
    public static final RegistryObject<Block> PILLORY = Registration.BLOCKS.register("pillory",
            () -> new PilloryBlock(tortureWood()));
    public static final RegistryObject<Block> OCCUPIED_PILLORY = Registration.BLOCKS.register("occupied_pillory",
            () -> new PilloryBlock(tortureWood()));
    public static final RegistryObject<Block> TORTURE_RACK = Registration.BLOCKS.register("torture_rack",
            () -> new TortureRackBlock(tortureWood()));
    public static final RegistryObject<Block> OCCUPIED_TORTURE_RACK = Registration.BLOCKS.register("occupied_torture_rack",
            () -> new TortureRackBlock(tortureWood()));
    // Racks in the brazier's ironwork, with the brazier's leniency: no tool needed to take one
    // down. The firewood rack is mostly logs to look at and to hit, so wood's strength and sound;
    // the weapon rack is all iron, and holds its weapons in a block entity.
    public static final RegistryObject<Block> FIREWOOD_RACK = Registration.BLOCKS.register("firewood_rack",
            () -> new FirewoodRackBlock(Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS)
                    .forceSolidOn().strength(2.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> WEAPON_RACK = Registration.BLOCKS.register("weapon_rack",
            () -> new WeaponRackBlock(Properties.of().mapColor(MapColor.METAL)
                    .forceSolidOn().strength(3.5F).sound(SoundType.METAL).noOcclusion()));

    // Coffins: the sarcophagus in wood - the same block entity, sealing and guardian - with a
    // hinged lid. One per dungeon-door wood. Planks' properties, which carry no AXIS to trip on.
    public static final List<RegistryObject<Block>> COFFINS = new ArrayList<>();
    public static final RegistryObject<Block> SPRUCE_COFFIN = coffin("spruce", Blocks.SPRUCE_PLANKS);
    public static final RegistryObject<Block> DARK_OAK_COFFIN = coffin("dark_oak", Blocks.DARK_OAK_PLANKS);
    public static final RegistryObject<Block> CRIMSON_COFFIN = coffin("crimson", Blocks.CRIMSON_PLANKS);
    public static final RegistryObject<Block> MANGROVE_COFFIN = coffin("mangrove", Blocks.MANGROVE_PLANKS);

    private static RegistryObject<Block> coffin(String wood, Block planks) {
        RegistryObject<Block> block = Registration.BLOCKS.register(wood + "_coffin",
                () -> new CoffinBlock(Properties.copy(planks)));
        COFFINS.add(block);
        return block;
    }

    // A skull on a pike, two blocks tall. Wood's strength and sound, spelled out: see the note on
    // the sharpened logs about copying a log's properties.
    public static final RegistryObject<Block> SKULL_PIKE = Registration.BLOCKS.register("skull_pike",
            () -> new TallPropBlock(Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.DESTROY),
                    TallPropBlock.PIKE_POLE, TallPropBlock.PIKE_SKULL));
    // other heads on the same pike, the same size as the skull: a zombie's, and Steve's, fresh
    public static final RegistryObject<Block> ZOMBIE_HEAD_PIKE = Registration.BLOCKS.register("zombie_head_pike",
            () -> new TallPropBlock(Properties.copy(SKULL_PIKE.get()), TallPropBlock.PIKE_POLE, TallPropBlock.PIKE_SKULL));
    public static final RegistryObject<Block> BLOODY_STEVE_HEAD_PIKE = Registration.BLOCKS.register("bloody_steve_head_pike",
            () -> new TallPropBlock(Properties.copy(SKULL_PIKE.get()), TallPropBlock.PIKE_POLE, TallPropBlock.PIKE_SKULL));

    // The secret passage: a torch sconce that is a lever, doors that are wall until redstone opens
    // them, and a pedestal to put the prize on. The lever sconce copies the torch sconce's
    // properties exactly, so nothing about it gives it away.
    public static final RegistryObject<Block> LEVER_SCONCE = Registration.BLOCKS.register("lever_sconce",
            () -> new LeverSconceBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)
                    .noCollission().lightLevel(state -> 14).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> PEDESTAL = Registration.BLOCKS.register("pedestal",
            () -> new PedestalBlock(Properties.copy(Blocks.POLISHED_ANDESITE).noOcclusion()));
    // the same pedestal in polished blackstone, for the dark deep levels
    public static final RegistryObject<Block> BLACKSTONE_PEDESTAL = Registration.BLOCKS.register("blackstone_pedestal",
            () -> new PedestalBlock(Properties.copy(Blocks.POLISHED_BLACKSTONE).noOcclusion()));
    // One hidden door per wall stone Dungeons2 builds in - its motifs' walls, and the cracked and
    // mossy stone bricks its weathering turns them into - each copying its stone's properties.
    public static final Map<RegistryObject<Block>, Supplier<Block>> HIDDEN_DOORS = new LinkedHashMap<>();

    static {
        hiddenDoor("stone_bricks", () -> Blocks.STONE_BRICKS);
        hiddenDoor("mossy_stone_bricks", () -> Blocks.MOSSY_STONE_BRICKS);
        hiddenDoor("cracked_stone_bricks", () -> Blocks.CRACKED_STONE_BRICKS);
        hiddenDoor("bricks", () -> Blocks.BRICKS);
        hiddenDoor("deepslate_bricks", () -> Blocks.DEEPSLATE_BRICKS);
        hiddenDoor("mud_bricks", () -> Blocks.MUD_BRICKS);
    }

    /** Registers "<source>_hidden_door", singular like the capstones: stone_brick_hidden_door. */
    private static void hiddenDoor(String source, Supplier<Block> block) {
        String name = source.endsWith("bricks") ? source.substring(0, source.length() - 1) : source;
        HIDDEN_DOORS.put(Registration.BLOCKS.register(name + "_hidden_door",
                () -> new HiddenDoorBlock(Properties.copy(block.get()).noOcclusion().pushReaction(PushReaction.DESTROY))), block);
    }

    // Loose stone chips strewn on a floor, a carpet that thickens as more is laid on it: it needs
    // something under it.
    public static final RegistryObject<Block> RUBBLE_SCATTER = Registration.BLOCKS.register("rubble_scatter",
            () -> new RubbleScatterBlock(Properties.of().mapColor(MapColor.STONE).strength(0.5F).sound(SoundType.STONE)
                    .noOcclusion().pushReaction(PushReaction.DESTROY)));
    // the same, chips of broken red brick: its models are the rubble scatter's, retextured
    public static final RegistryObject<Block> BRICK_RUBBLE_SCATTER = Registration.BLOCKS.register("brick_rubble_scatter",
            () -> new RubbleScatterBlock(Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F).sound(SoundType.STONE)
                    .noOcclusion().pushReaction(PushReaction.DESTROY)));

    // Gargoyles: the Monster Manual's gargoyle mob, its own model baked in stone
    // (tools/entity_model.py). Stone's properties, the need for a pickaxe included.
    public static final RegistryObject<Block> PERCHED_GARGOYLE = Registration.BLOCKS.register("perched_gargoyle",
            () -> new StatueBlock(Properties.copy(Blocks.STONE).noOcclusion(), 2, 2, 14, 14, 15.5));
    public static final RegistryObject<Block> GARGOYLE_BUST = Registration.BLOCKS.register("gargoyle_bust",
            () -> new StatueBlock(Properties.copy(Blocks.STONE).noOcclusion(), 2, 4, 14, 12, 14.5));
    public static final RegistryObject<Block> GARGOYLE_STATUE = Registration.BLOCKS.register("gargoyle_statue",
            () -> new TallPropBlock(Properties.copy(Blocks.STONE).noOcclusion(),
                    Shapes.or(Block.box(1, 0, 1, 15, 3, 15), Block.box(3, 3, 3, 13, 16, 13)),
                    Block.box(2, 0, 2, 14, 15.75, 14)));
    // The same three carved in deepslate, for the deep levels: polished deepslate's properties.
    public static final RegistryObject<Block> PERCHED_DEEPSLATE_GARGOYLE = Registration.BLOCKS.register("perched_deepslate_gargoyle",
            () -> new StatueBlock(Properties.copy(Blocks.POLISHED_DEEPSLATE).noOcclusion(), 2, 2, 14, 14, 15.5));
    public static final RegistryObject<Block> DEEPSLATE_GARGOYLE_BUST = Registration.BLOCKS.register("deepslate_gargoyle_bust",
            () -> new StatueBlock(Properties.copy(Blocks.POLISHED_DEEPSLATE).noOcclusion(), 2, 4, 14, 12, 14.5));
    public static final RegistryObject<Block> DEEPSLATE_GARGOYLE_STATUE = Registration.BLOCKS.register("deepslate_gargoyle_statue",
            () -> new TallPropBlock(Properties.copy(Blocks.POLISHED_DEEPSLATE).noOcclusion(),
                    Shapes.or(Block.box(1, 0, 1, 15, 3, 15), Block.box(3, 3, 3, 13, 16, 13)),
                    Block.box(2, 0, 2, 14, 15.75, 14)));
    // A heap of loose bones, filled in stages. Breaks quickly by hand, like a pile of anything loose.
    public static final RegistryObject<Block> BONE_PILE = Registration.BLOCKS.register("bone_pile",
            () -> new BonePileBlock(Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.BONE_BLOCK)
                    .noOcclusion().pushReaction(PushReaction.DESTROY)));
    // The bone pile's heap of skulls: the same block, its stages the skulls' heights (6px each).
    public static final RegistryObject<Block> SKULL_PILE = Registration.BLOCKS.register("skull_pile",
            () -> new BonePileBlock(Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.BONE_BLOCK)
                    .noOcclusion().pushReaction(PushReaction.DESTROY),
                    new VoxelShape[]{Block.box(0, 0, 0, 16, 6, 16), Block.box(0, 0, 0, 16, 6, 16),
                            Block.box(0, 0, 0, 16, 11, 16), Block.box(0, 0, 0, 16, 16, 16)},
                    new VoxelShape[]{Block.box(0, 0, 0, 16, 3, 16), Block.box(0, 0, 0, 16, 3, 16),
                            Block.box(0, 0, 0, 16, 6, 16), Block.box(0, 0, 0, 16, 8, 16)}));
    // Large candles, burning as vanilla candles do (CandlePropBlock): a vanilla candle's
    // properties, with each one's own light.
    public static final RegistryObject<Block> LARGE_CANDLE = Registration.BLOCKS.register("large_candle",
            () -> new LargeCandleBlock(candleProperties().lightLevel(LargeCandleBlock.LIGHT_EMISSION)));
    public static final RegistryObject<Block> HUGE_CANDLE = Registration.BLOCKS.register("huge_candle",
            () -> new HugeCandleBlock(candleProperties().lightLevel(HugeCandleBlock.LIGHT_EMISSION)));
    public static final RegistryObject<Block> CANDLE_CLUSTER = Registration.BLOCKS.register("candle_cluster",
            () -> new CandleClusterBlock(candleProperties().lightLevel(CandleClusterBlock.LIGHT_EMISSION)));
    public static final RegistryObject<Block> SKULL_CANDLE = Registration.BLOCKS.register("skull_candle",
            () -> new SkullCandleBlock(candleProperties().sound(SoundType.BONE_BLOCK).lightLevel(SkullCandleBlock.LIGHT_EMISSION)));
    public static final RegistryObject<Block> BLACK_SKULL_CANDLE = Registration.BLOCKS.register("black_skull_candle",
            () -> new SkullCandleBlock(candleProperties().sound(SoundType.BONE_BLOCK).lightLevel(SkullCandleBlock.LIGHT_EMISSION)));
    // A brass floor candelabra, two blocks tall, with the chandeliers' strength and sound.
    public static final RegistryObject<Block> STANDING_CANDELABRA = Registration.BLOCKS.register("standing_candelabra",
            () -> new StandingCandelabraBlock(Properties.of().mapColor(MapColor.GOLD).strength(3.5F).sound(SoundType.LANTERN)
                    .lightLevel(HugeCandleBlock.LIGHT_EMISSION).noOcclusion().pushReaction(PushReaction.DESTROY)));
    // An iron wheel of candles hung from the ceiling. The dungeon lantern's strength and sound, but
    // like the sconces it needs no tool to take down.
    public static final RegistryObject<Block> CHANDELIER = Registration.BLOCKS.register("chandelier",
            () -> new ChandelierBlock(Properties.of().mapColor(MapColor.METAL).strength(3.5F).sound(SoundType.LANTERN)
                    .lightLevel(ChandelierBlock.LIGHT_EMISSION).noOcclusion().pushReaction(PushReaction.DESTROY)));
    // Skulls and femurs instead of iron, and as easy to take down.
    public static final RegistryObject<Block> BONE_CHANDELIER = Registration.BLOCKS.register("bone_chandelier",
            () -> new BoneChandelierBlock(Properties.of().mapColor(MapColor.SAND).strength(2.0F).sound(SoundType.BONE_BLOCK)
                    .lightLevel(ChandelierBlock.LIGHT_EMISSION).noOcclusion().pushReaction(PushReaction.DESTROY)));
    // A room's centrepiece: one block whose model overhangs its neighbours. The bone chandelier's
    // strength and sound.
    public static final RegistryObject<Block> MEDIUM_BONE_CHANDELIER = Registration.BLOCKS.register("medium_bone_chandelier",
            () -> new MediumBoneChandelierBlock(Properties.of().mapColor(MapColor.SAND).strength(2.0F).sound(SoundType.BONE_BLOCK)
                    .lightLevel(ChandelierBlock.LIGHT_EMISSION).noOcclusion().pushReaction(PushReaction.DESTROY)));
    // The iron chandelier at the medium bone chandelier's size, and the two-tier large ones, which a
    // renderer draws (LargeChandelierBlock). Each keeps its small one's strength and sound.
    public static final RegistryObject<Block> MEDIUM_CHANDELIER = Registration.BLOCKS.register("medium_chandelier",
            () -> new MediumChandelierBlock(Properties.of().mapColor(MapColor.METAL).strength(3.5F).sound(SoundType.LANTERN)
                    .lightLevel(ChandelierBlock.LIGHT_EMISSION).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Block> LARGE_CHANDELIER = Registration.BLOCKS.register("large_chandelier",
            () -> new LargeChandelierBlock(Properties.of().mapColor(MapColor.METAL).strength(3.5F).sound(SoundType.LANTERN)
                    .lightLevel(ChandelierBlock.LIGHT_EMISSION).noOcclusion().pushReaction(PushReaction.DESTROY),
                    LargeChandelierBlock.IRON_SHAPE, LargeChandelierBlock.IRON_WICKS));
    public static final RegistryObject<Block> LARGE_BONE_CHANDELIER = Registration.BLOCKS.register("large_bone_chandelier",
            () -> new LargeChandelierBlock(Properties.of().mapColor(MapColor.SAND).strength(2.0F).sound(SoundType.BONE_BLOCK)
                    .lightLevel(ChandelierBlock.LIGHT_EMISSION).noOcclusion().pushReaction(PushReaction.DESTROY),
                    LargeChandelierBlock.BONE_SHAPE, LargeChandelierBlock.BONE_WICKS));
    // Leaded stained glass that stacks into a lancet window, and a broken one for a ruined church.
    // A glass pane's strength and sound; textures from tools/gen_stained_glass_window_textures.py
    public static final RegistryObject<Block> STAINED_GLASS_WINDOW = Registration.BLOCKS.register("stained_glass_window",
            () -> new StainedGlassWindowBlock(Properties.copy(Blocks.GLASS_PANE)));
    public static final RegistryObject<Block> BROKEN_STAINED_GLASS_WINDOW = Registration.BLOCKS.register("broken_stained_glass_window",
            () -> new StainedGlassWindowBlock(Properties.copy(Blocks.GLASS_PANE)));
    // A dark iron floor grate over a pit of soul fire, giving off soul mist; the grate's strength.
    // Put out and relit like a campfire (SoulVentBlock).
    public static final RegistryObject<Block> SOUL_VENT = Registration.BLOCKS.register("soul_vent",
            () -> new SoulVentBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F).noOcclusion()
                    .lightLevel(SoulVentBlock.LIGHT_EMISSION)));
    // Dark iron plate that a giant chain is fixed to, centre to centre with another anchor; drawn
    // by ChainRenderer, not a block entity renderer. The grate's strength.
    public static final RegistryObject<Block> CHAIN_ANCHOR = Registration.BLOCKS.register("chain_anchor",
            () -> new ChainAnchorBlock(Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)
                    .sound(SoundType.CHAIN).requiresCorrectToolForDrops()));
    // Chain fixtures, hung as blocks under a vanilla chain or from a ceiling, as a lantern hangs. On
    // a swinging chain they are its fixture instead (SwingingChainBlock#use), drawn from the same
    // models. The chandelier's strength and leniency. Each shape is its model's: a thin chain or
    // eye above, the fixture's bulk below.
    public static final RegistryObject<Block> MANACLES = Registration.BLOCKS.register("manacles",
            () -> new HangingFixtureBlock(fixtureProperties(SoundType.CHAIN),
                    Shapes.or(Block.box(6, 7, 6, 10, 16, 10), Block.box(0, 0, 5.5, 14.5, 7.5, 10.5))));
    public static final RegistryObject<Block> MEAT_HOOK = Registration.BLOCKS.register("meat_hook",
            () -> new HangingFixtureBlock(fixtureProperties(SoundType.CHAIN),
                    Shapes.or(Block.box(6.5, 7.5, 6.5, 9.5, 16, 9.5), Block.box(5.5, 2, 5.5, 10.5, 7.5, 10.5))));
    public static final RegistryObject<Block> CENSER = Registration.BLOCKS.register("censer",
            () -> new CenserBlock(fixtureProperties(SoundType.LANTERN).lightLevel(CenserBlock.LIGHT_EMISSION),
                    Shapes.or(Block.box(7, 10, 7, 9, 16, 9), Block.box(5, 1.5, 5, 11, 10, 11))));
    // An open iron basket of burning logs, on the brazier's FIRE states and light levels
    public static final RegistryObject<Block> FIRE_BASKET = Registration.BLOCKS.register("fire_basket",
            () -> new FireBasketBlock(fixtureProperties(SoundType.LANTERN).lightLevel(FireBasketBlock.LIGHT_EMISSION)));
    // Duckboards: a plank walkway over mud or water, in three woods; planks' properties
    public static final List<RegistryObject<Block>> DUCKBOARDS = new ArrayList<>();
    public static final RegistryObject<Block> OAK_DUCKBOARDS = duckboards("oak", Blocks.OAK_PLANKS);
    public static final RegistryObject<Block> SPRUCE_DUCKBOARDS = duckboards("spruce", Blocks.SPRUCE_PLANKS);
    public static final RegistryObject<Block> DARK_OAK_DUCKBOARDS = duckboards("dark_oak", Blocks.DARK_OAK_PLANKS);

    private static RegistryObject<Block> duckboards(String wood, Block planks) {
        RegistryObject<Block> block = Registration.BLOCKS.register(wood + "_duckboards",
                () -> new DuckboardBlock(Properties.copy(planks).noOcclusion()));
        DUCKBOARDS.add(block);
        return block;
    }

    // Stone benches to sit on, dressed like the large bricks of their stone; benches side by side join
    // into one long bench. Each takes its brick block's strength and sound.
    public static final List<RegistryObject<Block>> BENCHES = new ArrayList<>();
    public static final RegistryObject<Block> STONE_BENCH = bench("stone", () -> Blocks.STONE_BRICKS);
    public static final RegistryObject<Block> DEEPSLATE_BENCH = bench("deepslate", () -> Blocks.DEEPSLATE_BRICKS);
    public static final RegistryObject<Block> OSSUARY_BENCH = bench("ossuary", () -> OSSUARY_BRICKS.get());
    public static final RegistryObject<Block> BRICK_BENCH = bench("brick", () -> Blocks.BRICKS);
    public static final RegistryObject<Block> MUD_BRICK_BENCH = bench("mud_brick", () -> Blocks.MUD_BRICKS);

    private static RegistryObject<Block> bench(String stone, Supplier<Block> bricks) {
        RegistryObject<Block> block = stone(stone + "_bench",
                () -> new StoneBenchBlock(Properties.copy(bricks.get()).noOcclusion()));
        BENCHES.add(block);
        return block;
    }

    // A carved stone slab door, two blocks tall, that grinds sideways into the wall to open; drawn by
    // TombDoorRenderer. Smooth stone's properties.
    public static final RegistryObject<Block> TOMB_DOOR = Registration.BLOCKS.register("tomb_door",
            () -> new TombDoorBlock(Properties.copy(Blocks.SMOOTH_STONE).noOcclusion().pushReaction(PushReaction.BLOCK)));
    // A terracotta oil lamp on a bail and chain; a clay pot's sound, the fixtures' strength
    public static final RegistryObject<Block> HANGING_OIL_LAMP = Registration.BLOCKS.register("hanging_oil_lamp",
            () -> new HangingOilLampBlock(fixtureProperties(SoundType.DECORATED_POT).lightLevel(HangingOilLampBlock.LIGHT_EMISSION)));

    // A cauldron of coloured brew at a boil. Vanilla cauldron's properties exactly, so it needs a
    // pickaxe to drop, as a cauldron does (tagged by hand in ModBlockTagGenerator).
    public static final RegistryObject<Block> BUBBLING_CAULDRON = Registration.BLOCKS.register("bubbling_cauldron",
            () -> new BubblingCauldronBlock(Properties.copy(Blocks.CAULDRON)));

    private static Properties fixtureProperties(SoundType sound) {
        return Properties.of().mapColor(MapColor.METAL).strength(3.5F).sound(sound).noOcclusion()
                .pushReaction(PushReaction.DESTROY);
    }

    /** A vanilla candle's: wax, gone at a touch, broken rather than pushed by a piston. */
    private static Properties candleProperties() {
        return Properties.of().mapColor(MapColor.SAND).strength(0.1F).sound(SoundType.CANDLE).noOcclusion()
                .pushReaction(PushReaction.DESTROY);
    }

    // bones & bodies
    // copy(STONE) alone left canOcclude=true, which is wrong for a 6px-tall sprawl: it culled the
    // neighbouring faces, shaded the bones as if they filled the cell, and hid the water of a
    // waterlogged skeleton entirely. noOcclusion() is what makes the waterlogging visible.
    public static final RegistryObject<Block> SKELETON = Registration.BLOCKS.register("skeleton",
            () -> new SkeletonBlock(Block.Properties.copy(Blocks.STONE).noOcclusion().sound(SoundType.BONE_BLOCK)));
    
    // Capstones: the pyramid point in a stone, to cap a pillar, a tower or a gatepost. One for
    // every overworld bricks block (chiseled ones excepted - their carving would be sliced
    // diagonally across the facets - and the two-block large bricks), plus polished blackstone,
    // polished andesite and the sandstones. Nether, end, prismarine and quartz bricks were
    // deliberately left out. Declared last so every mod source block is registered before them. Each
    // takes its source's properties, and datagen reads its texture off the source's id.
    public static final Map<RegistryObject<Block>, Supplier<Block>> CAPSTONES = new LinkedHashMap<>();

    static {
        capstone("bricks", () -> Blocks.BRICKS);
        capstone("stone_bricks", () -> Blocks.STONE_BRICKS);
        capstone("mossy_stone_bricks", () -> Blocks.MOSSY_STONE_BRICKS);
        capstone("cracked_stone_bricks", () -> Blocks.CRACKED_STONE_BRICKS);
        capstone("deepslate_bricks", () -> Blocks.DEEPSLATE_BRICKS);
        capstone("cracked_deepslate_bricks", () -> Blocks.CRACKED_DEEPSLATE_BRICKS);
        capstone("polished_blackstone_bricks", () -> Blocks.POLISHED_BLACKSTONE_BRICKS);
        capstone("cracked_polished_blackstone_bricks", () -> Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
        capstone("mud_bricks", () -> Blocks.MUD_BRICKS);
        capstone("polished_blackstone", () -> Blocks.POLISHED_BLACKSTONE);
        capstone("polished_andesite", () -> Blocks.POLISHED_ANDESITE);
        capstone("sandstone", () -> Blocks.SANDSTONE);
        capstone("cut_sandstone", () -> Blocks.CUT_SANDSTONE);
        capstone("smooth_sandstone", () -> Blocks.SMOOTH_SANDSTONE);
        capstone("red_sandstone", () -> Blocks.RED_SANDSTONE);
        capstone("cut_red_sandstone", () -> Blocks.CUT_RED_SANDSTONE);
        capstone("smooth_red_sandstone", () -> Blocks.SMOOTH_RED_SANDSTONE);
        for (RegistryObject<Block> source : List.of(SQUARE_STONE_BRICK, MOSSY_SQUARE_STONE_BRICK,
                SQUARE_MUD_BRICK, MOSSY_SQUARE_MUD_BRICK, SQUARE_DEEPSLATE_BRICK, MOSSY_SQUARE_DEEPSLATE_BRICK,
                MOSSY_DEEPSLATE_BRICKS, POLISHED_ANDESITE_BRICKS, MOSSY_POLISHED_ANDESITE_BRICKS, MOSSY_BRICKS,
                LARGE_BRICKS, MOSSY_LARGE_BRICKS, SQUARE_BRICK, MOSSY_SQUARE_BRICK, COBBLESTONE_BRICK,
                MOSSY_COBBLESTONE_BRICK, GRAVEL_BRICK)) {
            capstone(source.getId().getPath(), source);
        }
    }

    /** Registers "<source>_capstone", singular like vanilla's stairs: stone_bricks -> stone_brick_capstone. */
    private static void capstone(String source, Supplier<Block> block) {
        String name = source.endsWith("bricks") ? source.substring(0, source.length() - 1) : source;
        CAPSTONES.put(Registration.BLOCKS.register(name + "_capstone",
                () -> new PyramidBlock(Properties.copy(block.get()))), block);
    }

    // Tapestries: woven scenes hung on a rod, 4 wide and 3 tall, each pristine and worn (textures:
    // tools/gen_tapestry_textures.py). Cloth: wool's strength and sound, no tool, it burns.
    public static final List<RegistryObject<Block>> TAPESTRIES = new ArrayList<>();
    public static final RegistryObject<Block> DRAGON_TAPESTRY = tapestry("dragon_tapestry");
    public static final RegistryObject<Block> WORN_DRAGON_TAPESTRY = tapestry("worn_dragon_tapestry");
    public static final RegistryObject<Block> HUNT_TAPESTRY = tapestry("hunt_tapestry");
    public static final RegistryObject<Block> WORN_HUNT_TAPESTRY = tapestry("worn_hunt_tapestry");
    public static final RegistryObject<Block> NECROMANCER_TAPESTRY = tapestry("necromancer_tapestry");
    public static final RegistryObject<Block> WORN_NECROMANCER_TAPESTRY = tapestry("worn_necromancer_tapestry");
    public static final RegistryObject<Block> SUMMONING_TAPESTRY = tapestry("summoning_tapestry");
    public static final RegistryObject<Block> WORN_SUMMONING_TAPESTRY = tapestry("worn_summoning_tapestry");
    // and three wide, for a narrower wall
    public static final RegistryObject<Block> CELESTIAL_TAPESTRY = squareTapestry("celestial_tapestry");
    public static final RegistryObject<Block> WORN_CELESTIAL_TAPESTRY = squareTapestry("worn_celestial_tapestry");
    public static final RegistryObject<Block> TREE_OF_LIFE_TAPESTRY = squareTapestry("tree_of_life_tapestry");
    public static final RegistryObject<Block> WORN_TREE_OF_LIFE_TAPESTRY = squareTapestry("worn_tree_of_life_tapestry");
    public static final RegistryObject<Block> SHADOW_KING_TAPESTRY = squareTapestry("shadow_king_tapestry");
    public static final RegistryObject<Block> WORN_SHADOW_KING_TAPESTRY = squareTapestry("worn_shadow_king_tapestry");

    // Frescoes: scenes painted on plaster flush with a wall, 4 wide and 3 tall, fresh and faded
    // (textures: tools/gen_fresco_textures.py). Placed and dropped as the tapestries are. Plaster:
    // calcite's sound, soft, drops to anything (a pickaxe only takes it down faster).
    public static final List<RegistryObject<Block>> FRESCOES = new ArrayList<>();
    public static final RegistryObject<Block> PEACOCK_FRESCO = fresco("peacock_fresco");
    public static final RegistryObject<Block> FADED_PEACOCK_FRESCO = fresco("faded_peacock_fresco");
    public static final RegistryObject<Block> LICH_FRESCO = fresco("lich_fresco");
    public static final RegistryObject<Block> FADED_LICH_FRESCO = fresco("faded_lich_fresco");
    public static final RegistryObject<Block> MUMMY_FRESCO = fresco("mummy_fresco");
    public static final RegistryObject<Block> FADED_MUMMY_FRESCO = fresco("faded_mummy_fresco");
    public static final RegistryObject<Block> DEMON_FRESCO = fresco("demon_fresco");
    public static final RegistryObject<Block> FADED_DEMON_FRESCO = fresco("faded_demon_fresco");

    private static RegistryObject<Block> fresco(String name) {
        RegistryObject<Block> block = Registration.BLOCKS.register(name,
                () -> new FrescoBlock(Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.8F).sound(SoundType.CALCITE)
                        .noCollission().noOcclusion().pushReaction(PushReaction.DESTROY)));
        FRESCOES.add(block);
        return block;
    }

    private static RegistryObject<Block> tapestry(String name) {
        return tapestry(name, () -> new TapestryBlock(tapestryProperties()));
    }

    private static RegistryObject<Block> squareTapestry(String name) {
        return tapestry(name, () -> new SquareTapestryBlock(tapestryProperties()));
    }

    private static RegistryObject<Block> tapestry(String name, Supplier<Block> tapestry) {
        RegistryObject<Block> block = Registration.BLOCKS.register(name, tapestry);
        TAPESTRIES.add(block);
        return block;
    }

    private static Properties tapestryProperties() {
        return Properties.of().mapColor(MapColor.COLOR_BLUE).strength(0.8F).sound(SoundType.WOOL)
                .noCollission().noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY);
    }

    // Crumbling floors: a stone with faint cracks that gives way when stepped on, spreading through
    // every crumbling block touching it. The stones Dungeons2 floors with (textures:
    // tools/gen_crumbling_floor_textures.py). Each copies its stone's properties; datagen reads the
    // texture off the id. Adding one is a line here and a row in the generator.
    public static final Map<RegistryObject<Block>, Supplier<Block>> CRUMBLING_FLOORS = new LinkedHashMap<>();

    static {
        crumblingFloor("stone_bricks", () -> Blocks.STONE_BRICKS);
        crumblingFloor("mossy_stone_bricks", () -> Blocks.MOSSY_STONE_BRICKS);
        crumblingFloor("cracked_stone_bricks", () -> Blocks.CRACKED_STONE_BRICKS);
        crumblingFloor("cobblestone", () -> Blocks.COBBLESTONE);
        crumblingFloor("mossy_cobblestone", () -> Blocks.MOSSY_COBBLESTONE);
        crumblingFloor("polished_andesite", () -> Blocks.POLISHED_ANDESITE);
        crumblingFloor("deepslate_bricks", () -> Blocks.DEEPSLATE_BRICKS);
        crumblingFloor("deepslate_tiles", () -> Blocks.DEEPSLATE_TILES);
        crumblingFloor("mud_bricks", () -> Blocks.MUD_BRICKS);
    }

    /** Registers "crumbling_<source>": crumbling_stone_bricks, as vanilla says cracked_stone_bricks. */
    private static void crumblingFloor(String source, Supplier<Block> block) {
        CRUMBLING_FLOORS.put(Registration.BLOCKS.register("crumbling_" + source,
                () -> new CrumblingFloorBlock(Properties.copy(block.get()))), block);
    }

    // Catacomb niches: a burial recess in a wall, with a skull and bones in it. A curated handful of
    // crypt stones rather than every material - tuff because the Roman catacombs are cut in it,
    // sandstone for desert tombs. Adding one is a line here. Each copies its source's properties,
    // and datagen reads the stone texture off the source's id, as for the capstones.
    public static final Map<RegistryObject<Block>, Supplier<Block>> CATACOMB_NICHES = new LinkedHashMap<>();

    /**
     * A wall shelf, the large brick pair that textures it, and what it is made from: a stone it is
     * cut from, or for a mossy one, the plain shelf it is grown from.
     *
     * @author Mark Gottschling on 11/01/2026
     */
    public record Shelf(RegistryObject<Block> block, RegistryObject<Block> left, RegistryObject<Block> right,
                        Supplier<Block> source) {}

    public static final List<Shelf> SHELVES = new ArrayList<>();

    static {
        RegistryObject<Block> stoneShelf = shelf("stone_brick_shelf", LEFT_LARGE_STONE_BRICK, RIGHT_LARGE_STONE_BRICK, () -> Blocks.STONE_BRICKS);
        shelf("mossy_stone_brick_shelf", MOSSY_LEFT_LARGE_STONE_BRICK, MOSSY_RIGHT_LARGE_STONE_BRICK, stoneShelf);
        RegistryObject<Block> mudShelf = shelf("mud_brick_shelf", LEFT_LARGE_MUD_BRICK, RIGHT_LARGE_MUD_BRICK, () -> Blocks.MUD_BRICKS);
        shelf("mossy_mud_brick_shelf", MOSSY_LEFT_LARGE_MUD_BRICK, MOSSY_RIGHT_LARGE_MUD_BRICK, mudShelf);
        RegistryObject<Block> deepslateShelf = shelf("deepslate_brick_shelf", LEFT_LARGE_DEEPSLATE_BRICK, RIGHT_LARGE_DEEPSLATE_BRICK, () -> Blocks.DEEPSLATE_BRICKS);
        shelf("mossy_deepslate_brick_shelf", MOSSY_LEFT_LARGE_DEEPSLATE_BRICK, MOSSY_RIGHT_LARGE_DEEPSLATE_BRICK, deepslateShelf);
        shelf("ossuary_brick_shelf", LEFT_LARGE_OSSUARY_BRICK, RIGHT_LARGE_OSSUARY_BRICK, OSSUARY_BRICKS);
        RegistryObject<Block> brickShelf = shelf("brick_shelf", LEFT_LARGE_BRICK, RIGHT_LARGE_BRICK, () -> Blocks.BRICKS);
        shelf("mossy_brick_shelf", MOSSY_LEFT_LARGE_BRICK, MOSSY_RIGHT_LARGE_BRICK, brickShelf);
    }

    private static RegistryObject<Block> shelf(String id, RegistryObject<Block> left, RegistryObject<Block> right, Supplier<Block> source) {
        RegistryObject<Block> block = stone(id, () -> new ShelfBlock(Properties.copy(left.get()).noOcclusion()));
        SHELVES.add(new Shelf(block, left, right, source));
        return block;
    }

    static {
        catacombNiche("stone_bricks", () -> Blocks.STONE_BRICKS);
        catacombNiche("mossy_stone_bricks", () -> Blocks.MOSSY_STONE_BRICKS);
        catacombNiche("cracked_stone_bricks", () -> Blocks.CRACKED_STONE_BRICKS);
        catacombNiche("deepslate_bricks", () -> Blocks.DEEPSLATE_BRICKS);
        catacombNiche("cracked_deepslate_bricks", () -> Blocks.CRACKED_DEEPSLATE_BRICKS);
        catacombNiche("tuff", () -> Blocks.TUFF);
        catacombNiche("sandstone", () -> Blocks.SANDSTONE);
        catacombNiche("ossuary_bricks", () -> OSSUARY_BRICKS.get());
        catacombNiche("hewn_tufa", () -> HEWN_TUFA.get());
        catacombNiche("bricks", () -> Blocks.BRICKS);
        catacombNiche("mossy_bricks", () -> MOSSY_BRICKS.get());
        catacombNiche("cracked_bricks", () -> CRACKED_BRICKS.get());
        catacombNiche("large_bricks", () -> LARGE_BRICKS.get());
    }

    /** Registers "<source>_catacomb_niche", singular like the capstones: stone_brick_catacomb_niche. */
    private static void catacombNiche(String source, Supplier<Block> block) {
        String name = source.endsWith("bricks") ? source.substring(0, source.length() - 1) : source;
        CATACOMB_NICHES.put(Registration.BLOCKS.register(name + "_catacomb_niche",
                () -> new CatacombNicheBlock(Properties.copy(block.get()).lightLevel(CatacombNicheBlock::lightOf))), block);
    }

    // ------------------------------------------------------------------
    // Decorative block-types (DecorType) in their materials (ModMaterials).
    // Add a material   -> one entry in ModMaterials.STONE.
    // Add a block-type -> one DecorType value (and a datagen case for it).
    // Every block made here is recorded in DECOR, which datagen iterates.
    // ------------------------------------------------------------------

    public static final List<DecorType.DecorBlock> DECOR = new ArrayList<>();

    private static void decor(ModMaterials.Material material, DecorType type, Block propsFrom) {
        DECOR.add(new DecorType.DecorBlock(material, type, Registration.BLOCKS.register(type.id(material),
                () -> type.create(Properties.copy(propsFrom)))));
    }

    static {
        for (ModMaterials.Material m : ModMaterials.STONE) {
            for (DecorType type : DecorType.STONE_TYPES) {
                decor(m, type, m.base());
            }
        }
    }

    /**
     * The block-types only some materials have. Called by Registration after every block above,
     * which fixes their place in the registration (and creative tab) order.
     */
    public static void registerTrimDecor() {
        ModMaterials.BARRED_WINDOWS.forEach(name -> decor(ModMaterials.get(name), DecorType.BARRED_WINDOW, ModMaterials.get(name).base()));
        ModMaterials.BARRED_WINDOWS.forEach(name -> decor(ModMaterials.get(name), DecorType.BARRED_WINDOW_FACADE, ModMaterials.get(name).base()));
        ModMaterials.LEDGES.forEach(name -> decor(ModMaterials.get(name), DecorType.LEDGE,
                ModMaterials.LEDGE_PROPS.getOrDefault(name, ModMaterials.get(name).base())));
        ModMaterials.CORBELS.forEach(name -> decor(ModMaterials.get(name), DecorType.CORBEL, ModMaterials.get(name).base()));
    }

    /** The decorative block of this type in this material. */
    public static RegistryObject<Block> decor(String material, DecorType type) {
        return DECOR.stream().filter(d -> d.type() == type && d.material().name().equals(material))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("no " + type + " in " + material)).block();
    }

    private static Properties tortureWood() {
        return Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5F, 3.0F).sound(SoundType.WOOD)
                .ignitedByLava().noOcclusion();
    }

    public static void register() {
        Registration.registerBlocks();
    }

}

