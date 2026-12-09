package numenology.block;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;

import net.minecraft.block.*;
import net.minecraft.block.WoodType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.TallBlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

import numenology.Numenology;
import numenology.block.custom.*;
import numenology.nodes.NumenNodeBlock;
import numenology.world.gen.NumenTreeGrower;
import numenology.world.gen.UmbraTreeGrower;
import numenology.world.gen.LumenTreeGrower;

public class ModBlocks {

    // ======================
    // ORES & SPECIAL BLOCKS
    // ======================

    public static final Block NUMEN_ORE = registerBlock("numen_ore",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f, 3.0f).requiresTool()));

    public static final Block DEEPSLATE_NUMEN_ORE = registerBlock("deepslate_numen_ore",
            new Block(FabricBlockSettings.copyOf(Blocks.DEEPSLATE).strength(4.5f, 3.0f).requiresTool()));

    public static final Block NUMEN_CLUSTER = registerBlock("numen_cluster",
            new NumenClusterBlock(FabricBlockSettings.copyOf(Blocks.STONE)
                    .strength(3.0f, 3.0f)
                    .sounds(BlockSoundGroup.AMETHYST_CLUSTER)
                    .nonOpaque()
                    .luminance(state -> 7)));

    public static final Block AROMA_OIL_BLOCK = registerBlockWithoutItem("aroma_oil_block",
            new AromaOilBlock(FabricBlockSettings.create().noCollision().nonOpaque().dropsNothing().replaceable()));

    public static final Block TURQUOISE_BUSH = registerBlock("turquoise_bush",
            new TurquoiseBushBlock(FabricBlockSettings.copyOf(Blocks.AZALEA).nonOpaque()));

    public static final Block NUMEN_NODE = registerBlock("numen_node",
            new NumenNodeBlock(AbstractBlock.Settings.create().strength(-1.0f).nonOpaque().noCollision().luminance(state -> 12)));

    public static final Block NUMEN_CRUCIBLE = registerBlock("numen_crucible",
            new NumenCrucibleBlock(FabricBlockSettings.copyOf(Blocks.CAULDRON).strength(2.5f).nonOpaque()));

    // ======================
    // MAGNETITE ANOMALY
    // ======================

    // Почва появляется на месте травы/земли при магнитной аномалии
    public static final Block MAGNETITE_SOIL = registerBlock("magnetite_soil",
            new Block(FabricBlockSettings.copyOf(Blocks.DIRT).strength(0.7f)));

    // Порода появляется на месте камня/булыжника
    public static final Block MAGNETITE_ROCK = registerBlock("magnetite_rock",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f, 3.0f).requiresTool()));

    // ======================
    // GRAVITON ANOMALY
    // ======================

    // 🌀 Гравитин: спрессованное вещество с коллапсом полей Нумена.
    // Сам по себе не выпадает — только «Гравитиновая частица».
    public static final Block GRAVITIN = registerBlock("gravitin",
            new Block(FabricBlockSettings.copyOf(Blocks.DEEPSLATE).strength(4.0f, 6.0f).requiresTool()));

    // 🌀 Спрессованная порода: остаётся на месте гравитина после отступления аномалии
    public static final Block COMPRESSED_ROCK = registerBlock("compressed_rock",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f, 3.0f).requiresTool()));

    // ======================
    // HEMATITE
    // ======================

    public static final Block HEMATITE_BLOCK = registerBlock("hematite_block",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f).requiresTool()));

    public static final Block HEMATITE_SLAB = registerBlock("hematite_slab",
            new SlabBlock(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f).requiresTool()));

    public static final Block HEMATITE_STAIRS = registerBlock("hematite_stairs",
            new StairsBlock(HEMATITE_BLOCK.getDefaultState(), FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f).requiresTool()));

    public static final Block HEMATITE_BRICKS = registerBlock("hematite_bricks",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f).requiresTool()));

    public static final Block HEMATITE_BRICK_SLAB = registerBlock("hematite_brick_slab",
            new SlabBlock(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f).requiresTool()));

    public static final Block HEMATITE_BRICK_STAIRS = registerBlock("hematite_brick_stairs",
            new StairsBlock(HEMATITE_BRICKS.getDefaultState(), FabricBlockSettings.copyOf(Blocks.STONE).strength(3.0f).requiresTool()));

    public static final Block HEMATITE_WALL = registerBlock("hematite_wall",
            new WallBlock(FabricBlockSettings.copyOf(HEMATITE_BLOCK)));

    public static final Block HEMATITE_BRICK_WALL = registerBlock("hematite_brick_wall",
            new WallBlock(FabricBlockSettings.copyOf(HEMATITE_BRICKS)));

    // ======================
    // NUMEN STONE & BRICKS
    // ======================

    public static final Block NUMEN_STONE = registerBlock("numen_stone",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.5f).requiresTool()));

    public static final Block NUMEN_STONE_SLAB = registerBlock("numen_stone_slab",
            new SlabBlock(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.5f).requiresTool()));

    public static final Block NUMEN_STONE_STAIRS = registerBlock("numen_stone_stairs",
            new StairsBlock(NUMEN_STONE.getDefaultState(), FabricBlockSettings.copyOf(Blocks.STONE).strength(3.5f).requiresTool()));

    public static final Block NUMEN_BRICKS = registerBlock("numen_bricks",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.5f).requiresTool()));

    public static final Block NUMEN_BRICK_SLAB = registerBlock("numen_brick_slab",
            new SlabBlock(FabricBlockSettings.copyOf(Blocks.STONE).strength(3.5f).requiresTool()));

    public static final Block NUMEN_BRICK_STAIRS = registerBlock("numen_brick_stairs",
            new StairsBlock(NUMEN_BRICKS.getDefaultState(), FabricBlockSettings.copyOf(Blocks.STONE).strength(3.5f).requiresTool()));

    public static final Block NUMEN_STONE_WALL = registerBlock("numen_stone_wall",
            new WallBlock(FabricBlockSettings.copyOf(NUMEN_STONE)));

    public static final Block NUMEN_BRICK_WALL = registerBlock("numen_brick_wall",
            new WallBlock(FabricBlockSettings.copyOf(NUMEN_BRICKS)));

    public static final Block NUMEN_STEEL_BLOCK = registerBlock("numen_steel_block",
            new Block(AbstractBlock.Settings.create().strength(3.5f).requiresTool()));

    public static final Block RUNIC_NUMEN_BRICKS = registerBlock("runic_numen_bricks",
            new Block(AbstractBlock.Settings.create().strength(5.0f).requiresTool().luminance(state -> 5)));

    // ======================
    // WORKSTATIONS & BLOCKS
    // ======================

    public static final Block CANVAS_BED = registerBlock("canvas_bed",
            new CanvasBedBlock(FabricBlockSettings.copyOf(Blocks.WHITE_BED).nonOpaque()));

    public static final Block HEATING_STATION = registerBlock("heating_station",
            new HeatingStationBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));

    public static final Block DISTILLATION_STILL = registerBlock("distillation_still",
            new DistillationStillBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));

    public static final Block COOLING_COIL = registerBlock("cooling_coil",
            new CoolingCoilBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));

    public static final Block DRAIN_TAP = registerBlock("drain_tap",
            new DrainTapBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));

    public static final Block ALCHEMICAL_PIPE = registerBlock("alchemical_pipe",
            new AlchemicalPipeBlock(FabricBlockSettings.copyOf(Blocks.COPPER_BLOCK).nonOpaque()));

    public static final Block RUNIC_TABLE = registerBlock("runic_table",
            new RunicTableBlock(AbstractBlock.Settings.create().nonOpaque().strength(2.5f).requiresTool().sounds(BlockSoundGroup.STONE)));

    public static final Block NUMEN_SMELTERY = registerBlock("numen_smeltery",
            new NumenSmelteryBlock(AbstractBlock.Settings.create().strength(4.0f).requiresTool().sounds(BlockSoundGroup.STONE)));

    public static final Block DRYING_TABLE = registerBlock("drying_table",
            new DryingTableBlock(AbstractBlock.Settings.create().nonOpaque().strength(2.5f).requiresTool().sounds(BlockSoundGroup.STONE).luminance(state -> 10)));

    public static final Block MAGNETIC_MIXER = registerBlock("magnetic_mixer",
            new MagneticMixerBlock(AbstractBlock.Settings.create().nonOpaque().strength(2.5f).requiresTool().sounds(BlockSoundGroup.WOOD)));

    public static final Block FERMENTATION_BARREL = registerBlock("fermentation_barrel",
            new FermentationBarrelBlock(AbstractBlock.Settings.create().nonOpaque().strength(2.5f).requiresTool().sounds(BlockSoundGroup.WOOD)));

    public static final Block PRESS_PLATFORM = registerBlock("press_platform",
            new PressPlatformBlock(AbstractBlock.Settings.create().nonOpaque().strength(3.0f).requiresTool().sounds(BlockSoundGroup.STONE)));

    public static final Block PRESS_DRIVE = registerBlock("press_drive",
            new PressDriveBlock(AbstractBlock.Settings.create().nonOpaque().strength(4.0f).requiresTool().sounds(BlockSoundGroup.METAL)));

    public static final Block NUMEN_GLASS = registerBlock("numen_glass",
            new GlassBlock(AbstractBlock.Settings.create().strength(0.3f).nonOpaque()));

    public static final Block RESEARCH_TABLE = registerBlock("research_table",
            new ResearchTableBlock(FabricBlockSettings.copyOf(Blocks.CAULDRON).strength(2.5f).sounds(BlockSoundGroup.WOOD)));

    // Артефакторий: сетка 3×3, смолы и заряд Нумена.
    public static final Block NUMENOLOGISTS_WORKBENCH = registerBlock("numenologists_workbench",
            new NumenologistsWorkbenchBlock(AbstractBlock.Settings.create()
                    .strength(2.5f)
                    .sounds(BlockSoundGroup.WOOD)
                    .nonOpaque()));

    // ======================
    // NUMEN WOOD
    // ======================

    public static final Block NUMEN_SAPLING = registerBlock("numen_sapling",
            new SaplingBlock(new NumenTreeGrower(), FabricBlockSettings.copyOf(Blocks.BIRCH_SAPLING)));

    public static final Block NUMEN_LOG = registerBlock("numen_log",
            new NumenLogBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_LOG)));

    public static final Block NUMEN_RESIN_LOG = registerBlock("numen_resin_log",
            new NumenLogBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_LOG)));

    public static final Block STRIPPED_NUMEN_LOG = registerBlock("stripped_numen_log",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.STRIPPED_BIRCH_LOG)));

    public static final Block NUMEN_LEAVES = registerBlock("numen_leaves",
            new LeavesBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_LEAVES).ticksRandomly().nonOpaque()));

    public static final Block NUMEN_PLANKS = registerBlock("numen_planks",
            new Block(FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS)));

    public static final Block NUMEN_SLAB = registerBlock("numen_slab",
            new SlabBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS)));

    public static final Block NUMEN_STAIRS = registerBlock("numen_stairs",
            new StairsBlock(NUMEN_PLANKS.getDefaultState(), FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS)));

    public static final Block NUMEN_FENCE = registerBlock("numen_fence",
            new FenceBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS)));

    public static final Block NUMEN_FENCE_GATE = registerBlock("numen_fence_gate",
            new FenceGateBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS), WoodType.BIRCH));

    public static final Block NUMEN_DOOR = registerBlock("numen_door",
            new DoorBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_DOOR).nonOpaque(), BlockSetType.BIRCH));

    // ======================
    // UMBRA WOOD
    // ======================

    public static final Block UMBRA_SAPLING = registerBlock("umbra_sapling",
            new SaplingBlock(new UmbraTreeGrower(), FabricBlockSettings.copyOf(Blocks.OAK_SAPLING)));

    public static final Block UMBRA_LOG = registerBlock("umbra_log",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.OAK_LOG)));

    public static final Block UMBRA_RESIN_LOG = registerBlock("umbra_resin_log",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.OAK_LOG).strength(3.0f)));

    public static final Block STRIPPED_UMBRA_LOG = registerBlock("stripped_umbra_log",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.STRIPPED_OAK_LOG)));

    public static final Block UMBRA_LEAVES = registerBlock("umbra_leaves",
            new UmbraLeavesBlock(FabricBlockSettings.copyOf(Blocks.OAK_LEAVES).ticksRandomly().nonOpaque()));

    public static final Block UMBRA_PLANKS = registerBlock("umbra_planks",
            new Block(FabricBlockSettings.copyOf(Blocks.OAK_PLANKS)));

    public static final Block UMBRA_SLAB = registerBlock("umbra_slab",
            new SlabBlock(FabricBlockSettings.copyOf(Blocks.OAK_PLANKS)));

    public static final Block UMBRA_STAIRS = registerBlock("umbra_stairs",
            new StairsBlock(UMBRA_PLANKS.getDefaultState(), FabricBlockSettings.copyOf(Blocks.OAK_PLANKS)));

    public static final Block UMBRA_FENCE = registerBlock("umbra_fence",
            new FenceBlock(FabricBlockSettings.copyOf(Blocks.OAK_PLANKS)));

    public static final Block UMBRA_FENCE_GATE = registerBlock("umbra_fence_gate",
            new FenceGateBlock(FabricBlockSettings.copyOf(Blocks.OAK_PLANKS), WoodType.OAK));

    public static final Block UMBRA_DOOR = registerBlock("umbra_door",
            new DoorBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_DOOR).nonOpaque(), BlockSetType.BIRCH));

    // ======================
    // LUMEN WOOD
    // ======================

    public static final Block LUMEN_SAPLING = registerBlock("lumen_sapling",
            new SaplingBlock(new LumenTreeGrower(), FabricBlockSettings.copyOf(Blocks.BIRCH_SAPLING)));

    public static final Block LUMEN_LOG = registerBlock("lumen_log",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_LOG)));

    public static final Block LUMEN_RESIN_LOG = registerBlock("lumen_resin_log",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_LOG)));

    public static final Block STRIPPED_LUMEN_LOG = registerBlock("stripped_lumen_log",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.STRIPPED_BIRCH_LOG)));

    public static final Block LUMEN_LEAVES = registerBlock("lumen_leaves",
            new LeavesBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_LEAVES).ticksRandomly().nonOpaque().luminance(state -> 7)));

    public static final Block LUMEN_PLANKS = registerBlock("lumen_planks",
            new Block(FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS)));

    public static final Block LUMEN_SLAB = registerBlock("lumen_slab",
            new SlabBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS)));

    public static final Block LUMEN_STAIRS = registerBlock("lumen_stairs",
            new StairsBlock(LUMEN_PLANKS.getDefaultState(), FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS)));

    public static final Block LUMEN_FENCE = registerBlock("lumen_fence",
            new FenceBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS)));

    public static final Block LUMEN_FENCE_GATE = registerBlock("lumen_fence_gate",
            new FenceGateBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_PLANKS), WoodType.BIRCH));

    public static final Block LUMEN_DOOR = registerBlock("lumen_door",
            new DoorBlock(FabricBlockSettings.copyOf(Blocks.BIRCH_DOOR).nonOpaque(), BlockSetType.BIRCH));

    // ======================
    // INITIALIZATION
    // ======================

    public static void registerModBlocks() {
        Numenology.LOGGER.info("Registering ModBlocks for " + Numenology.MOD_ID);
    }

    private static Block registerBlock(String name, Block block) {
        Identifier id = new Identifier(Numenology.MOD_ID, name);
        Block registered = Registry.register(Registries.BLOCK, id, block);

        if (block instanceof DoorBlock) {
            Registry.register(Registries.ITEM, id,
                    new TallBlockItem(registered, new FabricItemSettings()));
        } else {
            Registry.register(Registries.ITEM, id,
                    new BlockItem(registered, new FabricItemSettings()));
        }

        return registered;
    }

    private static Block registerBlockWithoutItem(String name, Block block) {
        return Registry.register(Registries.BLOCK, new Identifier(Numenology.MOD_ID, name), block);
    }
}