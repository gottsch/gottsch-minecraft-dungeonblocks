package mod.gottsch.forge.dungeonblocks.datagen;

import mod.gottsch.forge.dungeonblocks.core.state.properties.BenchPart;
import mod.gottsch.forge.dungeonblocks.core.block.*;
import mod.gottsch.forge.dungeonblocks.DungeonBlocks;
import mod.gottsch.forge.dungeonblocks.core.setup.Registration;
import mod.gottsch.forge.dungeonblocks.core.state.properties.DoorSegment;
import mod.gottsch.forge.dungeonblocks.core.state.properties.FacadeShape;
import mod.gottsch.forge.gottschcore.block.FacingHalfBlock;
import mod.gottsch.forge.gottschcore.block.IFacingBlock;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.client.model.generators.*;
import net.minecraftforge.client.model.generators.loaders.ObjModelBuilder;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ModBlockStateProvider extends BlockStateProvider {
    private static EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class);
    private static EnumProperty<Direction> BASE = EnumProperty.create("base", Direction.class);
    private static final int DEFAULT_ANGLE_OFFSET = 180;

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, DungeonBlocks.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // every decorative block, by its type, textured by its material
        ModBlocks.DECOR.forEach(this::decorBlock);
        // the square bricks' facades are registered by hand, outside DECOR
        facadeBlock(ModBlocks.SQUARE_STONE_BRICK_FACADE_BLOCK, "facade", modLoc("block/square_stone_brick"));
        facadeBlock(ModBlocks.SQUARE_MUD_BRICK_FACADE_BLOCK, "facade", modLoc("block/square_mud_brick"));
        facadeBlock(ModBlocks.SQUARE_DEEPSLATE_BRICK_FACADE_BLOCK, "facade", modLoc("block/square_deepslate_brick"));
        facadeBlock(ModBlocks.MOSSY_SQUARE_DEEPSLATE_BRICK_FACADE_BLOCK, "facade", modLoc("block/mossy_square_deepslate_brick"));
        facadeBlock(ModBlocks.SQUARE_STONE_BRICK_QUARTER_FACADE_BLOCK, "quarter_facade", modLoc("block/square_stone_brick"));
        facadeBlock(ModBlocks.SQUARE_MUD_BRICK_QUARTER_FACADE_BLOCK, "quarter_facade", modLoc("block/square_mud_brick"));
        facadeBlock(ModBlocks.SQUARE_DEEPSLATE_BRICK_QUARTER_FACADE_BLOCK, "quarter_facade", modLoc("block/square_deepslate_brick"));
        facadeBlock(ModBlocks.MOSSY_SQUARE_STONE_BRICK_FACADE_BLOCK, "facade", modLoc("block/mossy_square_stone_brick"));
        facadeBlock(ModBlocks.MOSSY_SQUARE_STONE_BRICK_QUARTER_FACADE_BLOCK, "quarter_facade", modLoc("block/mossy_square_stone_brick"));
        facadeBlock(ModBlocks.MOSSY_SQUARE_MUD_BRICK_FACADE_BLOCK, "facade", modLoc("block/mossy_square_mud_brick"));
        facadeBlock(ModBlocks.MOSSY_SQUARE_MUD_BRICK_QUARTER_FACADE_BLOCK, "quarter_facade", modLoc("block/mossy_square_mud_brick"));
        facadeBlock(ModBlocks.MOSSY_SQUARE_DEEPSLATE_BRICK_QUARTER_FACADE_BLOCK, "quarter_facade", modLoc("block/mossy_square_deepslate_brick"));
        facadeBlock(ModBlocks.SQUARE_BRICK_FACADE_BLOCK, "facade", modLoc("block/square_brick"));
        facadeBlock(ModBlocks.SQUARE_BRICK_QUARTER_FACADE_BLOCK, "quarter_facade", modLoc("block/square_brick"));
        facadeBlock(ModBlocks.MOSSY_SQUARE_BRICK_FACADE_BLOCK, "facade", modLoc("block/mossy_square_brick"));
        facadeBlock(ModBlocks.MOSSY_SQUARE_BRICK_QUARTER_FACADE_BLOCK, "quarter_facade", modLoc("block/mossy_square_brick"));

        // dark iron and copper families: every age of a shape is the same model, textured by its age.
        // A waxed block looks no different, so it uses its unwaxed twin's models (modelName)
        ModBlocks.DARK_IRON_HEAVY_TRAPDOORS.forEach((age, b) -> heavyTrapDoorBlock(b, darkIronTexture(age), true));
        ModBlocks.COPPER_HEAVY_TRAPDOORS.forEach((age, b) -> heavyTrapDoorBlock(b, copperTexture(age), true));

        ModBlocks.COPPER_GRATES.forEach((age, b) -> simpleSingleTexture(b, modLoc("block/template_cube_cutout"),
                modLoc("block/" + CopperFamily.id(age, "copper_grate"))));

        ModBlocks.DARK_IRON_GRATES.forEach((age, b) -> heavyGrateBlock(b, darkIronTexture(age)));
        ModBlocks.COPPER_HEAVY_GRATES.forEach((age, b) -> heavyGrateBlock(b, copperTexture(age)));

        ModBlocks.COPPER_VALVE_WHEELS.forEach((age, b) -> valveWheelBlock(b, copperTexture(age)));

        plateBracketBlock(ModBlocks.IRON_PLATE_BRACKET, modLoc("block/iron_plate"));
        plateBracketBlock(ModBlocks.DARK_IRON_PLATE_BRACKET, modLoc("block/dark_iron"));
        ModBlocks.COPPER_PLATE_BRACKETS.forEach((age, b) -> plateBracketBlock(b, copperTexture(age)));

        anglePlateBracketBlock(ModBlocks.IRON_ANGLE_PLATE_BRACKET, modLoc("block/iron_plate"));
        anglePlateBracketBlock(ModBlocks.DARK_IRON_ANGLE_PLATE_BRACKET, modLoc("block/dark_iron"));
        ModBlocks.COPPER_ANGLE_PLATE_BRACKETS.forEach((age, b) -> anglePlateBracketBlock(b, copperTexture(age)));

        cornerPlateBracketBlock(ModBlocks.IRON_CORNER_PLATE_BRACKET, modLoc("block/iron_plate"));
        cornerPlateBracketBlock(ModBlocks.DARK_IRON_CORNER_PLATE_BRACKET, modLoc("block/dark_iron"));
        ModBlocks.COPPER_CORNER_PLATE_BRACKETS.forEach((age, b) -> cornerPlateBracketBlock(b, copperTexture(age)));

        wallRingBlock(ModBlocks.WALL_RING);
        hayPatchBlock(ModBlocks.HAY_PATCH);
        hayPatchBlock(ModBlocks.DIRTY_HAY_PATCH, modLoc("block/dirty_hay"));

        sewerBlock(ModBlocks.WEATHERED_COPPER_SEWER, modLoc("block/weathered_copper_pipe"), mcLoc("block/weathered_copper"));
        sewerBlock(ModBlocks.TERRACOTTA_SEWER, mcLoc("block/terracotta"), mcLoc("block/terracotta"));

        // pattern
        greekBlock(ModBlocks.STONE_GREEK_BLOCK, modLoc("block/stone_greek_block"));
        greekBlock(ModBlocks.ANDESITE_GREEK_BLOCK, modLoc("block/andesite_greek_block"));
        greekBlock(ModBlocks.POLISHED_BASALT_GREEK_BLOCK, modLoc("block/polished_basalt_greek_block"));
        axisBlock((RotatedPillarBlock) ModBlocks.MOSSY_POLISHED_BASALT.get(),
                modLoc("block/mossy_polished_basalt_side"), modLoc("block/mossy_polished_basalt_top"));

        // roots (weeping-vines style hanging plants): cross model, cutout render
        simpleBlock(ModBlocks.ROOTS.get(), models().cross("roots_head", modLoc("block/roots_head")).renderType("minecraft:cutout"));
        simpleBlock(ModBlocks.ROOTS_BODY.get(), models().cross("roots_body", modLoc("block/roots_body")).renderType("minecraft:cutout"));

        // copper doors (waxed variants reuse the un-waxed door textures)
        ModBlocks.COPPER_DOORS.forEach((age, b) -> copperDoor(b, CopperFamily.id(age, "copper_door")));
        edgedDoor(ModBlocks.IRON_BARS_DOOR, "iron_bars_door");
        edgedDoor(ModBlocks.BONE_LATTICE_GATE, "bone_lattice_gate");
        ModBlocks.DARK_IRON_BARS_DOORS.forEach((age, b) -> edgedDoor(b, age.id("dark_iron_bars_door")));
        ModBlocks.DARK_IRON_BARS.forEach((age, b) -> ironBars(b));
        // the Blockbench model faces north, against a south wall, as vanilla's ladder does
        getVariantBuilder(ModBlocks.DARK_IRON_LADDER.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc("block/dark_iron_ladder")))
                .rotationY(yaw(state.getValue(LadderBlock.FACING))).build(), LadderBlock.WATERLOGGED);
        ModBlocks.SHARPENED_LOGS.forEach(this::sharpenedLog);
        ModBlocks.CAPSTONES.forEach((block, source) -> capstone(block, source.get()));
        directionalBlock(ModBlocks.IRON_SPIKES.get(), objModel("iron_spikes", "spikes",
                mcLoc("block/iron_block"), mcLoc("block/iron_block")));
        directionalBlock(ModBlocks.DARK_IRON_SPIKES.get(), objModel("dark_iron_spikes", "spikes",
                modLoc("block/dark_iron"), modLoc("block/dark_iron")));
        // the cheval-de-frise OBJ's beam runs along x; axis z is the same model turned a quarter.
        // Bark on the beam and stakes, the log's end grain on the beam's ends, stripped wood tips.
        ModBlocks.CHEVALS_DE_FRISE.forEach(block -> {
            String name = block.getId().getPath();
            String log = DataGenMaps.logOf(DataGenMaps.woodOf(name, "cheval_de_frise"));
            ModelFile cheval = objModel(name, "cheval_de_frise",
                    mcLoc("block/" + log), mcLoc("block/" + log + "_top"), mcLoc("block/stripped_" + log));
            getVariantBuilder(block.get()).forAllStates(state ->
                    ConfiguredModel.builder().modelFile(cheval)
                            .rotationY(state.getValue(ChevalDeFriseBlock.AXIS) == Direction.Axis.Z ? 90 : 0).build());
        });
        // portcullis: the lattice spans along x in the OBJ, so axis z is a quarter turn; the bottom
        // row swaps in the model with spiked tips
        ModelFile portcullis = objModel("portcullis", "portcullis", modLoc("block/dark_iron"));
        ModelFile portcullisBottom = objModel("portcullis_bottom", "portcullis_bottom", modLoc("block/dark_iron"));
        getVariantBuilder(ModBlocks.PORTCULLIS.get()).forAllStates(state ->
                ConfiguredModel.builder()
                        .modelFile(state.getValue(PortcullisBlock.BOTTOM) ? portcullisBottom : portcullis)
                        .rotationY(state.getValue(PortcullisBlock.AXIS) == Direction.Axis.Z ? 90 : 0).build());
        ModelFile winch = objModel("portcullis_winch", "portcullis_winch", modLoc("block/dark_iron"),
                mcLoc("block/stripped_spruce_log"), mcLoc("block/stripped_spruce_log_top"), modLoc("block/dark_iron"));
        getVariantBuilder(ModBlocks.PORTCULLIS_WINCH.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(winch)
                        .rotationY(state.getValue(PortcullisWinchBlock.AXIS) == Direction.Axis.Z ? 90 : 0).build());
        furniture();
        // the bracket OBJ is authored facing north; horizontalBlock turns it like any facing block
        ModBlocks.WALKWAY_BRACKETS.forEach(block -> {
            String name = block.getId().getPath();
            String log = DataGenMaps.logOf(DataGenMaps.woodOf(name, "walkway_bracket"));
            horizontalBlock(block.get(), objModel(name, "walkway_bracket",
                    mcLoc("block/stripped_" + log), mcLoc("block/stripped_" + log + "_top")));
        });

        // copper trapdoors (waxed variants reuse the un-waxed trapdoor textures)
        ModBlocks.COPPER_TRAPDOORS.forEach((age, b) -> copperTrapDoor(b, CopperFamily.id(age, "copper_trapdoor")));

        // dungeon doors: vanilla's door textures. The tall dark oak doors use the mod's own dark oak
        // dungeon door textures. A tall door's middle repeats its top texture where that tiles (spruce's
        // plain boards, dark oak's panels); mangrove and crimson have their own middle, and a top and
        // bottom with the handle moved wholly onto the bottom segment (tools/gen_tall_door_middle_textures.py)
        ModBlocks.DUNGEON_DOORS.forEach(door -> {
            ResourceLocation bottom = mcLoc("block/" + door.wood() + "_door_bottom");
            ResourceLocation top = mcLoc("block/" + door.wood() + "_door_top");
            if (door.height() == 2) {
                dungeonDoorBlock((DoorBlock) door.block().get(), door.wood() + "_dungeon_door", bottom, top);
                return;
            }
            // the 3- and 4-high doors of a wood share one set of models. Where their textures are the
            // 2-high door's (spruce), the bottom and top are its models too
            String tall = door.wood() + "_tall_dungeon_door";
            String ends = tall;
            ResourceLocation middle = top;
            switch (door.wood()) {
                case "dark_oak" -> {
                    top = middle = modLoc("block/dungeon_dark_oak_door_top");
                    bottom = modLoc("block/dungeon_dark_oak_door_bottom");
                }
                case "mangrove" -> {
                    top = modLoc("block/dungeon_mangrove_tall_door_top");
                    middle = modLoc("block/dungeon_mangrove_door_middle");
                }
                case "crimson" -> {
                    top = modLoc("block/dungeon_crimson_tall_door_top");
                    middle = modLoc("block/dungeon_crimson_door_middle");
                    bottom = modLoc("block/dungeon_crimson_tall_door_bottom");
                }
                default -> ends = door.wood() + "_dungeon_door";
            }
            tallDungeonDoorBlock((TallDoorBlock) door.block().get(), ends, tall, bottom, middle, top);
        });

        // light source
        torchSconceBlock(ModBlocks.TORCH_SCONCE);
        angleCobwebBlock(ModBlocks.ANGLE_COBWEB_1);
        angleCobwebBlock(ModBlocks.ANGLE_COBWEB_2);
        candleSconceBlock(ModBlocks.CANDLE_SCONCE);
        brazierBlock(ModBlocks.BRAZIER);

        simpleBlock(ModBlocks.SQUARE_STONE_BRICK.get());
        stackedPatternTiles(ModBlocks.FLAGSTONES);
        stackedPatternTiles(ModBlocks.CRACKED_FLAGSTONES);
        stackedPatternTiles(ModBlocks.MOSSY_FLAGSTONES);
        patternTiles(ModBlocks.FAN_COBBLES);
        patternTiles(ModBlocks.MOSSY_FAN_COBBLES);
        patternTiles(ModBlocks.SANDSTONE_ASHLAR);
        patternTiles(ModBlocks.DRIFTED_SANDSTONE_ASHLAR);
        stackedPatternTiles(ModBlocks.GRAVE_SLAB_PAVEMENT);
        stackedPatternTiles(ModBlocks.CRACKED_GRAVE_SLAB_PAVEMENT);
        stackedPatternTiles(ModBlocks.KNUCKLEBONE_PAVING);
        // epitaph plaques: a tablet against the wall, its model facing north (the wall to the south)
        plaque(ModBlocks.EPITAPH_PLAQUE, "template_wide_plaque");
        plaque(ModBlocks.CHI_RHO_PLAQUE, "template_square_plaque");
        plaque(ModBlocks.ANCHOR_PLAQUE, "template_square_plaque");
        simpleBlock(ModBlocks.OPUS_RETICULATUM.get());
        axisBlock((RotatedPillarBlock) ModBlocks.THICK_ROOT.get(), modLoc("block/thick_root"), modLoc("block/thick_root_top"));
        gnarledRoot();
        ModBlocks.CARPETS.keySet().forEach(block -> carpet(block, 1));
        ModBlocks.THREADBARE_CARPETS.keySet().forEach(block -> carpet(block, WORN_BORDERS));
        ModBlocks.LIBRARY_SETS.forEach(this::librarySet);
        // chairs: the one Blockbench shape in each wood, its sitter looking FACING
        ModBlocks.CHAIRS.forEach(chair -> {
            String name = chair.block().getId().getPath();
            ResourceLocation planks = mcLoc("block/" + chair.wood() + "_planks");
            ModelFile model = models().withExistingParent(name, modLoc("block/template_chair"))
                    .texture("wood", planks).texture("particle", planks)
                    .texture("leather", modLoc("block/" + chair.wood() + "_desk_top"));
            getVariantBuilder(chair.block().get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(model)
                    .rotationY(yaw(state.getValue(ChairBlock.FACING))).build(), ChairBlock.WATERLOGGED);
        });
        // armchairs: the seat, and at each end an arm or, where another joins on, a little more seat
        ModBlocks.ARMCHAIRS.forEach(chair -> {
            var parts = getMultipartBuilder(chair.block().get());
            for (String piece : List.of("seat", "west_arm", "east_arm", "west_join", "east_join", "inventory")) {
                ResourceLocation planks = mcLoc("block/" + chair.wood() + "_planks");
                ModelFile model = models().withExistingParent(chair.block().getId().getPath() + "_" + piece,
                        modLoc("block/template_armchair_" + piece)).texture("wood", planks).texture("particle", planks);
                // the negative side is the sitter's right, which facing north is the east
                BenchPart[] on = switch (piece) {
                    case "west_arm" -> new BenchPart[] {BenchPart.SINGLE, BenchPart.END};
                    case "east_arm" -> new BenchPart[] {BenchPart.SINGLE, BenchPart.START};
                    case "west_join" -> new BenchPart[] {BenchPart.MIDDLE, BenchPart.START};
                    case "east_join" -> new BenchPart[] {BenchPart.MIDDLE, BenchPart.END};
                    case "seat" -> BenchPart.values();
                    default -> new BenchPart[0];
                };
                if (on.length > 0) {
                    for (Direction facing : Direction.Plane.HORIZONTAL) {
                        parts.part().modelFile(model).rotationY(yaw(facing)).addModel()
                                .condition(ArmchairBlock.FACING, facing).condition(ArmchairBlock.PART, on).end();
                    }
                }
            }
        });
        // side tables: the table, the drawer SideTableRenderer draws, and both for the item
        ModBlocks.SIDE_TABLES.forEach(table -> {
            String name = table.block().getId().getPath();
            ResourceLocation planks = mcLoc("block/" + table.wood() + "_planks");
            for (String part : new String[] {"", "_drawer", "_inventory"}) {
                models().withExistingParent(name + part, modLoc("block/template_side_table" + part))
                        .texture("wood", planks).texture("particle", planks)
                        .texture("front", mcLoc("block/stripped_" + table.wood() + "_log"));
            }
            getVariantBuilder(table.block().get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                    .modelFile(models().getBuilder(name)).rotationY(yaw(state.getValue(SideTableBlock.FACING))).build(),
                    SideTableBlock.WATERLOGGED);
        });
        ModBlocks.LIBRARY_TABLES.forEach(this::libraryTable);
        // desks: a child of the Blockbench template for each PART, facing north and turned
        ModBlocks.DESKS.forEach(desk -> {
            String name = desk.block().getId().getPath();
            // the top drawers, for DeskRenderer, and a small desk with its drawer in for the item
            for (String part : List.of("_single_drawer", "_start_drawer", "_end_drawer", "_inventory")) {
                models().withExistingParent(name + part, modLoc("block/template_desk" + part))
                        .texture("wood", mcLoc("block/" + desk.wood() + "_planks")).texture("particle", mcLoc("block/" + desk.wood() + "_planks"))
                        .texture("front", mcLoc("block/stripped_" + desk.wood() + "_log")).texture("top", modLoc("block/" + name + "_top"));
            }
            getVariantBuilder(desk.block().get()).forAllStatesExcept(state -> {
                String part = "_" + state.getValue(DeskBlock.PART).getSerializedName();
                ResourceLocation planks = mcLoc("block/" + desk.wood() + "_planks");
                return ConfiguredModel.builder().modelFile(models().withExistingParent(name + part, modLoc("block/template_desk" + part))
                                .texture("wood", planks).texture("particle", planks)
                                .texture("front", mcLoc("block/stripped_" + desk.wood() + "_log"))
                                .texture("top", modLoc("block/" + name + "_top")))
                        .rotationY(yaw(state.getValue(DeskBlock.FACING))).build();
            }, DeskBlock.WATERLOGGED);
        });
        // saw traps: the stone's own cube with the slot overlaid on top; the blade is SawTrapRenderer's
        sawTrap(ModBlocks.STONE_BRICK_SAW_TRAP, "stone_brick", mcLoc("block/stone_bricks"));
        patternSawTrap(ModBlocks.GRAVE_SLAB_SAW_TRAP, "grave_slab", "grave_slab_pavement");
        // ossuary cobblestone and its pieces, as vanilla's cobblestone family
        ResourceLocation cobble = modLoc("block/ossuary_cobblestone");
        ResourceLocation mossyCobble = modLoc("block/mossy_ossuary_cobblestone");
        simpleBlock(ModBlocks.OSSUARY_COBBLESTONE.get());
        simpleBlock(ModBlocks.MOSSY_OSSUARY_COBBLESTONE.get());
        stairsBlock(ModBlocks.OSSUARY_COBBLESTONE_STAIRS.get(), cobble);
        stairsBlock(ModBlocks.MOSSY_OSSUARY_COBBLESTONE_STAIRS.get(), mossyCobble);
        slabBlock(ModBlocks.OSSUARY_COBBLESTONE_SLAB.get(), cobble, cobble);
        slabBlock(ModBlocks.MOSSY_OSSUARY_COBBLESTONE_SLAB.get(), mossyCobble, mossyCobble);
        wallBlock(ModBlocks.OSSUARY_COBBLESTONE_WALL.get(), cobble);
        wallBlock(ModBlocks.MOSSY_OSSUARY_COBBLESTONE_WALL.get(), mossyCobble);
        // the circles are chalked on the top only: their sides and bottom are their plain stone
        Map.of(ModBlocks.DEEPSLATE_RITUAL_CIRCLE, mcLoc("block/polished_deepslate"),
                ModBlocks.BLACKSTONE_RITUAL_CIRCLE, mcLoc("block/polished_blackstone")).forEach((block, stone) -> {
            String circle = block.getId().getPath();
            getVariantBuilder(block.get()).forAllStates(state -> {
                String tile = circle + "_" + state.getValue(PatternTileBlock.TILE);
                return ConfiguredModel.builder().modelFile(models().cubeBottomTop(tile, stone, stone,
                        modLoc("block/" + tile))).build();
            });
        });
        simpleBlock(ModBlocks.MOSSY_SQUARE_STONE_BRICK.get());
        simpleBlock(ModBlocks.SQUARE_MUD_BRICK.get());
        // the facade / quarter facade variants are listed with the decorative blocks above
        stairsBlock(ModBlocks.SQUARE_STONE_BRICK_STAIRS.get(), modLoc("block/square_stone_brick"));
        stairsBlock(ModBlocks.MOSSY_SQUARE_STONE_BRICK_STAIRS.get(), modLoc("block/mossy_square_stone_brick"));
        // the double-slab state renders the full block's own model rather than a second copy of it
        slabBlock(ModBlocks.SQUARE_STONE_BRICK_SLAB.get(), modLoc("block/square_stone_brick"), modLoc("block/square_stone_brick"));
        slabBlock(ModBlocks.MOSSY_SQUARE_STONE_BRICK_SLAB.get(), modLoc("block/mossy_square_stone_brick"), modLoc("block/mossy_square_stone_brick"));
        stairsBlock(ModBlocks.SQUARE_MUD_BRICK_STAIRS.get(), modLoc("block/square_mud_brick"));
        largeBrickPair(ModBlocks.LEFT_LARGE_STONE_BRICK, ModBlocks.RIGHT_LARGE_STONE_BRICK);
        largeBrickPair(ModBlocks.MOSSY_LEFT_LARGE_STONE_BRICK, ModBlocks.MOSSY_RIGHT_LARGE_STONE_BRICK);
        largeBrickPair(ModBlocks.LEFT_LARGE_MUD_BRICK, ModBlocks.RIGHT_LARGE_MUD_BRICK);
        simpleBlock(ModBlocks.MOSSY_SQUARE_MUD_BRICK.get());
        stairsBlock(ModBlocks.MOSSY_SQUARE_MUD_BRICK_STAIRS.get(), modLoc("block/mossy_square_mud_brick"));
        largeBrickPair(ModBlocks.MOSSY_LEFT_LARGE_MUD_BRICK, ModBlocks.MOSSY_RIGHT_LARGE_MUD_BRICK);

        simpleBlock(ModBlocks.SQUARE_DEEPSLATE_BRICK.get());
        simpleBlock(ModBlocks.MOSSY_SQUARE_DEEPSLATE_BRICK.get());
        stairsBlock(ModBlocks.SQUARE_DEEPSLATE_BRICK_STAIRS.get(), modLoc("block/square_deepslate_brick"));
        stairsBlock(ModBlocks.MOSSY_SQUARE_DEEPSLATE_BRICK_STAIRS.get(), modLoc("block/mossy_square_deepslate_brick"));
        slabBlock(ModBlocks.SQUARE_DEEPSLATE_BRICK_SLAB.get(), modLoc("block/square_deepslate_brick"), modLoc("block/square_deepslate_brick"));
        slabBlock(ModBlocks.MOSSY_SQUARE_DEEPSLATE_BRICK_SLAB.get(), modLoc("block/mossy_square_deepslate_brick"), modLoc("block/mossy_square_deepslate_brick"));
        largeBrickPair(ModBlocks.LEFT_LARGE_DEEPSLATE_BRICK, ModBlocks.RIGHT_LARGE_DEEPSLATE_BRICK);
        largeBrickPair(ModBlocks.MOSSY_LEFT_LARGE_DEEPSLATE_BRICK, ModBlocks.MOSSY_RIGHT_LARGE_DEEPSLATE_BRICK);
        simpleBlock(ModBlocks.CHISELED_DEEPSLATE_BRICKS.get());
        simpleBlock(ModBlocks.MOSSY_CHISELED_DEEPSLATE_BRICKS.get());
        // the eleven decorative types for these three come off the ModMaterials.STONE loop above;
        // only the full block and the stairs are generated here
        simpleBlock(ModBlocks.OSSUARY_BRICKS.get());
        simpleBlock(ModBlocks.MOSSY_OSSUARY_BRICKS.get());
        simpleBlock(ModBlocks.CRACKED_OSSUARY_BRICKS.get());
        stairsBlock(ModBlocks.OSSUARY_BRICK_STAIRS.get(), modLoc("block/ossuary_bricks"));
        stairsBlock(ModBlocks.MOSSY_OSSUARY_BRICK_STAIRS.get(), modLoc("block/mossy_ossuary_bricks"));
        stairsBlock(ModBlocks.HEWN_TUFA_STAIRS.get(), modLoc("block/hewn_tufa"));
        stairsBlock(ModBlocks.MOSSY_HEWN_TUFA_STAIRS.get(), modLoc("block/mossy_hewn_tufa"));
        stairsBlock(ModBlocks.SQUARE_OSSUARY_BRICK_STAIRS.get(), modLoc("block/square_ossuary_brick"));
        simpleBlock(ModBlocks.MOSSY_SQUARE_OSSUARY_BRICK.get());
        stairsBlock(ModBlocks.MOSSY_SQUARE_OSSUARY_BRICK_STAIRS.get(), modLoc("block/mossy_square_ossuary_brick"));
        // the square brick slabs; their double slab is the full block's model, passed unchecked
        squareSlab(ModBlocks.SQUARE_BRICK_SLAB, "square_brick");
        squareSlab(ModBlocks.MOSSY_SQUARE_BRICK_SLAB, "mossy_square_brick");
        squareSlab(ModBlocks.SQUARE_MUD_BRICK_SLAB, "square_mud_brick");
        squareSlab(ModBlocks.MOSSY_SQUARE_MUD_BRICK_SLAB, "mossy_square_mud_brick");
        squareSlab(ModBlocks.SQUARE_OSSUARY_BRICK_SLAB, "square_ossuary_brick");
        squareSlab(ModBlocks.MOSSY_SQUARE_OSSUARY_BRICK_SLAB, "mossy_square_ossuary_brick");
        slabBlock(ModBlocks.OSSUARY_BRICK_SLAB.get(), modLoc("block/ossuary_bricks"), modLoc("block/ossuary_bricks"));
        wallBlock(ModBlocks.OSSUARY_BRICK_WALL.get(), modLoc("block/ossuary_bricks"));
        slabBlock(ModBlocks.MOSSY_OSSUARY_BRICK_SLAB.get(),
                models().slab("mossy_ossuary_brick_slab", modLoc("block/mossy_ossuary_bricks"), modLoc("block/mossy_ossuary_bricks"), modLoc("block/mossy_ossuary_bricks")),
                models().slabTop("mossy_ossuary_brick_slab_top", modLoc("block/mossy_ossuary_bricks"), modLoc("block/mossy_ossuary_bricks"), modLoc("block/mossy_ossuary_bricks")),
                new ModelFile.UncheckedModelFile(modLoc("block/mossy_ossuary_bricks")));
        wallBlock(ModBlocks.MOSSY_OSSUARY_BRICK_WALL.get(), modLoc("block/mossy_ossuary_bricks"));
        // hewn tufa's block model is generated in this same run, so it can't be looked up as an existing file
        slabBlock(ModBlocks.HEWN_TUFA_SLAB.get(),
                models().slab("hewn_tufa_slab", modLoc("block/hewn_tufa"), modLoc("block/hewn_tufa"), modLoc("block/hewn_tufa")),
                models().slabTop("hewn_tufa_slab_top", modLoc("block/hewn_tufa"), modLoc("block/hewn_tufa"), modLoc("block/hewn_tufa")),
                new ModelFile.UncheckedModelFile(modLoc("block/hewn_tufa")));
        wallBlock(ModBlocks.HEWN_TUFA_WALL.get(), modLoc("block/hewn_tufa"));
        simpleBlock(ModBlocks.SQUARE_OSSUARY_BRICK.get());
        largeBrickPair(ModBlocks.LEFT_LARGE_OSSUARY_BRICK, ModBlocks.RIGHT_LARGE_OSSUARY_BRICK);
        largeBrickPair(ModBlocks.LEFT_LARGE_TUFA_BRICK, ModBlocks.RIGHT_LARGE_TUFA_BRICK);
        largeBrickPair(ModBlocks.MOSSY_LEFT_LARGE_TUFA_BRICK, ModBlocks.MOSSY_RIGHT_LARGE_TUFA_BRICK);
        simpleBlock(ModBlocks.SQUARE_TUFA_BRICK.get());
        // four variants with matching edges, so its pick marks don't repeat block by block
        simpleBlock(ModBlocks.HEWN_TUFA.get(),
                new ConfiguredModel(cubeAll(ModBlocks.HEWN_TUFA.get())),
                new ConfiguredModel(models().cubeAll("hewn_tufa_1", modLoc("block/hewn_tufa_1"))),
                new ConfiguredModel(models().cubeAll("hewn_tufa_2", modLoc("block/hewn_tufa_2"))),
                new ConfiguredModel(models().cubeAll("hewn_tufa_3", modLoc("block/hewn_tufa_3"))));
        simpleBlock(ModBlocks.MOSSY_HEWN_TUFA.get(),
                new ConfiguredModel(cubeAll(ModBlocks.MOSSY_HEWN_TUFA.get())),
                new ConfiguredModel(models().cubeAll("mossy_hewn_tufa_1", modLoc("block/mossy_hewn_tufa_1"))),
                new ConfiguredModel(models().cubeAll("mossy_hewn_tufa_2", modLoc("block/mossy_hewn_tufa_2"))),
                new ConfiguredModel(models().cubeAll("mossy_hewn_tufa_3", modLoc("block/mossy_hewn_tufa_3"))));
        wallPattern(ModBlocks.PACKED_SKULLS, modLoc("block/hewn_tufa"));
        wallPattern(ModBlocks.JUMBLED_FEMURS, modLoc("block/hewn_tufa"));
        wallPattern(ModBlocks.CRUMBLING_BONE_WALL, modLoc("block/hewn_tufa"));
        simpleBlock(ModBlocks.MOSSY_DEEPSLATE_BRICKS.get());
        simpleBlock(ModBlocks.MOSSY_DEEPSLATE_TILES.get());
        simpleBlock(ModBlocks.MOSSY_COBBLED_DEEPSLATE.get());
        simpleBlock(ModBlocks.MOSSY_TUFF.get());
        stairsBlock(ModBlocks.MOSSY_DEEPSLATE_BRICK_STAIRS.get(), modLoc("block/mossy_deepslate_bricks"));
        simpleBlock(ModBlocks.POLISHED_ANDESITE_BRICKS.get());
        stairsBlock(ModBlocks.POLISHED_ANDESITE_BRICK_STAIRS.get(), modLoc("block/polished_andesite_bricks"));
        simpleBlock(ModBlocks.MOSSY_POLISHED_ANDESITE_BRICKS.get());
        stairsBlock(ModBlocks.MOSSY_POLISHED_ANDESITE_BRICK_STAIRS.get(), modLoc("block/mossy_polished_andesite_bricks"));

        simpleBlock(ModBlocks.MOSSY_BRICKS.get());
        simpleBlock(ModBlocks.CRACKED_BRICKS.get());
        simpleBlock(ModBlocks.HERRINGBONE_BRICKS.get());
        simpleBlock(ModBlocks.MOSSY_HERRINGBONE_BRICKS.get());
        simpleBlock(ModBlocks.MIXED_ASHLAR.get());
        simpleBlock(ModBlocks.MOSSY_MIXED_ASHLAR.get());
        stairsBlock(ModBlocks.MOSSY_BRICK_STAIRS.get(), modLoc("block/mossy_bricks"));

        simpleBlock(ModBlocks.LARGE_BRICKS.get());
        simpleBlock(ModBlocks.MOSSY_LARGE_BRICKS.get());
        stairsBlock(ModBlocks.LARGE_BRICK_STAIRS.get(), modLoc("block/large_bricks"));
        stairsBlock(ModBlocks.MOSSY_LARGE_BRICK_STAIRS.get(), modLoc("block/mossy_large_bricks"));
        simpleBlock(ModBlocks.SQUARE_BRICK.get());
        simpleBlock(ModBlocks.MOSSY_SQUARE_BRICK.get());
        stairsBlock(ModBlocks.SQUARE_BRICK_STAIRS.get(), modLoc("block/square_brick"));
        stairsBlock(ModBlocks.MOSSY_SQUARE_BRICK_STAIRS.get(), modLoc("block/mossy_square_brick"));
        largeBrickPair(ModBlocks.LEFT_LARGE_BRICK, ModBlocks.RIGHT_LARGE_BRICK);
        largeBrickPair(ModBlocks.MOSSY_LEFT_LARGE_BRICK, ModBlocks.MOSSY_RIGHT_LARGE_BRICK);

        simpleBlock(ModBlocks.COBBLESTONE_BRICK.get());
        simpleBlock(ModBlocks.MOSSY_COBBLESTONE_BRICK.get());
        simpleBlock(ModBlocks.RUBBLE.get());
        simpleBlock(ModBlocks.MOSSY_RUBBLE.get());
        simpleBlock(ModBlocks.BRICK_RUBBLE.get());
        simpleBlock(ModBlocks.MOSSY_BRICK_RUBBLE.get());
        simpleBlock(ModBlocks.GRAVEL_BRICK.get());
        simpleBlock(ModBlocks.MOSSY_CHISELED_STONE_BRICKS.get());

        swingingChainBlock(ModBlocks.SWINGING_CHAIN);
        ModBlocks.BANNERS.forEach(this::dungeonBannerBlock);

        // slab tables. The two textures are a large brick's left and right, one brick along the table;
        // a plain stone passes the same texture for both.
        slabTableBlock(ModBlocks.STONE_SLAB_TABLE, mcLoc("block/stone"), mcLoc("block/stone"));
        slabTableBlock(ModBlocks.STONE_BRICKS_SLAB_TABLE, modLoc("block/left_large_stone_brick"), modLoc("block/right_large_stone_brick"));
        slabTableBlock(ModBlocks.MOSSY_STONE_BRICKS_SLAB_TABLE, modLoc("block/mossy_left_large_stone_brick"), modLoc("block/mossy_right_large_stone_brick"));
        slabTableBlock(ModBlocks.OSSUARY_BRICKS_SLAB_TABLE, modLoc("block/left_large_ossuary_brick"), modLoc("block/right_large_ossuary_brick"));
        slabTableBlock(ModBlocks.SMOOTH_STONE_SLAB_TABLE, mcLoc("block/smooth_stone"), mcLoc("block/smooth_stone"));
        // smooth sandstone has no texture of its own — vanilla draws it with sandstone_top,
        // the same override ModMaterials.STONE carries for it
        slabTableBlock(ModBlocks.SMOOTH_SANDSTONE_SLAB_TABLE, mcLoc("block/sandstone_top"), mcLoc("block/sandstone_top"));
    }

    /**
     * The swinging chain has no baked geometry at all — {@code SwingingChainRenderer} draws every
     * segment, because a static model can't sway. The generated model exists only to give the block a
     * particle texture for break/step effects, and both {@code top} values map to it (a single
     * {@code ""} variant would not match a block that has properties).
     */
    private void swingingChainBlock(RegistryObject<Block> block) {
        BlockModelBuilder model = models()
                .withExistingParent(block.getId().getPath(), mcLoc("block/block"))
                .texture("particle", mcLoc("block/chain"));
        getVariantBuilder(block.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(model).build());
    }

    /**
     * Like the swinging chain, the banner has no baked geometry - {@code DungeonBannerRenderer}
     * draws the cloth because a waving cloth cannot live in the chunk mesh. The generated model
     * exists only to give break and step effects a particle texture, and every facing maps to it.
     */
    private void dungeonBannerBlock(RegistryObject<Block> block) {
        BlockModelBuilder model = models()
                .withExistingParent(block.getId().getPath(), mcLoc("block/block"))
                .texture("particle", modLoc("block/" + block.getId().getPath()));
        getVariantBuilder(block.get())
                .forAllStates(state -> ConfiguredModel.builder().modelFile(model).build());
    }

    private void blockWithItem(RegistryObject<Block> blockRegistryObject) {
        simpleBlockWithItem(blockRegistryObject.get(), cubeAll(blockRegistryObject.get()));
        simpleBlock(blockRegistryObject.get());
    }

    private void simpleSingleTexture(RegistryObject<Block> block, ResourceLocation modelName, ResourceLocation texture) {
        ModelFile model = models().singleTexture(modelName(block), modelName, "0", texture);
        simpleBlock((Block)block.get(), model);
    }

    private void horizontalSingleTexture(RegistryObject<Block> block, ResourceLocation modelName, ResourceLocation texture) {
        ModelFile model = models().singleTexture(block.getId().getPath(), modelName, "0", texture);
        myHorizontalBlock((Block)block.get(), (ModelFile)model);
    }

    private BlockModelBuilder barredWindow(String name, ResourceLocation texture) {
        return models().singleTexture(name, modLoc(ModelProvider.BLOCK_FOLDER + "/barred_window_block"), "0", texture);
    }

    public void barredWindowBlock(RegistryObject<Block> block, ResourceLocation texture) {
        barredWindowBlock(block.getId().getPath(), block.get(), texture);
    }

    public void barredWindowBlock(String name, Block block, ResourceLocation texture) {
        ModelFile model = barredWindow(name, texture);
        myHorizontalBlock(block, model);
    }

    public void barredWindowFacadeBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().singleTexture(block.getId().getPath(), modLoc(ModelProvider.BLOCK_FOLDER + "/barred_window_facade_block"), "0", texture);
        myHorizontalBlock(block.get(), model);
    }

    public void dungeonDoorBlock(DoorBlock block, String baseName, ResourceLocation bottom, ResourceLocation top) {
        dungeonDoorBlockInternal(block, modLoc(baseName).toString(), bottom, top);
    }

    public void greekBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().cubeAll(block.getId().getPath(), texture);
        myHorizontalBlock(block.get(), model);
    }

    public void arrowSlitBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().singleTexture(block.getId().getPath(), modLoc(ModelProvider.BLOCK_FOLDER + "/arrow_slit_block"), "0", texture);
        myHorizontalBlock(block.get(), model);
    }

    /**
     * The name a block's models go by: its id, without "waxed_". A waxed copper block looks the same as
     * its unwaxed twin, and models of its own would be baked and kept in memory a second time.
     */
    private static String modelName(RegistryObject<Block> block) {
        String name = block.getId().getPath();
        return name.startsWith("waxed_") ? name.substring("waxed_".length()) : name;
    }

    /** Generates the full vanilla-style door blockstate + models (cutout) from the named bottom/top textures. */
    public void copperDoor(RegistryObject<Block> block, String textureName) {
        // Forge names the models <this>_door_..., so the waxed door shares the unwaxed one's
        doorBlockWithRenderType((DoorBlock) block.get(), textureName.substring(0, textureName.length() - "_door".length()),
                modLoc("block/" + textureName + "_bottom"),
                modLoc("block/" + textureName + "_top"), "minecraft:cutout");
    }

    /**
     * A block model over one of the OBJs from tools/gen_obj_models.py. Rooted at block_no_ao because
     * those shapes are not axis-aligned, and a model's own ambientocclusion flag is ignored unless it
     * is the root. `textures` pairs each of the OBJ's material slots with a texture, in order; the
     * first also serves as the particle texture.
     */
    private BlockModelBuilder objModel(String name, String obj, ResourceLocation... textures) {
        String[] slots = switch (obj) {
            case "pyramid" -> new String[] {"facet", "base"};
            case "sill", "double_sill" -> new String[] {"stone"};
            case "spikes" -> new String[] {"plate", "spike"};
            case "cheval_de_frise" -> new String[] {"bark", "end", "tip"};
            case "walkway_bracket" -> new String[] {"wood", "end"};
            case "portcullis", "portcullis_bottom" -> new String[] {"bar"};
            case "portcullis_winch" -> new String[] {"iron", "drum", "drum_end", "chain_band"};
            case "iron_maiden_spikes_lower_closed", "iron_maiden_spikes_lower_open",
                 "iron_maiden_spikes_upper_closed", "iron_maiden_spikes_upper_open" -> new String[] {"spike"};
            case "coffin_head_body", "coffin_head_lid", "coffin_foot_body", "coffin_foot_lid",
                 "coffin_item" -> new String[] {"wood", "lining", "trim"};
            case "gargoyle_perched", "gargoyle_statue_lower", "gargoyle_statue_upper", "gargoyle_statue_item",
                 "gargoyle_bust" -> new String[] {"stone", "plinth"};
            default -> throw new IllegalArgumentException("unknown OBJ model " + obj);
        };
        BlockModelBuilder model = models().withExistingParent(name, modLoc("block/block_no_ao"))
                .customLoader(ObjModelBuilder::begin)
                .modelLocation(modLoc("models/block/" + obj + ".obj"))
                .flipV(true)
                .end()
                .texture("particle", textures[0]);
        for (int i = 0; i < slots.length; i++) {
            model.texture(slots[i], textures[i]);
        }
        return model;
    }

    /**
     * The sarcophagi, iron maiden, gibbet, racks, coffins, niches, skull pike, bone pile and
     * chandelier. Their models are built from blockbench/*.bbmodel by
     * tools/bbmodel_to_block_models.py into src/main/resources - the coffins' from
     * tools/gen_obj_models.py - and only referenced here. All are authored facing north, so a
     * FACING turns them by that facing's yaw + 180.
     */
    private void furniture() {
        // sarcophagus: per-material children of the stone templates, one per part and lid frame
        Map<RegistryObject<Block>, ResourceLocation[]> materials = Map.of(
                ModBlocks.STONE_SARCOPHAGUS, new ResourceLocation[] {mcLoc("block/chiseled_stone_bricks"),
                        mcLoc("block/smooth_stone"), mcLoc("block/polished_andesite")},
                ModBlocks.DEEPSLATE_SARCOPHAGUS, new ResourceLocation[] {mcLoc("block/chiseled_deepslate"),
                        mcLoc("block/polished_deepslate"), mcLoc("block/deepslate_tiles")});
        materials.forEach((block, tex) -> {
            String name = block.getId().getPath();
            // The block shows only its body: SarcophagusRenderer always draws the lid, from the
            // lid-only models (registered as additional models in ClientSetup). "closed", body and
            // lid together, is for the item, which has no renderer to draw its lid.
            for (String part : new String[] {"head", "foot"}) {
                sarcophagusModel(name, part, "lid", tex);
                sarcophagusModel(name, part, "closed", tex);
            }
            getVariantBuilder(block.get()).forAllStates(state -> {
                String part = state.getValue(SarcophagusBlock.PART) == BedPart.HEAD ? "head" : "foot";
                return ConfiguredModel.builder().modelFile(sarcophagusModel(name, part, "body", tex))
                        .rotationY(yaw(state.getValue(SarcophagusBlock.FACING))).build();
            });
        });

        // altar: per-material children of the templates (blockbench/altar_*.bbmodel), a model per
        // part, and the three side by side for the item
        Map<RegistryObject<Block>, ResourceLocation[]> altars = Map.of(
                ModBlocks.DEEPSLATE_ALTAR, new ResourceLocation[] {mcLoc("block/polished_deepslate"),
                        mcLoc("block/polished_deepslate"), mcLoc("block/chiseled_deepslate")});
        altars.forEach((block, tex) -> {
            String name = block.getId().getPath();
            altarModel(name, "item", tex);
            getVariantBuilder(block.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                    .modelFile(altarModel(name, state.getValue(AltarBlock.PART).getSerializedName(), tex))
                    .rotationY(yaw(state.getValue(AltarBlock.FACING))).build(), AltarBlock.WATERLOGGED);
        });

        // offering bowl: a child of the templates per contents (blockbench/offering_bowl.bbmodel),
        // its metal or stone per material ("stone" is the template's key); cutout for the flames
        Map<RegistryObject<Block>, ResourceLocation> bowls = Map.of(
                ModBlocks.COPPER_OFFERING_BOWL, mcLoc("block/oxidized_copper"));
        bowls.forEach((block, stone) -> {
            String name = block.getId().getPath();
            getVariantBuilder(block.get()).forAllStatesExcept(state -> {
                String contents = state.getValue(OfferingBowlBlock.CONTENTS).getSerializedName();
                return ConfiguredModel.builder().modelFile(models()
                        .withExistingParent(name + "_" + contents, modLoc("block/template_offering_bowl_" + contents))
                        .texture("stone", stone).texture("particle", stone).renderType("minecraft:cutout")).build();
            }, OfferingBowlBlock.WATERLOGGED);
        });

        // iron maiden: multipart, so each state layers the Blockbench body over the OBJ spikes
        MultiPartBlockStateBuilder maiden = getMultipartBuilder(ModBlocks.IRON_MAIDEN.get());
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
                for (boolean open : new boolean[] {false, true}) {
                    String suffix = (half == DoubleBlockHalf.LOWER ? "lower" : "upper") + "_" + (open ? "open" : "closed");
                    ModelFile body = models().getExistingFile(modLoc("block/iron_maiden_" + suffix));
                    ModelFile spikes = objModel("iron_maiden_spikes_" + suffix, "iron_maiden_spikes_" + suffix,
                            modLoc("block/polished_dark_iron"));
                    for (ModelFile model : new ModelFile[] {body, spikes}) {
                        maiden.part().modelFile(model).rotationY(yaw(facing)).addModel()
                                .condition(IronMaidenBlock.FACING, facing)
                                .condition(IronMaidenBlock.HALF, half)
                                .condition(IronMaidenBlock.OPEN, open).end();
                    }
                }
            }
        }

        // gibbet: one model per part
        getVariantBuilder(ModBlocks.GIBBET.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc("block/gibbet_"
                        + state.getValue(GibbetBlock.PART).getSerializedName())))
                .rotationY(yaw(state.getValue(GibbetBlock.FACING))).build());

        // pillory and rack: one Blockbench model per part and state, the occupied ones their own
        for (RegistryObject<Block> block : List.of(ModBlocks.PILLORY, ModBlocks.OCCUPIED_PILLORY)) {
            String name = block.getId().getPath();
            getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(models().getExistingFile(modLoc("block/" + name + "_"
                            + (state.getValue(PilloryBlock.HALF) == DoubleBlockHalf.LOWER ? "lower"
                            : "upper_" + (state.getValue(PilloryBlock.OPEN) ? "open" : "closed")))))
                    .rotationY(yaw(state.getValue(PilloryBlock.FACING))).build());
        }
        for (RegistryObject<Block> block : List.of(ModBlocks.TORTURE_RACK, ModBlocks.OCCUPIED_TORTURE_RACK)) {
            String name = block.getId().getPath();
            getVariantBuilder(block.get()).forAllStates(state -> {
                String part = state.getValue(TortureRackBlock.PART).getSerializedName();
                // the empty rack's middle does not change with tension: one model for all three
                // (tools/bbmodel_to_block_models.py writes it once)
                String model = block == ModBlocks.TORTURE_RACK && part.equals("middle")
                        ? name + "_middle"
                        : name + "_" + part + "_" + state.getValue(TortureRackBlock.TENSION);
                return ConfiguredModel.builder()
                        .modelFile(models().getExistingFile(modLoc("block/" + model)))
                        .rotationY(yaw(state.getValue(TortureRackBlock.FACING))).build();
            });
        }

        // racks: horizontalBlock's default turn is the same yaw + 180. The firewood rack has a model
        // per fill stage. The weapon rack's model is its frame alone - WeaponRackRenderer draws
        // whatever hangs in it.
        horizontalBlock(ModBlocks.FIREWOOD_RACK.get(), state -> models().getExistingFile(
                modLoc("block/firewood_rack_" + state.getValue(FirewoodRackBlock.FIREWOOD))));
        horizontalBlock(ModBlocks.WEAPON_RACK.get(), models().getExistingFile(modLoc("block/weapon_rack")));

        // coffins: OBJs from tools/gen_obj_models.py, filled per wood - planks outside, red wool
        // lining, an iron cross. Like the sarcophagus the block shows only its body: the lid-only
        // models are for SarcophagusRenderer, and the whole coffin at half size is the item's.
        ModBlocks.COFFINS.forEach(block -> {
            String name = block.getId().getPath();
            String wood = name.substring(0, name.length() - "_coffin".length());
            ResourceLocation[] tex = {mcLoc("block/" + wood + "_planks"), mcLoc("block/red_wool"), modLoc("block/dark_iron")};
            Map<BedPart, ModelFile> bodies = Map.of(
                    BedPart.HEAD, objModel(name + "_head_body", "coffin_head_body", tex),
                    BedPart.FOOT, objModel(name + "_foot_body", "coffin_foot_body", tex));
            objModel(name + "_head_lid", "coffin_head_lid", tex);
            objModel(name + "_foot_lid", "coffin_foot_lid", tex);
            objModel(name + "_item", "coffin_item", tex);
            getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(bodies.get(state.getValue(CoffinBlock.PART)))
                    .rotationY(yaw(state.getValue(CoffinBlock.FACING))).build());
        });

        // catacomb niches: each stone's wall, its texture read off the source block's id as for the
        // capstones, with the REMAINS laid over it. The remains are one model for every stone: a model
        // per stone and REMAINS baked the same bones thirteen times over.
        ModBlocks.CATACOMB_NICHES.forEach((block, source) -> {
            ResourceLocation id = ForgeRegistries.BLOCKS.getKey(source.get());
            ResourceLocation texture = new ResourceLocation(id.getNamespace(), "block/" + id.getPath());
            ModelFile wall = models().withExistingParent(block.getId().getPath() + "_empty",
                    modLoc("block/template_catacomb_niche_empty")).texture("stone", texture).texture("particle", texture);
            MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get());
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                // the wall first: the block's break particles are its first part's
                builder.part().modelFile(wall).rotationY(yaw(facing)).addModel()
                        .condition(CatacombNicheBlock.FACING, facing).end();
            }
            for (CatacombNicheBlock.Remains remains : CatacombNicheBlock.Remains.values()) {
                if (remains == CatacombNicheBlock.Remains.EMPTY) {
                    continue;
                }
                ModelFile lying = models().getExistingFile(modLoc("block/niche_remains_" + remains.getSerializedName()));
                if (remains == CatacombNicheBlock.Remains.SOUL_LAMP) {
                    // all but the lamp, whose dish is cut from the niche's own stone
                    lying = models().getBuilder(block.getId().getPath() + "_soul_lamp").parent(lying)
                            .texture("stone", texture).texture("particle", texture);
                }
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    builder.part().modelFile(lying).rotationY(yaw(facing)).addModel()
                            .condition(CatacombNicheBlock.FACING, facing).condition(CatacombNicheBlock.REMAINS, remains).end();
                }
            }
        });

        // wall shelves: each stone's board, a model per half of the brick, with the CONTENTS laid over it,
        // one model for every stone as the niches' remains are
        ModBlocks.SHELVES.forEach(shelf -> {
            MultiPartBlockStateBuilder builder = getMultipartBuilder(shelf.block().get());
            for (RegistryObject<Block> brick : List.of(shelf.left(), shelf.right())) {
                boolean left = brick == shelf.left();
                ResourceLocation texture = modLoc("block/" + brick.getId().getPath());
                ModelFile board = models().withExistingParent(shelf.block().getId().getPath() + "_empty" + (left ? "_left" : "_right"),
                        modLoc("block/template_shelf_empty")).texture("brick", texture).texture("particle", texture);
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    builder.part().modelFile(board).rotationY(yaw(facing)).addModel()
                            .condition(ShelfBlock.FACING, shelfFacings(facing)).condition(ShelfBlock.LEFT, left).end();
                }
            }
            for (ShelfBlock.Contents contents : ShelfBlock.Contents.values()) {
                if (contents == ShelfBlock.Contents.EMPTY) {
                    continue;
                }
                ModelFile lying = models().getExistingFile(modLoc("block/shelf_contents_" + contents.getSerializedName()));
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    builder.part().modelFile(lying).rotationY(yaw(facing)).addModel()
                            .condition(ShelfBlock.FACING, shelfFacings(facing)).condition(ShelfBlock.CONTENTS, contents).end();
                }
            }
        });

        // skull pike: one model per half
        // tapestries: a model per part, each the cloth's 16x16 window of the one texture, a
        // plane hanging from the rod's centreline, 1px off the wall; the top row carries the rod, flush
        // against the wall, which runs 1px past each end.
        // Authored facing north, the wall to the south; column 0 is the east end, the viewer's left.
        ModBlocks.TAPESTRIES.forEach(block -> {
            String name = block.getId().getPath();
            TapestryBlock tapestry = (TapestryBlock) block.get();
            int width = tapestry.width();
            ModelFile[][] parts = new ModelFile[width][TapestryBlock.HEIGHT];
            float rowV = 16F / TapestryBlock.HEIGHT;
            float colU = 16F / width;
            for (int c = 0; c < width; c++) {
                for (int r = 0; r < TapestryBlock.HEIGHT; r++) {
                    float v0 = (TapestryBlock.HEIGHT - 1 - r) * rowV;
                    BlockModelBuilder model = models().withExistingParent(name + "_" + c + "_" + r, mcLoc("block/block"))
                            .renderType("minecraft:cutout").ao(false)
                            .texture("cloth", modLoc("block/" + name)).texture("rod", mcLoc("block/dark_oak_log"))
                            .texture("particle", modLoc("block/" + name));
                    model.element().from(0, 0, 15).to(16, 16, 15)
                            .face(Direction.NORTH).uvs(c * colU, v0, (c + 1) * colU, v0 + rowV).texture("#cloth").end()
                            .face(Direction.SOUTH).uvs((c + 1) * colU, v0, c * colU, v0 + rowV).texture("#cloth").end()
                            .end();
                    if (r == TapestryBlock.HEIGHT - 1) {
                        float x0 = c == width - 1 ? -1 : 0;
                        float x1 = c == 0 ? 17 : 16;
                        model.element().from(x0, 14, 14).to(x1, 16, 16)
                                .allFaces((dir, face) -> face.uvs(0, 0, dir.getAxis() == Direction.Axis.X ? 2 : 16, 2).texture("#rod"))
                                .end();
                    }
                    parts[c][r] = model;
                }
            }
            getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(parts[state.getValue(tapestry.columns())][state.getValue(TapestryBlock.ROW)])
                    .rotationY(yaw(state.getValue(TapestryBlock.FACING))).build());
        });

        // frescoes: a part per block as the tapestries have, but a flat painted panel 1px thick, flush
        // with the wall, each part its 16x16 window of the one 64x48 texture. Authored facing north,
        // the wall to the south; column 0 is the east end, the viewer's left. The panel's edges take
        // the frame's red from the sprite's corner.
        ModBlocks.FRESCOES.forEach(block -> {
            String name = block.getId().getPath();
            ModelFile[][] parts = new ModelFile[TapestryBlock.WIDTH][TapestryBlock.HEIGHT];
            float rowV = 16F / TapestryBlock.HEIGHT;
            float colU = 16F / TapestryBlock.WIDTH;
            for (int c = 0; c < TapestryBlock.WIDTH; c++) {
                for (int r = 0; r < TapestryBlock.HEIGHT; r++) {
                    float v0 = (TapestryBlock.HEIGHT - 1 - r) * rowV;
                    float u0 = c * colU;
                    parts[c][r] = models().withExistingParent(name + "_" + c + "_" + r, mcLoc("block/block"))
                            .texture("paint", modLoc("block/" + name)).texture("particle", modLoc("block/" + name))
                            .element().from(0, 0, 15).to(16, 16, 16)
                            .face(Direction.NORTH).uvs(u0, v0, u0 + colU, v0 + rowV).texture("#paint").end()
                            .face(Direction.SOUTH).uvs(0, 0, 0.25F, 0.25F).texture("#paint").cullface(Direction.SOUTH).end()
                            .face(Direction.EAST).uvs(0, 0, 0.25F, 0.25F).texture("#paint").end()
                            .face(Direction.WEST).uvs(0, 0, 0.25F, 0.25F).texture("#paint").end()
                            .face(Direction.UP).uvs(0, 0, 0.25F, 0.25F).texture("#paint").end()
                            .face(Direction.DOWN).uvs(0, 0, 0.25F, 0.25F).texture("#paint").end()
                            .end();
                }
            }
            getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(parts[state.getValue(TapestryBlock.COLUMN)][state.getValue(TapestryBlock.ROW)])
                    .rotationY(yaw(state.getValue(TapestryBlock.FACING))).build());
        });

        // crumbling floors: the stone with faint cracks, and the cracks opened while it shakes
        ModBlocks.CRUMBLING_FLOORS.keySet().forEach(block -> {
            String name = block.getId().getPath();
            ModelFile still = models().cubeAll(name, modLoc("block/" + name));
            ModelFile shaking = models().cubeAll(name + "_shaking", modLoc("block/" + name + "_shaking"));
            getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(state.getValue(CrumblingFloorBlock.SHAKING) ? shaking : still).build());
        });

        // the other heads share the skull pike's bare lower half
        for (RegistryObject<Block> pike : List.of(ModBlocks.ZOMBIE_HEAD_PIKE, ModBlocks.BLOODY_STEVE_HEAD_PIKE)) {
            tallProp(pike, models().getExistingFile(modLoc("block/skull_pike_lower")),
                    models().getExistingFile(modLoc("block/" + pike.getId().getPath() + "_upper")));
        }
        tallProp(ModBlocks.SKULL_PIKE, models().getExistingFile(modLoc("block/skull_pike_lower")),
                models().getExistingFile(modLoc("block/skull_pike_upper")));

        // the secret passage. The lever sconce is the torch sconce to the pixel until it is
        // pulled; its pulled model (hand-authored) tips the same torch 22.5 degrees further out.
        ModelFile sconce = models().getExistingFile(modLoc("block/torch_sconce_block"));
        ModelFile pulled = models().getExistingFile(modLoc("block/lever_sconce_pulled"));
        myHorizontalBlock(ModBlocks.LEVER_SCONCE.get(), state -> state.getValue(LeverSconceBlock.POWERED) ? pulled : sconce);
        // hidden doors: vanilla's door models in the wall's own texture, top and bottom alike, so a
        // shut one is two more blocks of wall
        ModBlocks.HIDDEN_DOORS.forEach((block, source) -> {
            ResourceLocation id = ForgeRegistries.BLOCKS.getKey(source.get());
            ResourceLocation wall = new ResourceLocation(id.getNamespace(), "block/" + id.getPath());
            doorBlock((DoorBlock) block.get(), wall, wall);
        });
        simpleBlock(ModBlocks.PEDESTAL.get(), models().getExistingFile(modLoc("block/pedestal")));
        // the blackstone pedestal: the same model (blockbench/pedestal.bbmodel), retextured
        simpleBlock(ModBlocks.BLACKSTONE_PEDESTAL.get(), models().withExistingParent("blackstone_pedestal",
                        modLoc("block/pedestal")).texture("stone", mcLoc("block/polished_blackstone"))
                .texture("particle", mcLoc("block/polished_blackstone")));

        // chain fixtures hung as blocks: the same Blockbench models SwingingChainRenderer draws in a
        // swinging chain's bottom link, which are symmetrical enough to need no facing
        simpleBlock(ModBlocks.MANACLES.get(), models().getExistingFile(modLoc("block/chain_fixture_manacles")));
        simpleBlock(ModBlocks.MEAT_HOOK.get(), models().getExistingFile(modLoc("block/chain_fixture_meat_hook")));
        ModelFile censer = models().getExistingFile(modLoc("block/chain_fixture_censer"));
        ModelFile censerLit = models().getExistingFile(modLoc("block/chain_fixture_censer_lit"));
        getVariantBuilder(ModBlocks.CENSER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(CenserBlock.LIT) ? censerLit : censer).build());
        ModelFile oilLamp = models().getExistingFile(modLoc("block/hanging_oil_lamp"));
        ModelFile oilLampLit = models().getExistingFile(modLoc("block/hanging_oil_lamp_lit"));
        getVariantBuilder(ModBlocks.HANGING_OIL_LAMP.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(CenserBlock.LIT) ? oilLampLit : oilLamp).build(), CenserBlock.WATERLOGGED);
        // duckboards: the template turned for AXIS x, boards of the wood's planks on its stripped log
        for (RegistryObject<Block> b : ModBlocks.DUCKBOARDS) {
            String wood = b.getId().getPath().replace("_duckboards", "");
            ModelFile model = models().withExistingParent(b.getId().getPath(), modLoc("block/template_duckboard"))
                    .texture("boards", mcLoc("block/" + wood + "_planks"))
                    .texture("stringer", mcLoc("block/stripped_" + wood + "_log"))
                    .renderType("minecraft:cutout");
            getVariantBuilder(b.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(model)
                    .rotationY(state.getValue(DuckboardBlock.AXIS) == Direction.Axis.X ? 90 : 0).build(), DuckboardBlock.WATERLOGGED);
        }
        // stone benches: a model per PART (tools/gen_stone_benches.py), authored along x, turned for z
        for (RegistryObject<Block> bench : ModBlocks.BENCHES) {
            String name = bench.getId().getPath();
            getVariantBuilder(bench.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                    .modelFile(models().getExistingFile(modLoc("block/" + name + "_" + state.getValue(StoneBenchBlock.PART).getSerializedName())))
                    .rotationY(state.getValue(StoneBenchBlock.AXIS) == Direction.Axis.Z ? 90 : 0).build(), StoneBenchBlock.WATERLOGGED);
        }
        // the tomb door: an empty model for both halves; TombDoorRenderer draws the slab
        ModelFile tombDoorEmpty = models().getExistingFile(modLoc("block/tomb_door_empty"));
        getVariantBuilder(ModBlocks.TOMB_DOOR.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(tombDoorEmpty).build());
        // the fire basket: one model per brazier FIRE state
        getVariantBuilder(ModBlocks.FIRE_BASKET.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc("block/fire_basket" + switch (state.getValue(FireBasketBlock.FIRE)) {
                    case NONE -> "";
                    case EMBERS -> "_embers";
                    case LIT -> "_lit";
                    case SOUL -> "_soul";
                    case BLACK -> throw new IllegalStateException("the fire basket has no black flames");
                }))).build(), FireBasketBlock.WATERLOGGED);

        // bubbling cauldron: vanilla's full cauldron, its brew a greyscale boil tinted per colour
        // (ClientSetup), so every colour is the one model
        simpleBlock(ModBlocks.BUBBLING_CAULDRON.get(), models()
                .withExistingParent("bubbling_cauldron", mcLoc("block/template_cauldron_full"))
                .texture("content", modLoc("block/bubbling_brew"))
                .texture("inside", mcLoc("block/cauldron_inner"))
                .texture("particle", mcLoc("block/cauldron_side"))
                .texture("top", mcLoc("block/cauldron_top"))
                .texture("bottom", mcLoc("block/cauldron_bottom"))
                .texture("side", mcLoc("block/cauldron_side")));

        // rubble scatter: a model per stage, each given a random quarter turn per block, so a floor
        // of it does not repeat
        for (int chips = 1; chips <= RubbleScatterBlock.FULL; chips++) {
            getVariantBuilder(ModBlocks.RUBBLE_SCATTER.get()).partialState().with(RubbleScatterBlock.CHIPS, chips)
                    .setModels(ConfiguredModel.allYRotations(
                            models().getExistingFile(modLoc("block/rubble_scatter_" + chips)), 0, false));
            // brick chips: the same models, retextured
            getVariantBuilder(ModBlocks.BRICK_RUBBLE_SCATTER.get()).partialState().with(RubbleScatterBlock.CHIPS, chips)
                    .setModels(ConfiguredModel.allYRotations(
                            models().withExistingParent("brick_rubble_scatter_" + chips, modLoc("block/rubble_scatter_" + chips))
                                    .texture("rubble", modLoc("block/brick_rubble"))
                                    .texture("particle", modLoc("block/brick_rubble")), 0, false));
        }

        // gargoyles: the gargoyle mob's model baked in stone (tools/gen_obj_models.py), on smooth
        // stone plinths. Cutout: the wings' membranes are ragged, with holes through them.
        ResourceLocation gargoyle = modLoc("block/gargoyle_statue");
        ResourceLocation plinth = mcLoc("block/smooth_stone");
        horizontalBlock(ModBlocks.PERCHED_GARGOYLE.get(),
                objModel("perched_gargoyle", "gargoyle_perched", gargoyle, plinth).renderType("minecraft:cutout"));
        horizontalBlock(ModBlocks.GARGOYLE_BUST.get(),
                objModel("gargoyle_bust", "gargoyle_bust", gargoyle, plinth).renderType("minecraft:cutout"));
        tallProp(ModBlocks.GARGOYLE_STATUE,
                objModel("gargoyle_statue_lower", "gargoyle_statue_lower", gargoyle, plinth).renderType("minecraft:cutout"),
                objModel("gargoyle_statue_upper", "gargoyle_statue_upper", gargoyle, plinth).renderType("minecraft:cutout"));
        objModel("gargoyle_statue_item", "gargoyle_statue_item", gargoyle, plinth).renderType("minecraft:cutout");
        // the same models in deepslate, on polished deepslate plinths
        ResourceLocation deepslateGargoyle = modLoc("block/deepslate_gargoyle_statue");
        ResourceLocation deepslatePlinth = mcLoc("block/polished_deepslate");
        horizontalBlock(ModBlocks.PERCHED_DEEPSLATE_GARGOYLE.get(),
                objModel("perched_deepslate_gargoyle", "gargoyle_perched", deepslateGargoyle, deepslatePlinth).renderType("minecraft:cutout"));
        horizontalBlock(ModBlocks.DEEPSLATE_GARGOYLE_BUST.get(),
                objModel("deepslate_gargoyle_bust", "gargoyle_bust", deepslateGargoyle, deepslatePlinth).renderType("minecraft:cutout"));
        tallProp(ModBlocks.DEEPSLATE_GARGOYLE_STATUE,
                objModel("deepslate_gargoyle_statue_lower", "gargoyle_statue_lower", deepslateGargoyle, deepslatePlinth).renderType("minecraft:cutout"),
                objModel("deepslate_gargoyle_statue_upper", "gargoyle_statue_upper", deepslateGargoyle, deepslatePlinth).renderType("minecraft:cutout"));
        objModel("deepslate_gargoyle_statue_item", "gargoyle_statue_item", deepslateGargoyle, deepslatePlinth).renderType("minecraft:cutout");

        // bone pile: a model per stage
        horizontalBlock(ModBlocks.BONE_PILE.get(), state -> models().getExistingFile(
                modLoc("block/bone_pile_" + state.getValue(BonePileBlock.BONES))));
        horizontalBlock(ModBlocks.SKULL_PILE.get(), state -> models().getExistingFile(
                modLoc("block/skull_pile_" + state.getValue(BonePileBlock.BONES))));

        getVariantBuilder(ModBlocks.BONE_CHANDELIER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(state.getValue(ChandelierBlock.LIT)
                        ? "block/bone_chandelier_lit" : "block/bone_chandelier"))).build());
        getVariantBuilder(ModBlocks.MEDIUM_BONE_CHANDELIER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(state.getValue(ChandelierBlock.LIT)
                        ? "block/medium_bone_chandelier_lit" : "block/medium_bone_chandelier"))).build());
        getVariantBuilder(ModBlocks.MEDIUM_CHANDELIER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(state.getValue(ChandelierBlock.LIT)
                        ? "block/medium_chandelier_lit" : "block/medium_chandelier"))).build());
        // the large chandeliers: the block's model is only its break particle; LargeChandelierRenderer
        // draws the chandelier, lit or not
        for (RegistryObject<Block> large : List.of(ModBlocks.LARGE_CHANDELIER, ModBlocks.LARGE_BONE_CHANDELIER)) {
            ModelFile particle = models().getExistingFile(modLoc("block/" + large.getId().getPath()));
            getVariantBuilder(large.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(particle).build());
        }
        // stained glass windows: a 2px panel per PART, running along X; turned for a Z window. The
        // back face is mirrored, so a broken pane's hole lines up from both sides. The broken middle
        // has two variants, picked by position.
        for (RegistryObject<Block> window : List.of(ModBlocks.STAINED_GLASS_WINDOW, ModBlocks.BROKEN_STAINED_GLASS_WINDOW)) {
            String name = window.getId().getPath();
            Map<StainedGlassWindowBlock.Part, List<ModelFile>> parts = new EnumMap<>(StainedGlassWindowBlock.Part.class);
            for (StainedGlassWindowBlock.Part part : StainedGlassWindowBlock.Part.values()) {
                List<String> textures = new ArrayList<>(List.of(name + "_" + part.getSerializedName()));
                if (window == ModBlocks.BROKEN_STAINED_GLASS_WINDOW && part == StainedGlassWindowBlock.Part.MIDDLE) {
                    textures.add(name + "_middle_1");
                }
                parts.put(part, textures.stream().map(texture -> (ModelFile) glassWindow(texture)).toList());
            }
            getVariantBuilder(window.get()).forAllStatesExcept(state -> {
                int rotation = state.getValue(StainedGlassWindowBlock.AXIS) == Direction.Axis.Z ? 90 : 0;
                List<ModelFile> models = parts.get(state.getValue(StainedGlassWindowBlock.PART));
                ConfiguredModel.Builder<?> builder = ConfiguredModel.builder().modelFile(models.get(0)).rotationY(rotation);
                for (ModelFile model : models.subList(1, models.size())) {
                    builder = builder.nextModel().modelFile(model).rotationY(rotation);
                }
                return builder.build();
            }, StainedGlassWindowBlock.WATERLOGGED);
        }

        // soul vent: hand-written lit and unlit models; the lit one's fire and bed glow
        // one plate for every state: FACING and MIRRORED only carry the chain offsets' frame
        simpleBlock(ModBlocks.CHAIN_ANCHOR.get());
        getVariantBuilder(ModBlocks.SOUL_VENT.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(state.getValue(SoulVentBlock.LIT)
                        ? "block/soul_vent" : "block/soul_vent_unlit"))).build(), SoulVentBlock.WATERLOGGED);

        // chandelier: lit and unlit differ only in the candles' wicks
        getVariantBuilder(ModBlocks.CHANDELIER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc(state.getValue(ChandelierBlock.LIT)
                        ? "block/chandelier_lit" : "block/chandelier"))).build());

        // large candles: a model per size or half, lit and unlit, which differ only in the wax's glow
        getVariantBuilder(ModBlocks.LARGE_CANDLE.get()).forAllStatesExcept(state -> candle(state,
                "large_candle_" + state.getValue(LargeCandleBlock.SIZE).getSerializedName()), CandlePropBlock.WATERLOGGED);
        // the candelabra: only its upper half has candles to light
        getVariantBuilder(ModBlocks.STANDING_CANDELABRA.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(models().getExistingFile(modLoc("block/standing_candelabra_"
                        + (state.getValue(HugeCandleBlock.HALF) == DoubleBlockHalf.LOWER ? "lower"
                        : state.getValue(CandlePropBlock.LIT) ? "upper_lit" : "upper")))).build(), CandlePropBlock.WATERLOGGED);
        getVariantBuilder(ModBlocks.HUGE_CANDLE.get()).forAllStatesExcept(state -> candle(state,
                "huge_candle_" + state.getValue(HugeCandleBlock.HALF).getSerializedName()), CandlePropBlock.WATERLOGGED);
        // the cluster turned to its FACING: the model is authored with its short candles to the north
        getVariantBuilder(ModBlocks.CANDLE_CLUSTER.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(candle(state, "candle_cluster")[0].model)
                .rotationY(yaw(state.getValue(CandleClusterBlock.FACING))).build(), CandlePropBlock.WATERLOGGED);
        // skull candles: on the floor or on a wall bracket, turned to the way the skull looks
        for (RegistryObject<Block> block : List.of(ModBlocks.SKULL_CANDLE, ModBlocks.BLACK_SKULL_CANDLE)) {
            getVariantBuilder(block.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                    .modelFile(candle(state, block.getId().getPath() + (state.getValue(SkullCandleBlock.WALL) ? "_wall" : "_floor"))[0].model)
                    .rotationY(yaw(state.getValue(SkullCandleBlock.FACING))).build(), CandlePropBlock.WATERLOGGED);
        }
    }

    private ConfiguredModel[] candle(BlockState state, String model) {
        return ConfiguredModel.builder().modelFile(models().getExistingFile(
                modLoc("block/" + model + (state.getValue(CandlePropBlock.LIT) ? "_lit" : "")))).build();
    }

    /**
     * A PatternTileBlock: a cube per TILE, textured <name>_<tile>; a FacingPatternTileBlock's turned
     * to its FACING, the texture with it.
     */
    private void patternTiles(RegistryObject<Block> block) {
        String name = block.getId().getPath();
        getVariantBuilder(block.get()).forAllStates(state -> {
            String tile = name + "_" + state.getValue(PatternTileBlock.TILE);
            ConfiguredModel.Builder<?> model = ConfiguredModel.builder().modelFile(models().cubeAll(tile, modLoc("block/" + tile)));
            if (state.hasProperty(FacingPatternTileBlock.FACING)) {
                model.rotationY(yaw(state.getValue(FacingPatternTileBlock.FACING)));
            }
            return model.build();
        });
    }

    /**
     * A StackedPatternTileBlock: a cube per TILE and LAYER, TILE's slice on top and bottom. The sides
     * take their slices as {@link #wallPattern} does, from TILE's col and row as x and z.
     */
    private void plaque(RegistryObject<Block> block, String template) {
        String name = block.getId().getPath();
        horizontalBlock(block.get(), models().withExistingParent(name, modLoc("block/" + template))
                .texture("plaque", modLoc("block/" + name)));
    }

    private void stackedPatternTiles(RegistryObject<Block> block) {
        String name = block.getId().getPath();
        int span = PatternTileBlock.SPAN;
        getVariantBuilder(block.get()).forAllStates(state -> {
            int tile = state.getValue(PatternTileBlock.TILE);
            int layer = state.getValue(StackedPatternTileBlock.LAYER);
            int x = tile % span;
            int z = tile / span;
            int row = span - 1 - layer;
            ResourceLocation ends = modLoc("block/" + name + "_" + tile);
            ResourceLocation north = modLoc("block/" + name + "_" + (Math.floorMod(-x, span) + span * row));
            ResourceLocation south = modLoc("block/" + name + "_" + (x + span * row));
            ResourceLocation east = modLoc("block/" + name + "_" + (Math.floorMod(-z, span) + span * row));
            ResourceLocation west = modLoc("block/" + name + "_" + (z + span * row));
            return ConfiguredModel.builder().modelFile(models()
                    .cube(name + "_" + tile + "_" + layer, ends, ends, north, south, east, west)
                    .texture("particle", ends)).build();
        });
    }

    /**
     * A saw trap of one texture all round: a model per AXIS from template_saw_trap_x/_z
     * (tools/gen_saw_trap.py), which turn only the slot overlay, so the stone itself never turns.
     * RAISED changes nothing baked: the blade is drawn by SawTrapRenderer.
     */
    private void sawTrap(RegistryObject<? extends Block> block, String stone, ResourceLocation texture) {
        String name = block.getId().getPath();
        ResourceLocation slot = modLoc("block/" + stone + "_saw_trap_slot");
        getVariantBuilder(block.get()).forAllStates(state -> {
            String axis = state.getValue(SawTrapBlock.AXIS).getName();
            return ConfiguredModel.builder().modelFile(models()
                    .withExistingParent(name + "_" + axis, modLoc("block/template_saw_trap_" + axis))
                    .texture("down", texture).texture("up", texture)
                    .texture("north", texture).texture("south", texture)
                    .texture("east", texture).texture("west", texture)
                    .texture("slot", slot)).build();
        });
    }

    /**
     * A saw trap in a stacked pattern floor: the floor's model for each TILE and LAYER (as
     * {@link #stackedPatternTiles} makes them, from the slices &lt;floor&gt;_&lt;n&gt;), per AXIS, with the slot
     * overlaid on top.
     */
    private void patternSawTrap(RegistryObject<? extends Block> block, String stone, String floor) {
        String name = block.getId().getPath();
        int span = PatternTileBlock.SPAN;
        ResourceLocation slot = modLoc("block/" + stone + "_saw_trap_slot");
        getVariantBuilder(block.get()).forAllStates(state -> {
            String axis = state.getValue(SawTrapBlock.AXIS).getName();
            int tile = state.getValue(PatternTileBlock.TILE);
            int layer = state.getValue(StackedPatternTileBlock.LAYER);
            int x = tile % span;
            int z = tile / span;
            int row = span - 1 - layer;
            ResourceLocation ends = modLoc("block/" + floor + "_" + tile);
            return ConfiguredModel.builder().modelFile(models()
                    .withExistingParent(name + "_" + tile + "_" + layer + "_" + axis, modLoc("block/template_saw_trap_" + axis))
                    .texture("down", ends).texture("up", ends)
                    .texture("north", modLoc("block/" + floor + "_" + (Math.floorMod(-x, span) + span * row)))
                    .texture("south", modLoc("block/" + floor + "_" + (x + span * row)))
                    .texture("east", modLoc("block/" + floor + "_" + (Math.floorMod(-z, span) + span * row)))
                    .texture("west", modLoc("block/" + floor + "_" + (z + span * row)))
                    .texture("slot", slot)).build();
        });
    }

    /**
     * A WallPatternBlock: a cube per position mod 3, each side face textured with the slice
     * <name>_<col + 3 * row> it shows from that side, since a face's texture runs along +x from the
     * south and -x from the north, +z from the west and -z from the east.
     */
    private void wallPattern(RegistryObject<Block> block, ResourceLocation ends) {
        String name = block.getId().getPath();
        int span = WallPatternBlock.SPAN;
        getVariantBuilder(block.get()).forAllStates(state -> {
            int x = state.getValue(WallPatternBlock.X);
            int y = state.getValue(WallPatternBlock.Y);
            int z = state.getValue(WallPatternBlock.Z);
            int row = span - 1 - y;
            // a crumbling wall has a second set of slices for while it shakes
            String stem = state.hasProperty(CrumblingBoneWallBlock.SHAKING) && state.getValue(CrumblingBoneWallBlock.SHAKING)
                    ? name + "_shaking" : name;
            ResourceLocation north = modLoc("block/" + stem + "_" + (Math.floorMod(-x, span) + span * row));
            ResourceLocation south = modLoc("block/" + stem + "_" + (x + span * row));
            ResourceLocation east = modLoc("block/" + stem + "_" + (Math.floorMod(-z, span) + span * row));
            ResourceLocation west = modLoc("block/" + stem + "_" + (z + span * row));
            return ConfiguredModel.builder().modelFile(models()
                    .cube(stem + "_" + x + "_" + y + "_" + z, ends, ends, north, south, east, west)
                    .texture("particle", south)).build();
        });
    }

    /**
     * A stained glass window panel, 2px thick, running along X. The edges are the frame's lead
     * column and the texture's end rows, and are culled against the next panel of the window.
     */
    private BlockModelBuilder glassWindow(String texture) {
        BlockModelBuilder model = models().withExistingParent(texture, mcLoc("block/block"))
                .renderType("minecraft:translucent")
                .texture("glass", modLoc("block/" + texture)).texture("particle", modLoc("block/" + texture));
        model.element().from(0, 0, 7).to(16, 16, 9)
                .face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#glass").end()
                .face(Direction.SOUTH).uvs(16, 0, 0, 16).texture("#glass").end()
                .face(Direction.EAST).uvs(0, 0, 1, 16).texture("#glass").cullface(Direction.EAST).end()
                .face(Direction.WEST).uvs(0, 0, 1, 16).texture("#glass").cullface(Direction.WEST).end()
                .face(Direction.UP).uvs(0, 0, 16, 1).texture("#glass").cullface(Direction.UP).end()
                .face(Direction.DOWN).uvs(0, 15, 16, 16).texture("#glass").cullface(Direction.DOWN).end()
                .end();
        return model;
    }

    /** A TallPropBlock: a model per half, turned to its FACING. */
    private void tallProp(RegistryObject<Block> block, ModelFile lower, ModelFile upper) {
        getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(TallPropBlock.HALF) == DoubleBlockHalf.LOWER ? lower : upper)
                .rotationY(yaw(state.getValue(TallPropBlock.FACING))).build());
    }

    private ModelFile sarcophagusModel(String name, String part, String variant, ResourceLocation[] tex) {
        return models().withExistingParent(name + "_" + part + "_" + variant,
                        modLoc("block/template_sarcophagus_" + part + "_" + variant))
                .texture("side", tex[0]).texture("lid", tex[1]).texture("effigy", tex[2])
                .texture("particle", tex[1]);
    }

    /** `tex` is body, top, panel. */
    private ModelFile altarModel(String name, String part, ResourceLocation[] tex) {
        return models().withExistingParent(name + "_" + part, modLoc("block/template_altar_" + part))
                .texture("body", tex[0]).texture("top", tex[1]).texture("panel", tex[2])
                .texture("particle", tex[0]);
    }

    /** The y rotation that turns a north-authored model to face `facing`. */
    private static int yaw(Direction facing) {
        return ((int) facing.toYRot() + 180) % 360;
    }

    /**
     * A sharpened log: stripped-log facets over the pyramid, with the stripped log's end grain on
     * the (normally hidden) base. The OBJ points up; directionalBlock turns it to each FACING the way
     * vanilla turns an end rod.
     */
    public void sharpenedLog(RegistryObject<Block> block) {
        String name = block.getId().getPath();
        // ids follow vanilla's stripped block word for word: sharpened_oak_log <- stripped_oak_log
        String stripped = "stripped_" + name.substring("sharpened_".length());
        directionalBlock(block.get(), objModel(name, "pyramid",
                mcLoc("block/" + stripped), mcLoc("block/" + stripped + "_top")));
    }

    /**
     * A capstone: the pyramid in its source stone. The texture is the source block's own id, in its
     * own namespace - true of every source - except the smooth sandstones, whose blocks have no
     * texture of their own and use the sandstone top, as vanilla does.
     */
    public void capstone(RegistryObject<Block> block, Block source) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(source);
        String path = switch (id.getPath()) {
            case "smooth_sandstone" -> "sandstone_top";
            case "smooth_red_sandstone" -> "red_sandstone_top";
            default -> id.getPath();
        };
        ResourceLocation texture = new ResourceLocation(id.getNamespace(), "block/" + path);
        directionalBlock(block.get(), objModel(block.getId().getPath(), "pyramid", texture, texture));
    }

    /**
     * Iron bars in another texture: children of vanilla's six iron bars models with the texture
     * swapped, joined by the same multipart rules as vanilla's own iron_bars blockstate - a post
     * always, a lone post when unconnected, a cap when connected one way only, a side per
     * connection. The vanilla parents declare ambientocclusion false at their root, so it holds.
     */
    public void ironBars(RegistryObject<Block> block) {
        String name = block.getId().getPath();
        ResourceLocation texture = modLoc("block/" + name);
        Map<String, ModelFile> parts = new java.util.HashMap<>();
        for (String part : new String[] {"post_ends", "post", "cap", "cap_alt", "side", "side_alt"}) {
            parts.put(part, models().withExistingParent(name + "_" + part, mcLoc("block/iron_bars_" + part))
                    .texture("particle", texture).texture("bars", texture).texture("edge", texture)
                    .renderType("minecraft:cutout_mipped"));
        }
        MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get());
        builder.part().modelFile(parts.get("post_ends")).addModel().end();
        builder.part().modelFile(parts.get("post")).addModel()
                .condition(IronBarsBlock.NORTH, false).condition(IronBarsBlock.EAST, false)
                .condition(IronBarsBlock.SOUTH, false).condition(IronBarsBlock.WEST, false).end();
        // [model, y rotation, the one connected side]
        Object[][] caps = {{"cap", 0, IronBarsBlock.NORTH}, {"cap", 90, IronBarsBlock.EAST},
                {"cap_alt", 0, IronBarsBlock.SOUTH}, {"cap_alt", 90, IronBarsBlock.WEST}};
        for (Object[] cap : caps) {
            MultiPartBlockStateBuilder.PartBuilder part = builder.part().modelFile(parts.get((String) cap[0]))
                    .rotationY((Integer) cap[1]).addModel();
            for (BooleanProperty side : new BooleanProperty[] {IronBarsBlock.NORTH, IronBarsBlock.EAST,
                    IronBarsBlock.SOUTH, IronBarsBlock.WEST}) {
                part.condition(side, side == cap[2]);
            }
            part.end();
        }
        builder.part().modelFile(parts.get("side")).addModel().condition(IronBarsBlock.NORTH, true).end();
        builder.part().modelFile(parts.get("side")).rotationY(90).addModel().condition(IronBarsBlock.EAST, true).end();
        builder.part().modelFile(parts.get("side_alt")).addModel().condition(IronBarsBlock.SOUTH, true).end();
        builder.part().modelFile(parts.get("side_alt")).rotationY(90).addModel().condition(IronBarsBlock.WEST, true).end();
    }

    /**
     * A vanilla-shaped cutout door whose thin side edges and caps come from their own texture,
     * {@code <textureName>_edge}, instead of being cut out of the face textures.
     *
     * <p>Vanilla's door models cut BOTH side edges from face columns 0-2 - the hinge side - and the
     * caps from the end rows. On a solid door that is invisible; on a see-through one the edges show
     * gaps between bars, and the handle edge shows hinges. The {@code template_edged_door_*} parents
     * are vanilla's eight door models with those five faces pointed at {@code #edge}; the strip
     * layout it expects is documented in tools/gen_iron_bars_door_textures.py.
     */
    public void edgedDoor(RegistryObject<Block> block, String textureName) {
        String name = block.getId().getPath();
        ResourceLocation bottom = modLoc("block/" + textureName + "_bottom");
        ResourceLocation top = modLoc("block/" + textureName + "_top");
        ResourceLocation edge = modLoc("block/" + textureName + "_edge");
        ModelFile[] m = new ModelFile[8];
        String[] parts = {"bottom_left", "bottom_left_open", "bottom_right", "bottom_right_open",
                "top_left", "top_left_open", "top_right", "top_right_open"};
        for (int i = 0; i < parts.length; i++) {
            m[i] = models().withExistingParent(name + "_" + parts[i], modLoc("block/template_edged_door_" + parts[i]))
                    .texture("bottom", bottom).texture("top", top).texture("edge", edge)
                    .renderType("minecraft:cutout");
        }
        doorBlock((DoorBlock) block.get(), m[0], m[1], m[2], m[3], m[4], m[5], m[6], m[7]);
    }

    /** Generates the full vanilla-style (orientable) trapdoor blockstate + models (cutout) from the named texture. */
    public void copperTrapDoor(RegistryObject<Block> block, String textureName) {
        // as the doors: Forge adds _trapdoor
        trapdoorBlockWithRenderType((TrapDoorBlock) block.get(), textureName.substring(0, textureName.length() - "_trapdoor".length()),
                modLoc("block/" + textureName), true, "minecraft:cutout");
    }

    public void torchSconceBlock(RegistryObject<Block> block) {
        ModelFile model = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/torch_sconce_block"));
        myHorizontalBlock(block.get(), model);
    }

    /**
     * Like {@link #allDirectionBlock}, but also applies AngleCobwebBlock.ROTATION as the yaw for the
     * UP/DOWN states, so a floor or ceiling mount still has all four quarter-turns instead of
     * collapsing to one fixed orientation.
     *
     * <p>{@link AngleCobwebBlock#HALF} picks the <em>model</em> rather than a rotation:
     * {@code TOP} gathers the web at the ceiling, {@code BOTTOM} at the floor, and the two differ
     * only in the strand's vertical uv. It cannot be a rotation &mdash; blockstates rotate about x
     * and y only, and an {@code x: 180} flip would carry the sheet round to the opposite face of
     * the cell and so change which wall the web belongs to.</p>
     */
    public void angleCobwebBlock(RegistryObject<Block> block) {
        String path = block.getId().getPath();
        ModelFile ceilingModel = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/" + path));
        ModelFile floorModel = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/" + path + "_floor"));
        getVariantBuilder(block.get()).forAllStates(state -> {
            Direction dir = state.getValue(FACING);
            int xRot = 0;
            int yRot;
            if (dir == Direction.DOWN) {
                xRot = 90;
                yRot = state.getValue(AngleCobwebBlock.ROTATION) * 90;
            } else if (dir == Direction.UP) {
                xRot = -90;
                yRot = state.getValue(AngleCobwebBlock.ROTATION) * 90;
            } else {
                yRot = ((int) dir.toYRot() + 180) % 360;
            }
            ModelFile model = state.getValue(AngleCobwebBlock.HALF) == Half.TOP ? ceilingModel : floorModel;
            return ConfiguredModel.builder().modelFile(model)
                    .rotationX(xRot)
                    .rotationY(yRot % 360)
                    .build();
        });
    }

    public void candleSconceBlock(RegistryObject<Block> block) {
        ModelFile empty = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/candle_sconce_block"));

        ModelFile one_lit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/candle_sconce_one_candle_lit_block"));
        ModelFile one_unlit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/candle_sconce_one_candle_block"));

        ModelFile two_lit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/candle_sconce_two_candles_lit_block"));
        ModelFile two_unlit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/candle_sconce_two_candles_block"));

        ModelFile three_lit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/candle_sconce_three_candles_lit_block"));
        ModelFile three_unlit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/candle_sconce_three_candles_block"));

        myCandleSconceBlock(block.get(), empty, one_lit, one_unlit, two_lit, two_unlit, three_lit, three_unlit);
    }

    @Deprecated
    public void flutedFacadeBlock(RegistryObject<Block> block, ResourceLocation texture) {
        String name = block.getId().getPath();
        ModelFile normal = ((BlockModelBuilder)models().withExistingParent(name, "dungeonblocks:block/fluted_facade_block_base")).texture("0", texture);
        ModelFile inner = ((BlockModelBuilder)models().withExistingParent(name + "_inner", "dungeonblocks:block/fluted_facade_inner_block_base")).texture("0", texture);
        ModelFile outer = ((BlockModelBuilder)models().withExistingParent(name + "_outer", "dungeonblocks:block/fluted_facade_outer_block_base")).texture("0", texture);
        facadeBlock((Block)block.get(), normal, inner, outer);
    }

    @Deprecated
    public void ledgeBlock(RegistryObject<Block> block, ResourceLocation texture) {
        String name = block.getId().getPath();
        ModelFile ledge = models().withExistingParent(name, "dungeonblocks:block/ledge_block").texture("0", texture);
        ModelFile inner = models().withExistingParent(name + "_inner", "dungeonblocks:block/" + "ledge_block_inner").texture("0", texture);
        ModelFile outer = models().withExistingParent(name + "_outer", "dungeonblocks:block/" + "ledge_block_outer").texture("0", texture);
        facadeBlock(block.get(), ledge, inner, outer);
    }

    // TODO all _block_base models should be renamed to template_[BLOCK_NAME]
    public void facadeBlock(RegistryObject<Block> block, String baseName, ResourceLocation texture) {
        String name = block.getId().getPath();
        ModelFile base = models().withExistingParent(name, "dungeonblocks:block/" + baseName + "_block_base").texture("0", texture);
        ModelFile inner = models().withExistingParent(name + "_inner", "dungeonblocks:block/" + baseName + "_inner_block_base").texture("0", texture);
        ModelFile outer = models().withExistingParent(name + "_outer", "dungeonblocks:block/" + baseName + "_outer_block_base").texture("0", texture);
        facadeBlock(block.get(), base, inner, outer);
    }

    public void facadeBlock(Block block, ModelFile normal, ModelFile inner, ModelFile outer) {
        getVariantBuilder(block).forAllStatesExcept((state) -> {
            Direction facing = (Direction)state.getValue(IFacingBlock.FACING);
            FacadeShape shape = (FacadeShape)state.getValue(IFacadeShapeBlock.SHAPE);

            /*
             * The models are drawn for a north-facing block, so the base rotation just
             * turns the piece to its facing. LEFT and RIGHT are relative to that facing,
             * and a left-hand corner is the right-hand model given one more quarter-turn
             * clockwise - the same rule for all four facings, and the same extra 90
             * degrees IFacadeShapeBlock#getBlockShapeIndex gives the collision box.
             */
            int yRot = (int)facing.getOpposite().toYRot();
            if (shape == FacadeShape.INNER_LEFT || shape == FacadeShape.OUTER_LEFT) {
                yRot = (yRot + 90) % 360;
            }

            ModelFile model = switch (shape) {
                case STRAIGHT -> normal;
                case INNER_LEFT, INNER_RIGHT -> inner;
                case OUTER_LEFT, OUTER_RIGHT -> outer;
            };

            return ConfiguredModel.builder().modelFile(model).rotationY(yRot).uvLock(true).build();
        }, new Property[]{WaterloggedNonCubeFacingBlock.WATERLOGGED, FacadeShapeBlock.WATERLOGGED});
    }

    public void basedBlock(RegistryObject<Block> block, String baseName, ResourceLocation texture) {
        ModelFile model = models().singleTexture(block.getId().getPath(), modLoc("block/" + baseName), "0", texture);
        myDirectionalBlock((Block)block.get(), (ModelFile)model);
    }

    public void wallRingBlock(RegistryObject<Block> block) {
       ModelFile model = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/wall_ring"));
       ModelFile openModel = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/wall_ring_open"));
        wallRingBlock(block.get(), model, openModel);
    }

    public void wallRingBlock(Block block, ModelFile ring, ModelFile ringOpen) {
        getVariantBuilder(block).forAllStatesExcept(state -> {
            ModelFile model = ring;
            int xRot = 0;
            int yRot = 0;
            Direction dir = state.getValue(FACING);
            if (dir == Direction.DOWN) {
                model = ringOpen;
                xRot = 90;
            }
            else if (dir == Direction.UP) {
                xRot = -90;
            } else {
                yRot = ((int) state.getValue(FACING).toYRot() + 180) % 360;
            }

            return ConfiguredModel.builder().modelFile(model)
                    .rotationX(xRot)
                    .rotationY(yRot)
                    .build();
        }, WallRingBlock.WATERLOGGED, WaterloggedNonCubeFacingBlock.WATERLOGGED);
    }

    public void plateBracketBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().singleTexture(modelName(block), modLoc(ModelProvider.BLOCK_FOLDER + "/plate_bracket_block"), "0", texture);
        allDirectionBlock(block.get(), model);
    }

    public void anglePlateBracketBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().singleTexture(modelName(block), modLoc(ModelProvider.BLOCK_FOLDER + "/angle_plate_bracket_block"), "0", texture);
        facingHalfBlock((FacingHalfBlock) block.get(), model);
    }

    public void cornerPlateBracketBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().singleTexture(modelName(block), modLoc(ModelProvider.BLOCK_FOLDER + "/corner_plate_bracket_block"), "0", texture);
        facingHalfBlock((FacingHalfBlock) block.get(), model);
    }

    public void allDirectionBlock(RegistryObject<Block> block, String name) {
        ModelFile model = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/" + name));
        allDirectionBlock(block.get(), model);
    }

    public void allDirectionBlock(Block block, ModelFile model) {
        getVariantBuilder(block).forAllStatesExcept(state -> {
            int xRot = 0;
            int yRot = 0;
            Direction dir = state.getValue(FACING);
            if (dir == Direction.DOWN) {
                xRot = 90;
            }
            else if (dir == Direction.UP) {
                xRot = -90;
            } else {
                yRot = ((int) state.getValue(FACING).toYRot() + 180) % 360;
            }
            return ConfiguredModel.builder().modelFile(model)
                    .rotationX(xRot)
                    .rotationY(yRot)
                    .build();
        }, PlateBracketBlock.WATERLOGGED, WaterloggedNonCubeFacingBlock.WATERLOGGED);
    }

    public void hayPatchBlock(RegistryObject<Block> block) {
        ModelFile model = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/hay_patch_block"));
        simpleBlock(block.get(), model);
    }
    public void hayPatchBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/dirty_hay_patch_block"));
        simpleBlock(block.get(), model);
    }

    public void heavyGrateBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().singleTexture(modelName(block), modLoc("block/template_heavy_grate_block"), "0", texture);
        myDirectionalBlock((Block)block.get(), (ModelFile)model);
    }

    public void valveWheelBlock(RegistryObject<Block> block, ResourceLocation texture) {
        ModelFile model = models().singleTexture(modelName(block), modLoc("block/template_valve_wheel"), "0", texture);
        allDirectionBlock((Block)block.get(), (ModelFile)model);
    }

    @Deprecated
    public void _sewerBlock(RegistryObject<Block> block, ResourceLocation texture, ResourceLocation texture1) {
        ModelFile model = twoTextures(
                block.getId().getPath(),
                modLoc(ModelProvider.BLOCK_FOLDER + "/template_sewer_block"), "0", texture, "1", texture1);
        myHorizontalBlock(block.get(), model);
    }

    public void sewerBlock(RegistryObject<Block> block, ResourceLocation texture, ResourceLocation texture1) {
        String name = block.getId().getPath();
        ModelFile model = twoTextures(name, modLoc(ModelProvider.BLOCK_FOLDER + "/template_sewer_block"), "0", texture, "1", texture1);
        ModelFile corner = twoTextures(name + "_corner", modLoc(ModelProvider.BLOCK_FOLDER + "/template_sewer_block_corner"), "0", texture, "1", texture1);

        sewerBlock(block.get(), model, corner);
    }

    public void sewerBlock(Block block, ModelFile sewer, ModelFile corner) {
        getVariantBuilder(block)
                .forAllStates(state -> {
                    Direction facing = state.getValue(FacadeShapeBlock.FACING);
                    SewerBlock.SewerShape shape = state.getValue(SewerBlock.SHAPE);
                    int yRot = ((int) state.getValue(FACING).toYRot() + DEFAULT_ANGLE_OFFSET) % 360;
                   yRot = switch(shape) {
                       case STRAIGHT -> yRot;
                       case TOP_LEFT -> 180;
                       case BOTTOM_LEFT -> 90;
                       case TOP_RIGHT -> 270;
                       case BOTTOM_RIGHT -> 0;
                   };

                    return ConfiguredModel.builder()
                            .modelFile(shape == SewerBlock.SewerShape.STRAIGHT ? sewer : corner)
                            .rotationY(yRot)
                            .uvLock(true)
                            .build();
                });
    }


    public void brazierBlock(RegistryObject<Block> block) {
        ModelFile brazier_lit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/brazier_lit_block"));
        ModelFile brazier_soul_lit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/brazier_soul_lit_block"));
        ModelFile brazier_black_lit = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/brazier_black_lit_block"));
        ModelFile brazier_embers = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/brazier_embers_block"));
        ModelFile brazier = models().getExistingFile(modLoc(ModelProvider.BLOCK_FOLDER + "/brazier_block"));
        brazierBlock(block.get(), brazier, brazier_embers, brazier_lit, brazier_soul_lit, brazier_black_lit);
    }

    public void brazierBlock(Block block, ModelFile brazier, ModelFile brazier_embers, ModelFile brazier_lit, ModelFile brazier_soul_lit, ModelFile brazier_black_lit) {
        // one model per FIRE value; WATERLOGGED is left unspecified since it changes no geometry.
        getVariantBuilder(block)
                .partialState().with(BrazierBlock.FIRE, BrazierBlock.BrazierFire.NONE).addModels(new ConfiguredModel(brazier))
                .partialState().with(BrazierBlock.FIRE, BrazierBlock.BrazierFire.EMBERS).addModels(new ConfiguredModel(brazier_embers))
                .partialState().with(BrazierBlock.FIRE, BrazierBlock.BrazierFire.SOUL).addModels(new ConfiguredModel(brazier_soul_lit))
                .partialState().with(BrazierBlock.FIRE, BrazierBlock.BrazierFire.BLACK).addModels(new ConfiguredModel(brazier_black_lit))
                .partialState().with(BrazierBlock.FIRE, BrazierBlock.BrazierFire.LIT).addModels(new ConfiguredModel(brazier_lit));
    }

    /**
     * A bed-like two-block table. Both halves share one geometry (tools/gen_slab_table_models.py) and
     * are turned end for end: the template has its leg at the block's far side, which on the HEAD is
     * the opposite way. They differ in how the top is textured, so that it reads as one brick.
     *
     * <p>The template is authored as the FOOT facing NORTH while {@link Direction#toYRot()} puts SOUTH
     * at 0, so the +180 offset is what makes facing=north come out unrotated.
     */
    public void slabTableBlock(RegistryObject<Block> block, ResourceLocation left, ResourceLocation right) {
        String name = block.getId().getPath();
        ModelFile foot = slabTableHalf(name + "_foot", "block/slab_table", left, right);
        ModelFile head = slabTableHalf(name + "_head", "block/slab_table_head", left, right);

        getVariantBuilder(block.get()).forAllStates(state -> {
            boolean isFoot = state.getValue(SlabTableBlock.PART) == BedPart.FOOT;
            return ConfiguredModel.builder()
                    .modelFile(isFoot ? foot : head)
                    .rotationY(((int) state.getValue(SlabTableBlock.FACING).toYRot() + (isFoot ? 180 : 0)) % 360)
                    .build();
        });
    }

    /** The blockstate and models of one decorative block, by its type. */
    private void decorBlock(DecorType.DecorBlock decor) {
        RegistryObject<Block> b = decor.block();
        ResourceLocation texture = decor.material().texture();
        String name = b.getId().getPath();
        switch (decor.type()) {
            case ARROW_SLIT -> arrowSlitBlock(b, texture);
            case BARRED_WINDOW -> barredWindowBlock(b, texture);
            case BARRED_WINDOW_FACADE -> barredWindowFacadeBlock(b, texture);
            case CORBEL -> horizontalSingleTexture(b, modLoc(ModelProvider.BLOCK_FOLDER + "/corbel_block"), texture);
            // sills are OBJs (tools/gen_obj_models.py): their slopes are true slopes
            case DOUBLE_SILL -> myHorizontalBlock(b.get(), objModel(name, "double_sill", texture));
            case SILL -> myHorizontalBlock(b.get(), objModel(name, "sill", texture));
            case FLUTED_FACADE -> flutedFacadeBlock(b, texture);
            case FLUTED -> simpleSingleTexture(b, modLoc("block/fluted_block_base"), texture);
            case LEDGE -> ledgeBlock(b, texture);
            case CORNICE -> facadeBlock(b, "cornice", texture);
            case CROWN_MOLDING -> facadeBlock(b, "crown_molding", texture);
            case QUARTER_FACADE -> facadeBlock(b, "quarter_facade", texture);
            case FACADE -> facadeBlock(b, "facade", texture);
            case PILLAR_BASE -> basedBlock(b, "pillar_base_block_base", texture);
            case PILLAR -> basedBlock(b, "pillar_block_base", texture);
        }
    }

    /** Vanilla's copper block texture at an age: copper_block, exposed_copper, ... */
    private ResourceLocation copperTexture(WeatherState age) {
        return mcLoc("block/" + (age == WeatherState.UNAFFECTED ? "copper_block" : CopperFamily.id(age, "copper")));
    }

    /** The mod's dark iron texture at a rust stage: dark_iron, tarnished_dark_iron, ... */
    private ResourceLocation darkIronTexture(AgedIronFamily.Age age) {
        return modLoc("block/" + age.id("dark_iron"));
    }

    private ModelFile slabTableHalf(String name, String template, ResourceLocation left, ResourceLocation right) {
        return models().withExistingParent(name, modLoc(template)).texture("left", left).texture("right", right);
    }

    public ModelFile rectangleLeft(String name, ResourceLocation texture, ResourceLocation texture2) {
        return ((BlockModelBuilder)((BlockModelBuilder)models().withExistingParent(name, modLoc("block/rectangle_left"))).texture("left", texture)).texture("right", texture2);
    }

    public ModelFile rectangleRight(String name, ResourceLocation texture, ResourceLocation texture2) {
        return ((BlockModelBuilder)((BlockModelBuilder)models().withExistingParent(name, modLoc("block/rectangle_right"))).texture("right", texture)).texture("left", texture2);
    }

    /** A large brick: two blocks, its left and right halves, each textured with both. */
    public void largeBrickPair(RegistryObject<Block> left, RegistryObject<Block> right) {
        rectangleLeftHorizontalBlock(left, right);
        rectangleRightHorizontalBlock(right, left);
    }

    public void rectangleLeftHorizontalBlock(RegistryObject<Block> block, RegistryObject<Block> block2) {
        ModelFile model = rectangleLeft(block.getId().getPath(), modLoc("block/" + block.getId().getPath()), modLoc("block/" + block2.getId().getPath()));
        myHorizontalBlock((Block)block.get(), model);
    }

    public void rectangleRightHorizontalBlock(RegistryObject<Block> block, RegistryObject<Block> block2) {
        ModelFile model = rectangleRight(block.getId().getPath(), modLoc("block/" + block.getId().getPath()), modLoc("block/" + block2.getId().getPath()));
        myHorizontalBlock((Block)block.get(), model);
    }

    public void myHorizontalBlock(Block block, ModelFile model) {
        myHorizontalBlock(block, model, DEFAULT_ANGLE_OFFSET);
    }

    public void myHorizontalBlock(Block block, ModelFile model, int angleOffset) {
        myHorizontalBlock(block, $ -> model, angleOffset);
    }

    public void myHorizontalBlock(Block block, Function<BlockState, ModelFile> modelFunc) {
        myHorizontalBlock(block, modelFunc, DEFAULT_ANGLE_OFFSET);
    }

    public void myHorizontalBlock(Block block, Function<BlockState, ModelFile> modelFunc, int angleOffset) {
        getVariantBuilder(block)
                .forAllStates(state -> ConfiguredModel.builder()
                        .modelFile(modelFunc.apply(state))
                        .rotationY(((int) state.getValue(FACING).toYRot() + angleOffset) % 360)
                        .build()
                );
    }

    public void myDirectionalBlock(Block block, ModelFile model) {
        myDirectionalBlock(block, model, DEFAULT_ANGLE_OFFSET);
    }

    public void myDirectionalBlock(Block block, ModelFile model, int angleOffset) {
        myDirectionalBlock(block, $ -> model, angleOffset);
    }

    public void myDirectionalBlock(Block block, Function<BlockState, ModelFile> modelFunc) {
        myDirectionalBlock(block, modelFunc, DEFAULT_ANGLE_OFFSET);
    }

    public void myDirectionalBlock(Block block, Function<BlockState, ModelFile> modelFunc, int angleOffset) {
        getVariantBuilder(block)
                .forAllStates(state -> {
                    Direction dir = state.getValue(BASE);
                    return ConfiguredModel.builder()
                            .modelFile(modelFunc.apply(state))
                            .rotationX(dir == Direction.DOWN ? 180 : dir.getAxis().isHorizontal() ? 90 : 0)
                            .rotationY(dir.getAxis().isVertical() ? 0 : (((int) dir.toYRot()) + angleOffset) % 360)
                            .build();
                });
    }

    private void myCandleSconceBlock(Block block, ModelFile empty, ModelFile oneLit, ModelFile oneUnlit, ModelFile twoLit, ModelFile twoUnlit, ModelFile threeLit, ModelFile threeUnlit) {
        getVariantBuilder(block).forAllStatesExcept(state -> {
            ModelFile model = empty;
            boolean isLit = state.getValue(SconceBlock.LIT);
            int candles = state.getValue(SconceBlock.CANDLES);
            Direction facing = state.getValue(SconceBlock.FACING);

            if (candles == 0) {
            }
            else if (candles == 1) {
                model = isLit ? oneLit : oneUnlit;
            } else if (candles == 2) {
                model = isLit ? twoLit : twoUnlit;
            } else if (candles == 3) {
                model = isLit ? threeLit : threeUnlit;
            }
            // NO uvLock. uvLock rotates the UVs of faces perpendicular to the rotation axis, so with a
            // y rotation it only touches up/down faces. The candle texture (minecraft:block/candle*)
            // only has pixels in columns 0-1, so a rotated UV lands in the empty right-hand side of the
            // sheet and every candle top sampled fully transparent texels - rendering black in the solid
            // layer, or invisible once the models correctly declared render_type cutout. torch_sconce
            // never set uvLock and has always been fine. uvLock is for world-aligned tiling textures
            // (see the facade corner code), not for a hand-authored model like this one.
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationY((int) facing.getOpposite().toYRot())
                    .build();
        }, SconceBlock.WATERLOGGED);
    }

    private void dungeonDoorBlockInternal(DoorBlock block, String baseName, ResourceLocation bottom, ResourceLocation top) {
        ModelFile bottomLeft = doorBottomLeft(baseName + "_bottom_left", bottom, top);
        ModelFile bottomLeftOpen = doorBottomLeftOpen(baseName + "_bottom_left_open", bottom, top);
        ModelFile bottomRight = doorBottomRight(baseName + "_bottom_right", bottom, top);
        ModelFile bottomRightOpen = doorBottomRightOpen(baseName + "_bottom_right_open", bottom, top);
        ModelFile topLeft = doorTopLeft(baseName + "_top_left", bottom, top);
        ModelFile topLeftOpen = doorTopLeftOpen(baseName + "_top_left_open", bottom, top);
        ModelFile topRight = doorTopRight(baseName + "_top_right", bottom, top);
        ModelFile topRightOpen = doorTopRightOpen(baseName + "_top_right_open", bottom, top);
        doorBlock(block, bottomLeft, bottomLeftOpen, bottomRight, bottomRightOpen, topLeft, topLeftOpen, topRight, topRightOpen);
    }

    /**
     * Blockstate/model generation for {@link TallDoorBlock}. The BOTTOM and TOP models reuse the
     * same ornate-hinge templates as the 2-tall dungeon doors; every MIDDLE segment - regardless
     * of how many a given door has - shares one of just two models (mirrored left/right, same as
     * BOTTOM/TOP), rotation-agnostic since it needs no separate open state, so a 3-tall and a
     * 4-tall door of the same wood need no extra models between them.
     */
    /** `name` and `middleName` are what the models go by, so doors that look the same can share them. */
    public void tallDungeonDoorBlock(TallDoorBlock block, String name, String middleName, ResourceLocation bottom, ResourceLocation middle, ResourceLocation top) {
        String baseName = modLoc(name).toString();
        String middleBase = modLoc(middleName).toString();
        ModelFile bottomLeft = doorBottomLeft(baseName + "_bottom_left", bottom, top);
        ModelFile bottomLeftOpen = doorBottomLeftOpen(baseName + "_bottom_left_open", bottom, top);
        ModelFile bottomRight = doorBottomRight(baseName + "_bottom_right", bottom, top);
        ModelFile bottomRightOpen = doorBottomRightOpen(baseName + "_bottom_right_open", bottom, top);
        ModelFile topLeft = doorTopLeft(baseName + "_top_left", bottom, top);
        ModelFile topLeftOpen = doorTopLeftOpen(baseName + "_top_left_open", bottom, top);
        ModelFile topRight = doorTopRight(baseName + "_top_right", bottom, top);
        ModelFile topRightOpen = doorTopRightOpen(baseName + "_top_right_open", bottom, top);
        ModelFile middleLeft = models().withExistingParent(middleBase + "_middle_left", "dungeonblocks:block/dungeon_door_middle_left")
                .texture("middle", middle);
        ModelFile middleRight = models().withExistingParent(middleBase + "_middle_right", "dungeonblocks:block/dungeon_door_middle_right")
                .texture("middle", middle);
        tallDoorBlock(block, bottomLeft, bottomLeftOpen, bottomRight, bottomRightOpen,
                middleLeft, middleRight, topLeft, topLeftOpen, topRight, topRightOpen);
    }

    /**
     * Generalizes the vanilla-style door blockstate (normally emitted by the built-in
     * {@code BlockStateProvider#doorBlock}, which is hardwired to the 2-value HALF property) to
     * {@link TallDoorBlock}'s 3-value SEGMENT property. The Y-rotation formula is reverse-engineered
     * from the vanilla/dungeon-door blockstate output: a closed door rotates with FACING
     * ({@code (facing.toYRot() + 90) % 360}), and an open door additionally rotates +90 (hinge
     * LEFT) or -90 (hinge RIGHT) off of that, since the open model is pre-built swung into the room.
     */
    private void tallDoorBlock(TallDoorBlock block,
            ModelFile bottomLeft, ModelFile bottomLeftOpen, ModelFile bottomRight, ModelFile bottomRightOpen,
            ModelFile middleLeft, ModelFile middleRight,
            ModelFile topLeft, ModelFile topLeftOpen, ModelFile topRight, ModelFile topRightOpen) {
        getVariantBuilder(block).forAllStatesExcept(state -> {
            DoorSegment segment = state.getValue(TallDoorBlock.SEGMENT);
            boolean open = state.getValue(TallDoorBlock.OPEN);
            boolean hingeRight = state.getValue(TallDoorBlock.HINGE) == DoorHingeSide.RIGHT;
            Direction facing = state.getValue(TallDoorBlock.FACING);

            ModelFile model;
            switch (segment) {
                case BOTTOM:
                    model = hingeRight ? (open ? bottomRightOpen : bottomRight) : (open ? bottomLeftOpen : bottomLeft);
                    break;
                case TOP:
                    model = hingeRight ? (open ? topRightOpen : topRight) : (open ? topLeftOpen : topLeft);
                    break;
                default:
                    model = hingeRight ? middleRight : middleLeft;
                    break;
            }

            int closedYRot = ((int) facing.toYRot() + 90) % 360;
            int yRot = open ? (closedYRot + (hingeRight ? 270 : 90)) % 360 : closedYRot;

            return ConfiguredModel.builder().modelFile(model).rotationY(yRot).build();
        }, TallDoorBlock.POWERED);
    }

    private BlockModelBuilder door(String name, String model, ResourceLocation bottom, ResourceLocation top) {
        return models().withExistingParent(name,  "dungeonblocks:block/" + model)
                .texture("bottom", bottom)
                .texture("top", top);
    }

    public BlockModelBuilder doorBottomLeft(String name, ResourceLocation bottom, ResourceLocation top) {
        return door(name, "dungeon_door_bottom_left", bottom, top);
    }

    public BlockModelBuilder doorBottomLeftOpen(String name, ResourceLocation bottom, ResourceLocation top) {
        return door(name, "dungeon_door_bottom_left_open", bottom, top);
    }

    public BlockModelBuilder doorBottomRight(String name, ResourceLocation bottom, ResourceLocation top) {
        return door(name, "dungeon_door_bottom_right", bottom, top);
    }

    public BlockModelBuilder doorBottomRightOpen(String name, ResourceLocation bottom, ResourceLocation top) {
        return door(name, "dungeon_door_bottom_right_open", bottom, top);
    }

    public BlockModelBuilder doorTopLeft(String name, ResourceLocation bottom, ResourceLocation top) {
        return door(name, "dungeon_door_top_left", bottom, top);
    }

    public BlockModelBuilder doorTopLeftOpen(String name, ResourceLocation bottom, ResourceLocation top) {
        return door(name, "dungeon_door_top_left_open", bottom, top);
    }

    public BlockModelBuilder doorTopRight(String name, ResourceLocation bottom, ResourceLocation top) {
        return door(name, "dungeon_door_top_right", bottom, top);
    }

    public BlockModelBuilder doorTopRightOpen(String name, ResourceLocation bottom, ResourceLocation top) {
        return door(name, "dungeon_door_top_right_open", bottom, top);
    }

    public void heavyTrapDoorBlock(RegistryObject<Block> block, ResourceLocation texture, boolean orientable) {
        myTrapdoorBlockInternal((TrapDoorBlock)block.get(), modelName(block), texture, orientable);
    }

    private void myTrapdoorBlockInternal(TrapDoorBlock block, String baseName, ResourceLocation texture, boolean orientable) {
        ModelFile bottom = orientable ? myTrapdoorBottom(baseName + "_bottom", texture) : myTrapdoorBottom(baseName + "_bottom", texture);
        ModelFile top = orientable ? myTrapdoorTop(baseName + "_top", texture) : myTrapdoorTop(baseName + "_top", texture);
        ModelFile open = orientable ? myTrapdoorOpen(baseName + "_open", texture) : myTrapdoorOpen(baseName + "_open", texture);
        trapdoorBlock(block, bottom, top, open, orientable);
    }

    public BlockModelBuilder myTrapdoorBottom(String name, ResourceLocation texture) {
        return models().singleTexture(name, modLoc(ModelProvider.BLOCK_FOLDER + "/template_heavy_trapdoor_block_bottom"), "1", texture);
    }

    public BlockModelBuilder myTrapdoorTop(String name, ResourceLocation texture) {
        return models().singleTexture(name, modLoc(ModelProvider.BLOCK_FOLDER + "/template_heavy_trapdoor_block_top"), "1", texture);
    }

    public BlockModelBuilder myTrapdoorOpen(String name, ResourceLocation texture) {
        return models().singleTexture(name, modLoc(ModelProvider.BLOCK_FOLDER + "/template_heavy_trapdoor_block_open"), "1", texture);
    }

    public BlockModelBuilder twoTextures(String name, ResourceLocation parent,
                                         String textureKey1, ResourceLocation texture1,
                                         String textureKey2, ResourceLocation texture2) {
        return models().withExistingParent(name, parent)
                .texture(textureKey1, texture1)
                .texture(textureKey2, texture2);
    }

    private ResourceLocation key(Block block) {
        return ForgeRegistries.BLOCKS.getKey(block);
    }

    /*
     * this is based off of vanilla stairs, however, this method does not include SHAPE state,
     * so there are no state definitions generated for 'corner' blocks where two of the same block meet.
     */
    public void facingHalfBlock(FacingHalfBlock block, ModelFile model) { //}, ModelFile stairsInner, ModelFile stairsOuter) {
        getVariantBuilder(block)
                .forAllStatesExcept(state -> {
                    Direction facing = state.getValue(FacingHalfBlock.FACING);
                    Half half = state.getValue(FacingHalfBlock.HALF);
                    int yRot = 0;
                    if (facing != Direction.UP && facing != Direction.DOWN) {
                        // need to spin it around (models always face north by default instead of south)
                        yRot = (int) facing.getOpposite().toYRot();
                    }
                    yRot %= 360;
                    boolean uvlock = yRot != 0 || half == Half.BOTTOM; // Don't set uvlock for states that have no rotation
                    return ConfiguredModel.builder()
                            .modelFile(model)
                            .rotationX(half == Half.TOP ? 0 : -90)
                            .rotationY(yRot)
                            .uvLock(uvlock)
                            .build();
                }, StairBlock.WATERLOGGED);
    }

    /** A slab of a square brick, its sides, top and bottom all the brick's texture. */
    private void squareSlab(RegistryObject<SlabBlock> slab, String texture) {
        ResourceLocation tex = modLoc("block/" + texture);
        String name = slab.getId().getPath();
        slabBlock(slab.get(), models().slab(name, tex, tex, tex), models().slabTop(name + "_top", tex, tex, tex),
                new ModelFile.UncheckedModelFile(tex));
    }

    /** The carpet border's width in pixels, as tools/gen_carpet_textures.py draws it. */
    private static final int CARPET_BORDER = 4;
    /** How many borders a threadbare carpet has, as tools/gen_carpet_textures.py draws them. */
    private static final int WORN_BORDERS = 4;

    /**
     * A DungeonCarpetBlock, put together from pieces that its 144 states share. A block with carpet all
     * round shows its whole tile in one face. Any other has its top in nine cells, three rows of three:
     * each is border if it lies along an open side, and the tile's own piece if not.
     *
     * @param borders how many borders it has, one picked by position, so wear along a border does not repeat
     */
    private void carpet(RegistryObject<Block> block, int borders) {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get());
        String name = block.getId().getPath();
        // the sides and underside come first: their particle is the block's
        builder.part().modelFile(models().getBuilder(name + "_body").parent(once("template_carpet_body", this::carpetBody))
                .texture("side", modLoc("block/" + name + "_side"))).addModel().end();
        List<BooleanProperty> all = List.of(DungeonCarpetBlock.NORTH, DungeonCarpetBlock.EAST, DungeonCarpetBlock.SOUTH, DungeonCarpetBlock.WEST);
        for (int tile = 0; tile < PatternTileBlock.SPAN * PatternTileBlock.SPAN; tile++) {
            ResourceLocation field = modLoc("block/" + name + "_" + tile);
            var whole = builder.part().modelFile(models().getBuilder(name + "_" + tile).parent(once("template_carpet_top",
                            m -> carpetFace(m, 0, 0, 16, 16, 0, 0, "#field"))).texture("field", field)).addModel()
                    .condition(PatternTileBlock.TILE, tile);
            all.forEach(side -> whole.condition(side, true));
            whole.end();
            for (int cell = 0; cell < 9; cell++) {
                int row = cell / 3, col = cell % 3;
                ModelFile piece = models().getBuilder(name + "_" + tile + "_" + cell)
                        .parent(once("template_carpet_cell_" + cell, m -> carpetCell(m, row, col, 0, 0, "#field"))).texture("field", field);
                // where the sides it touches are joined and not all the rest are: once for each side that
                // may be the first of the rest to be open, so no two of these ever draw together
                List<BooleanProperty> near = carpetSides(row, col);
                List<BooleanProperty> rest = all.stream().filter(side -> !near.contains(side)).toList();
                for (int open = 0; open < rest.size(); open++) {
                    var part = builder.part().modelFile(piece).addModel().condition(PatternTileBlock.TILE, tile);
                    near.forEach(side -> part.condition(side, true));
                    rest.subList(0, open).forEach(side -> part.condition(side, true));
                    part.condition(rest.get(open), false).end();
                }
            }
        }
        for (int cell = 0; cell < 9; cell++) {
            int row = cell / 3, col = cell % 3;
            List<BooleanProperty> near = carpetSides(row, col);
            if (near.size() == 1) {
                carpetBorder(builder, name, borders, "border_" + cell, row, col, 0, 0).condition(near.get(0), false).end();
            } else if (near.size() == 2) {
                carpetBorder(builder, name, borders, "border_" + cell, row, col, 0, 0)
                        .condition(near.get(0), false).condition(near.get(1), false).end();
                // a corner only one border passes through carries that border on: cut from the strip's
                // middle, 8px along, where its motif falls the same
                carpetBorder(builder, name, borders, "border_" + cell + "_x", row, col, 8 * (1 - col), 0)
                        .condition(near.get(0), false).condition(near.get(1), true).end();
                carpetBorder(builder, name, borders, "border_" + cell + "_z", row, col, 0, 8 * (1 - row))
                        .condition(near.get(0), true).condition(near.get(1), false).end();
            }
        }
        // the item has no blockstate to put it together: the pattern's middle, bordered all round
        BlockModelBuilder item = models().withExistingParent(name + "_inventory", mcLoc("block/block"))
                .texture("particle", "#side").texture("side", modLoc("block/" + name + "_side"))
                .texture("field", modLoc("block/" + name + "_4")).texture("border", modLoc("block/" + name + "_border"));
        carpetBody(item);
        for (int cell = 0; cell < 9; cell++) {
            carpetCell(item, cell / 3, cell % 3, 0, 0, cell == 4 ? "#field" : "#border");
        }
    }

    /** The sides a cell of a carpet's top lies along: none, one, or north or south and then east or west. */
    private static List<BooleanProperty> carpetSides(int row, int col) {
        List<BooleanProperty> sides = new ArrayList<>();
        if (row != 1) {
            sides.add(row == 0 ? DungeonCarpetBlock.NORTH : DungeonCarpetBlock.SOUTH);
        }
        if (col != 1) {
            sides.add(col == 0 ? DungeonCarpetBlock.WEST : DungeonCarpetBlock.EAST);
        }
        return sides;
    }

    private MultiPartBlockStateBuilder.PartBuilder carpetBorder(MultiPartBlockStateBuilder builder, String name, int borders, String piece, int row, int col, int du, int dv) {
        var choice = builder.part();
        for (int i = 0; ; i++) {
            // an end that carries the border on repeats the strip's middle, so it takes the next one's
            int border = du == 0 && dv == 0 ? i : (i + 1) % borders;
            choice.modelFile(models().getBuilder(name + "_" + piece + (i == 0 ? "" : "_worn_" + i))
                    .parent(once("template_carpet_" + piece, m -> carpetCell(m, row, col, du, dv, "#border")))
                    .texture("border", modLoc("block/" + name + "_border" + (border == 0 ? "" : "_" + border))));
            if (i == borders - 1) {
                return choice.addModel();
            }
            choice = choice.nextModel();
        }
    }

    /** Everything but the top. */
    private void carpetBody(BlockModelBuilder model) {
        var body = model.texture("particle", "#side").element().from(0, 0, 0).to(16, 16, 16);
        for (Direction face : Direction.values()) {
            if (face != Direction.UP) {
                body.face(face).uvs(0, 0, 16, 16).texture("#side").cullface(face).end();
            }
        }
    }

    private static void carpetCell(BlockModelBuilder model, int row, int col, int du, int dv, String texture) {
        int[] cuts = {0, CARPET_BORDER, 16 - CARPET_BORDER, 16};
        carpetFace(model, cuts[col], cuts[row], cuts[col + 1], cuts[row + 1], du, dv, texture);
    }

    /** A piece of the top, its texture taken from where it lies or (du, dv) from there. */
    private static void carpetFace(BlockModelBuilder model, int x0, int z0, int x1, int z1, int du, int dv, String texture) {
        model.element().from(x0, 16, z0).to(x1, 16, z1).face(Direction.UP)
                .uvs(x0 + du, z0 + dv, x1 + du, z1 + dv).texture(texture).cullface(Direction.UP).end();
    }

    /** FacingBlock's FACING also has up and down; a shelf is never placed so, but if one is it looks east. */
    private static Direction[] shelfFacings(Direction facing) {
        return facing == Direction.EAST ? new Direction[] {Direction.EAST, Direction.UP, Direction.DOWN} : new Direction[] {facing};
    }

    /**
     * The library in one wood. The Blockbench models (and the scroll rack's) are each drawn in the wood of
     * the block that has their plain name, so the other wood's block is a child of it.
     */
    private void librarySet(ModBlocks.LibrarySet set) {
        String wood = set.wood();
        ResourceLocation planks = mcLoc("block/" + wood + "_planks");
        String bookcase = set.bookcase().getId().getPath(), cabinet = set.cabinet().getId().getPath();
        bookcase(set.bookcase());
        cabinet(set.cabinet(), bookcase);
        String ceiling = set.ceiling().getId().getPath();
        simpleBlock(set.ceiling().get(), models().cubeBottomTop(ceiling, planks, modLoc("block/" + ceiling), planks));
        panelling(set.panelling(), modLoc("block/" + bookcase + "_top"));
        panelledPillar(set.pillar(), modLoc("block/" + bookcase + "_top"));
        stackedPatternTiles(set.parquet());

        ModelFile coffer = inWood(set.coffer(), "book_coffer", "", planks);
        inWood(set.coffer(), "book_coffer", "_lid", planks);
        inWood(set.coffer(), "book_coffer", "_inventory", planks);
        horizontalBlock(set.coffer().get(), coffer);
        horizontalBlock(set.displayCase().get(), inWood(set.displayCase(), "display_case", "", planks));
        // the rack itself is hand-written in each wood, for ScrollRackModel's loader; its scrolls are shared
        inWood(set.scrollRack(), "scroll_rack", "_frame", planks);
        inWood(set.scrollRack(), "scroll_rack", "_item", planks);
        horizontalBlock(set.scrollRack().get(), models().getExistingFile(modLoc("block/" + set.scrollRack().getId().getPath())));
        ModelFile globe = inWood(set.globe(), "globe", "", planks);
        getVariantBuilder(set.globe().get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(globe).rotationY(yaw(state.getValue(LibraryPropBlock.FACING))).build(), LibraryPropBlock.WATERLOGGED);
        // the ladder's models face north, against a south wall, one for each place in a run
        getVariantBuilder(set.ladder().get()).forAllStatesExcept(state -> {
            boolean up = state.getValue(LibraryLadderBlock.UP), down = state.getValue(LibraryLadderBlock.DOWN);
            String place = up ? down ? "_middle" : "_bottom" : down ? "_top" : "_single";
            return ConfiguredModel.builder().modelFile(inWood(set.ladder(), "library_ladder", place, planks))
                    .rotationY(yaw(state.getValue(LadderBlock.FACING))).build();
        }, LadderBlock.WATERLOGGED);
    }

    /** The Blockbench model `original` + `part` for a block: that model itself, or a child of it in `planks`. */
    private ModelFile inWood(RegistryObject<Block> block, String original, String part, ResourceLocation planks) {
        String name = block.getId().getPath();
        if (name.equals(original)) {
            return models().getExistingFile(modLoc("block/" + original + part));
        }
        return models().withExistingParent(name + part, modLoc("block/" + original + part))
                .texture("wood", planks).texture("particle", planks);
    }

    /** The bookcase frame's width in pixels, as tools/gen_bookcase_textures.py draws it. */
    private static final int BOOKCASE_FRAME = 3;
    private static final int[] BOOKCASE_CUTS = {0, BOOKCASE_FRAME, 16 - BOOKCASE_FRAME, 16};

    /**
     * A GrandBookcaseBlock, put together from pieces: its 576 states share a few dozen small models,
     * where a whole model each took twenty times the memory. The front is nine cells, three rows of
     * three; each is books, or frame if it lies along a side that is not joined.
     */
    private void bookcase(RegistryObject<Block> block) {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get());
        String name = block.getId().getPath();
        caseFrame(builder, name);
        for (int layer = 0; layer < GrandBookcaseBlock.SPAN; layer++) {
            for (int column = 0; column < GrandBookcaseBlock.SPAN; column++) {
                caseFront(builder, name, name + "_" + layer + "_" + column,
                        Map.of(GrandBookcaseBlock.LAYER, layer, GrandBookcaseBlock.COLUMN, column));
            }
        }
        caseInventory(name, name, name + "_0_0");
    }

    /**
     * A LibraryCabinetBlock: the bookcase's frame round its shelves, and the doors LibraryCabinetRenderer
     * draws over them. The item has no renderer, so its model has the doors too, shut.
     */
    private void cabinet(RegistryObject<Block> block, String bookcase) {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(block.get());
        String name = block.getId().getPath();
        caseFrame(builder, bookcase);
        caseFront(builder, bookcase, name, Map.of());
        caseInventory(name, bookcase, name);
        BlockModelBuilder item = models().getBuilder(name + "_inventory");
        for (boolean left : new boolean[] {true, false}) {
            cabinetDoor(models().withExistingParent(name + "_door_" + (left ? "left" : "right"), mcLoc("block/block")), name, bookcase, left);
            cabinetDoor(item, name, bookcase, left);
        }
    }

    /** One door, shut, 1px proud of the front, with a brass pull; the renderer's hinge is its outer edge. */
    private void cabinetDoor(BlockModelBuilder model, String cabinet, String bookcase, boolean left) {
        model.texture("doors", modLoc("block/" + cabinet + "_doors")).texture("brass", modLoc("block/brass"));
        model.texture("particle", modLoc("block/" + bookcase + "_top"));
        int x = left ? 8 : 3, u = 11 - x; // the left door, seen from in front, is at the high end of x
        model.element().from(x, 3, -1).to(x + 5, 13, 0)
                .face(Direction.NORTH).uvs(u, 3, u + 5, 13).texture("#doors").end()
                .face(Direction.SOUTH).uvs(u + 5, 3, u, 13).texture("#doors").end()
                .face(Direction.EAST).uvs(7, 3, 8, 13).texture("#doors").end()
                .face(Direction.WEST).uvs(7, 3, 8, 13).texture("#doors").end()
                .face(Direction.UP).uvs(u, 3, u + 5, 4).texture("#doors").end()
                .face(Direction.DOWN).uvs(u, 12, u + 5, 13).texture("#doors").end().end();
        int pull = left ? 9 : 6;
        var brass = model.element().from(pull, 7, -2).to(pull + 1, 9, -1);
        for (Direction face : Direction.values()) {
            if (face != Direction.SOUTH) {
                brass.face(face).uvs(pull, 7, pull + 1, face.getAxis().isVertical() ? 8 : 9).texture("#brass").end();
            }
        }
        brass.end();
    }

    /** A PanellingBlock: a plain cube for each UP and DOWN, topped and bottomed with `end`, the bookcase's wood. */
    private void panelling(RegistryObject<Block> block, ResourceLocation end) {
        String name = block.getId().getPath();
        getVariantBuilder(block.get()).forAllStates(state -> {
            boolean up = state.getValue(PanellingBlock.UP), down = state.getValue(PanellingBlock.DOWN);
            String part = name + (up ? down ? "_middle" : "_bottom" : down ? "_top" : "_single");
            return ConfiguredModel.builder()
                    .modelFile(models().cubeColumn(part, modLoc("block/" + part), end)).build();
        });
    }

    /**
     * A LibraryTableBlock, a quarter at a time: the north-west one, for each of whether the table carries on
     * past its north and west sides, turned for the other three. Its textures are the desk's.
     */
    private void libraryTable(ModBlocks.WoodFurniture table) {
        String name = table.block().getId().getPath();
        MultiPartBlockStateBuilder builder = getMultipartBuilder(table.block().get());
        for (boolean north : new boolean[] {false, true}) {
            for (boolean west : new boolean[] {false, true}) {
                String part = north ? west ? "_middle" : "_west" : west ? "_north" : "_corner";
                BlockModelBuilder model = tableModel(name + part, table.wood());
                tableTop(model, 0, 0, 8, west ? 4 : 0, north ? 4 : 0, !north, !west, false);
                if (!north) {
                    tableRail(model, west ? 0 : 4, 2, 8, 3);
                }
                if (!west) {
                    tableRail(model, 2, north ? 0 : 4, 3, 8);
                }
                if (!north && !west) {
                    tableLeg(model, 1, 1);
                }
                for (Rotation turn : Rotation.values()) {
                    builder.part().modelFile(model).rotationY(turn.ordinal() * 90).addModel()
                            .condition(LibraryTableBlock.SIDES.get(turn.rotate(Direction.NORTH)), north)
                            .condition(LibraryTableBlock.SIDES.get(turn.rotate(Direction.WEST)), west).end();
                }
            }
        }
        // a table for one, whole, for the item
        BlockModelBuilder item = tableModel(name + "_inventory", table.wood());
        tableTop(item, 0, 0, 16, 0, 0, true, true, true);
        for (int near : new int[] {1, 12}) {
            tableLeg(item, near, 1);
            tableLeg(item, near, 12);
        }
        for (int near : new int[] {2, 13}) {
            tableRail(item, 4, near, 12, near + 1);
            tableRail(item, near, 4, near + 1, 12);
        }
    }

    private BlockModelBuilder tableModel(String name, String wood) {
        return models().withExistingParent(name, mcLoc("block/block"))
                .texture("wood", mcLoc("block/" + wood + "_planks")).texture("particle", mcLoc("block/" + wood + "_planks"))
                .texture("leg", mcLoc("block/stripped_" + wood + "_log")).texture("top", modLoc("block/" + wood + "_desk_top"));
    }

    /** A square of a table's top, its leather cut from (u, v), with the edges it needs. */
    private static void tableTop(BlockModelBuilder model, int x, int z, int size, int u, int v, boolean north, boolean west, boolean rest) {
        var top = model.element().from(x, 14, z).to(x + size, 16, z + size);
        top.face(Direction.UP).uvs(u, v, u + size, v + size).texture("#top").cullface(Direction.UP);
        top.face(Direction.DOWN).uvs(0, 0, size, size).texture("#wood");
        if (north) {
            top.face(Direction.NORTH).uvs(16 - size, 0, 16, 2).texture("#wood").cullface(Direction.NORTH);
        }
        if (west) {
            top.face(Direction.WEST).uvs(0, 0, size, 2).texture("#wood").cullface(Direction.WEST);
        }
        if (rest) {
            top.face(Direction.SOUTH).uvs(0, 0, size, 2).texture("#wood").cullface(Direction.SOUTH);
            top.face(Direction.EAST).uvs(0, 0, size, 2).texture("#wood").cullface(Direction.EAST);
        }
        top.end();
    }

    /** A rail under a table's top, 1px thick; its ends are always against a leg or the next rail. */
    private static void tableRail(BlockModelBuilder model, int x0, int z0, int x1, int z1) {
        boolean alongX = x1 - x0 > z1 - z0;
        int length = alongX ? x1 - x0 : z1 - z0;
        var rail = model.element().from(x0, 11, z0).to(x1, 14, z1);
        for (Direction d : alongX ? new Direction[] {Direction.NORTH, Direction.SOUTH} : new Direction[] {Direction.WEST, Direction.EAST}) {
            rail.face(d).uvs(0, 4, length, 7).texture("#wood");
        }
        rail.face(Direction.DOWN).uvs(0, 4, x1 - x0, 4 + z1 - z0).texture("#wood");
        rail.end();
    }

    private static void tableLeg(BlockModelBuilder model, int x, int z) {
        var leg = model.element().from(x, 0, z).to(x + 3, 14, z + 3);
        Direction.Plane.HORIZONTAL.forEach(d -> leg.face(d).uvs(6, 2, 9, 16).texture("#leg"));
        leg.face(Direction.DOWN).uvs(6, 6, 9, 9).texture("#leg").cullface(Direction.DOWN);
        leg.end();
    }

    /** A PanelledPillarBlock: a shaft, with the head and foot only where the pillar ends, their flats in `end`. */
    private void panelledPillar(RegistryObject<Block> block, ResourceLocation end) {
        String name = block.getId().getPath();
        getVariantBuilder(block.get()).forAllStatesExcept(state -> {
            boolean up = state.getValue(PanellingBlock.UP), down = state.getValue(PanellingBlock.DOWN);
            String part = name + (up ? down ? "_middle" : "_bottom" : down ? "_top" : "_single");
            ResourceLocation side = modLoc("block/" + part);
            BlockModelBuilder model = models().withExistingParent(part, mcLoc("block/block"))
                    .texture("side", side).texture("end", end).texture("particle", side);
            int foot = down ? 0 : 3, head = up ? 16 : 13;
            // the shaft's own ends are always hidden, by the head, the foot or the next block
            var shaft = model.element().from(2, foot, 2).to(14, head, 14);
            Direction.Plane.HORIZONTAL.forEach(d -> shaft.face(d).uvs(2, 16 - head, 14, 16 - foot).texture("#side"));
            shaft.end();
            if (!up) {
                pillarEnd(model, 13);
            }
            if (!down) {
                pillarEnd(model, 0);
            }
            return ConfiguredModel.builder().modelFile(model).build();
        }, PanelledPillarBlock.WATERLOGGED);
    }

    /** A pillar's head or foot: 3px deep and as wide as the block. */
    private static void pillarEnd(BlockModelBuilder model, int y) {
        var slab = model.element().from(0, y, 0).to(16, y + 3, 16);
        Direction.Plane.HORIZONTAL.forEach(d -> slab.face(d).uvs(0, 13 - y, 16, 16 - y).texture("#side").cullface(d));
        var top = slab.face(Direction.UP).uvs(0, 0, 16, 16).texture("#end");
        var bottom = slab.face(Direction.DOWN).uvs(0, 0, 16, 16).texture("#end");
        if (y == 0) {
            bottom.cullface(Direction.DOWN);
        } else {
            top.cullface(Direction.UP);
        }
        slab.end();
    }

    /** The frame of a JoinedCaseBlock, and its ends and back: `bookcase`'s models, for every kind of case in its wood. */
    private void caseFrame(MultiPartBlockStateBuilder builder, String bookcase) {
        // the carcass: a band of the ends and back per row, the outer two with the cornice or plinth, or
        // plain where the case carries on. The middle comes first: its particle is the block's.
        casePart(builder, casePiece(bookcase, "body", m -> caseBody(m, 1, false)), Map.of());
        for (int row : new int[] {0, 2}) {
            BooleanProperty joined = row == 0 ? JoinedCaseBlock.UP : JoinedCaseBlock.DOWN;
            String end = row == 0 ? "top" : "bottom";
            casePart(builder, casePiece(bookcase, "body_" + end, m -> caseBody(m, row, false)), Map.of(joined, true));
            casePart(builder, casePiece(bookcase, "rail_" + end, m -> {
                caseBody(m, row, true);
                for (int col = 0; col < 3; col++) {
                    caseCell(m, row, col, "#frame", 0);
                }
            }), Map.of(joined, false));
        }
        // the uprights; one running on past this block is cut from its middle, 8px along
        for (int col : new int[] {0, 2}) {
            BooleanProperty joined = col == 0 ? JoinedCaseBlock.LEFT : JoinedCaseBlock.RIGHT;
            String post = col == 0 ? "post_left" : "post_right";
            casePart(builder, casePiece(bookcase, post, m -> caseCell(m, 1, col, "#frame", 0)), Map.of(joined, false));
            casePart(builder, casePiece(bookcase, post + "_top", m -> caseCell(m, 0, col, "#frame", 8)),
                    Map.of(joined, false, JoinedCaseBlock.UP, true));
            casePart(builder, casePiece(bookcase, post + "_bottom", m -> caseCell(m, 2, col, "#frame", -8)),
                    Map.of(joined, false, JoinedCaseBlock.DOWN, true));
        }
    }

    /** What a case holds, one texture of it, a cell at a time so the frame can take the cells it needs. */
    private void caseFront(MultiPartBlockStateBuilder builder, String bookcase, String front, Map<? extends Property<?>, ? extends Comparable<?>> when) {
        for (int cell = 0; cell < 9; cell++) {
            int row = cell / 3, col = cell % 3;
            Map<Property<?>, Comparable<?>> here = new HashMap<>(when);
            if (row != 1) {
                here.put(row == 0 ? JoinedCaseBlock.UP : JoinedCaseBlock.DOWN, true);
            }
            if (col != 1) {
                here.put(col == 0 ? JoinedCaseBlock.LEFT : JoinedCaseBlock.RIGHT, true);
            }
            casePart(builder, models().getBuilder(front + "_" + cell)
                    .parent(once("template_bookcase_books_" + cell, m -> caseCell(m, row, col, "#books", 0)))
                    .texture("books", modLoc("block/" + front))
                    .texture("particle", modLoc("block/" + bookcase + "_top")), here);
        }
    }

    /** The item has no blockstate to put it together, so one whole case, framed all round. */
    private void caseInventory(String name, String bookcase, String front) {
        BlockModelBuilder whole = caseTextures(models().withExistingParent(name + "_inventory", mcLoc("block/block")), bookcase)
                .texture("books", modLoc("block/" + front));
        for (int row = 0; row < 3; row++) {
            caseBody(whole, row, row != 1);
            for (int col = 0; col < 3; col++) {
                caseCell(whole, row, col, row == 1 && col == 1 ? "#books" : "#frame", 0);
            }
        }
    }

    private ModelFile casePiece(String bookcase, String piece, java.util.function.Consumer<BlockModelBuilder> draw) {
        return once(bookcase + "_" + piece, m -> draw.accept(caseTextures(m, bookcase)));
    }

    /** The block model `name`, drawn the first time it is asked for and shared after that. */
    private ModelFile once(String name, java.util.function.Consumer<BlockModelBuilder> draw) {
        BlockModelBuilder built = models().generatedModels.get(modLoc("block/" + name));
        if (built == null) {
            built = models().withExistingParent(name, mcLoc("block/block"));
            draw.accept(built);
        }
        return built;
    }

    private BlockModelBuilder caseTextures(BlockModelBuilder model, String bookcase) {
        return model.texture("frame", modLoc("block/" + bookcase + "_frame"))
                .texture("side", modLoc("block/" + bookcase + "_side"))
                .texture("top", modLoc("block/" + bookcase + "_top"))
                .texture("particle", "#top");
    }

    /** One row of the ends and back, with the top or bottom of the case for the outer rows. */
    private static BlockModelBuilder caseBody(BlockModelBuilder model, int row, boolean rail) {
        int v0 = BOOKCASE_CUTS[row], v1 = BOOKCASE_CUTS[row + 1];
        var body = model.element().from(0, 16 - v1, 0).to(16, 16 - v0, 16);
        for (Direction face : new Direction[] {Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            body.face(face).uvs(0, v0, 16, v1).texture(rail ? "#frame" : "#side").cullface(face).end();
        }
        if (row != 1) {
            Direction face = row == 0 ? Direction.UP : Direction.DOWN;
            body.face(face).uvs(0, 0, 16, 16).texture("#top").cullface(face).end();
        }
        return model;
    }

    /** One cell of the front, facing north: columns run to the right as seen from in front. */
    private static BlockModelBuilder caseCell(BlockModelBuilder model, int row, int col, String texture, int dv) {
        int u0 = BOOKCASE_CUTS[col], u1 = BOOKCASE_CUTS[col + 1], v0 = BOOKCASE_CUTS[row], v1 = BOOKCASE_CUTS[row + 1];
        model.element().from(16 - u1, 16 - v1, 0).to(16 - u0, 16 - v0, 0).face(Direction.NORTH)
                .uvs(u0, v0 + dv, u1, v1 + dv).texture(texture).cullface(Direction.NORTH).end();
        return model;
    }

    /** Draws `model` on a case in the states `when` describes, turned to each FACING. */
    private static void casePart(MultiPartBlockStateBuilder builder, ModelFile model, Map<? extends Property<?>, ? extends Comparable<?>> when) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            var part = builder.part().modelFile(model).rotationY(yaw(facing)).addModel()
                    .condition(JoinedCaseBlock.FACING, facing);
            // in the block's own order, so every datagen run writes the same file
            for (Property<?> property : List.of(GrandBookcaseBlock.LAYER, GrandBookcaseBlock.COLUMN,
                    JoinedCaseBlock.LEFT, JoinedCaseBlock.RIGHT, JoinedCaseBlock.UP, JoinedCaseBlock.DOWN)) {
                if (when.containsKey(property)) {
                    condition(part, property, when.get(property));
                }
            }
            part.end();
        }
    }

    private static <T extends Comparable<T>> void condition(MultiPartBlockStateBuilder.PartBuilder part, Property<T> property, Comparable<?> value) {
        part.condition(property, property.getValueClass().cast(value));
    }

    /**
     * The gnarled root: a core and an arm per joined side, the arm modelled pointing north and
     * turned as vanilla's chorus plant turns its side (hand-written models in main resources).
     */
    private void gnarledRoot() {
        ModelFile core = models().getExistingFile(modLoc("block/gnarled_root_core"));
        ModelFile side = models().getExistingFile(modLoc("block/gnarled_root_side"));
        MultiPartBlockStateBuilder builder = getMultipartBuilder(ModBlocks.GNARLED_ROOT.get());
        builder.part().modelFile(core).addModel().end();
        // in Direction order, so every datagen run writes the parts in the same order
        for (Direction direction : Direction.values()) {
            int x = direction == Direction.UP ? 270 : direction == Direction.DOWN ? 90 : 0;
            int y = direction.getAxis().isHorizontal() ? (int) direction.toYRot() + 180 : 0;
            builder.part().modelFile(side).rotationX(x).rotationY(y % 360).addModel()
                    .condition(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), true).end();
        }
    }
}
