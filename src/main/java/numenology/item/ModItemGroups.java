package numenology.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import numenology.Numenology;
import numenology.block.ModBlocks;

public class  ModItemGroups {

    public static final ItemGroup NUMENOLOGY_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(Numenology.MOD_ID, "numenology"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ModItems.NUMEN_ITEM_GROUP))
                    .displayName(Text.translatable("itemgroup.numenology"))
                    .entries((context, entries) -> {

                        //Base
                        entries.add(ModItems.NUMEN_CODEX);
                        entries.add(ModItems.SCRIBER_TOOLS);
                        entries.add(ModItems.RESEARCH_NOTE);

                        //Ore
                        entries.add(ModBlocks.NUMEN_ORE);
                        entries.add(ModBlocks.DEEPSLATE_NUMEN_ORE);
                        entries.add(ModBlocks.NUMEN_CLUSTER);


                        //Materials
                        entries.add(ModItems.NUMEN_RESIN);
                        entries.add(ModItems.UMBRA_RESIN);
                        entries.add(ModItems.LUMEN_RESIN);
                        entries.add(ModItems.NUMEN_RESIN_SOLUTION);
                        entries.add(ModItems.UMBRA_RESIN_SOLUTION);
                        entries.add(ModItems.LUMEN_RESIN_SOLUTION);
                        entries.add(ModItems.HARDENED_IRON_INGOT);
                        entries.add(ModItems.IRON_PLATE);
                        entries.add(ModItems.COPPER_PLATE);
                        entries.add(ModItems.COPPER_TUBE);
                        entries.add(ModItems.COPPER_TANK);
                        entries.add(ModItems.MAGNETITE_CHUNK);
                        entries.add(ModItems.MAGNETITE_PLATE);
                        entries.add(ModItems.MAGNETITE_SPHERE);
                        entries.add(ModItems.LAMELLAR_PLATE);
                        entries.add(ModItems.CANVAS_FABRIC);
                        entries.add(ModItems.IMBUED_LEATHER);
                        entries.add(ModItems.NUMEN_FABRIC);
                        entries.add(ModItems.NUMEN_STEEL_INGOT);
                        entries.add(ModItems.SUPERCONDUCTOR);
                        entries.add(ModItems.SUPERCONDUCTOR_PLATE);
                        entries.add(ModItems.SUPERCONDUCTOR_TUBE);
                        entries.add(ModItems.AURAMORESIN);
                        entries.add(ModItems.GRAVITIN_COMPOSITE);
                        entries.add(ModBlocks.NUMEN_STEEL_BLOCK);
                        entries.add(ModBlocks.NUMEN_GLASS);
                        entries.add(ModItems.FOCUSING_LENS);
                        entries.add(ModItems.SLAG);

                        //WorkStation
                        entries.add(ModBlocks.CANVAS_BED);
                        entries.add(ModBlocks.RESEARCH_TABLE);
                        entries.add(ModBlocks.DRYING_TABLE);
                        entries.add(ModBlocks.PRESS_DRIVE);
                        entries.add(ModBlocks.PRESS_PLATFORM);
                        entries.add(ModBlocks.NUMEN_CRUCIBLE);
                        entries.add(ModBlocks.NUMEN_SMELTERY);
                        entries.add(ModBlocks.FERMENTATION_BARREL);
                        entries.add(ModBlocks.HEATING_STATION);
                        entries.add(ModBlocks.DISTILLATION_STILL);
                        entries.add(ModBlocks.COOLING_COIL);
                        entries.add(ModBlocks.ALCHEMICAL_PIPE);
                        entries.add(ModBlocks.DRAIN_TAP);
                        entries.add(ModBlocks.MAGNETIC_MIXER);
                        entries.add(ModBlocks.RUNIC_TABLE);
                        entries.add(ModBlocks.NUMENOLOGISTS_WORKBENCH);


                        //PressBlock
                        entries.add(ModItems.HEMATITE_PRESS_HEAD);
                        entries.add(ModItems.IRON_PRESS_HEAD);
                        entries.add(ModItems.TUBE_MOLD);
                        entries.add(ModItems.PLATE_MOLD);

                        //Accessories and Tools
                        entries.add(ModItems.NUMEN_ACCUMULATOR);
                        entries.add(ModItems.DUFFEL_BAG);
                        entries.add(ModItems.GARDEN_BAG);
                        entries.add(ModItems.NUMENOMETER);
                        entries.add(ModItems.MONOCULAR);
                        entries.add(ModItems.FOCUSING_GAUNTLET);
                        entries.add(ModItems.ORE_RESONATOR);
                        entries.add(ModItems.JEWELERY_CHISEL);
                        entries.add(ModItems.JEWELERY_HAMMER);
                        entries.add(ModItems.JEWELERY_PLIERS);
                        entries.add(ModItems.JEWELERY_TOOLS);
                        entries.add(ModItems.CUTTING_TOOLS);

                        //Weapon and Tools
                        entries.add(ModItems.ICE_AXE);
                        entries.add(ModItems.NUMEN_SWORD);
                        entries.add(ModItems.NUMEN_SHOVEL);
                        entries.add(ModItems.NUMEN_PICKAXE);
                        entries.add(ModItems.NUMEN_AXE);
                        entries.add(ModItems.NUMEN_HOE);


                        //Armor
                        entries.add(ModItems.NUMEN_STEEL_HELMET);
                        entries.add(ModItems.NUMEN_STEEL_CHESTPLATE);
                        entries.add(ModItems.NUMEN_STEEL_LEGGINGS);
                        entries.add(ModItems.NUMEN_STEEL_BOOTS);
                        entries.add(ModItems.LAMELLAR_HELMET);
                        entries.add(ModItems.LAMELLAR_CHESTPLATE);
                        entries.add(ModItems.LAMELLAR_LEGGINGS);
                        entries.add(ModItems.LAMELLAR_BOOTS);
                        entries.add(ModItems.IRON_LINING);
                        entries.add(ModItems.RADIATOR_BACKPACK);

                        //Food
                        entries.add(ModItems.TURQUOISE_BERRIES);
                        entries.add(ModItems.JAM_JAR);
                        entries.add(ModItems.TURQUOISE_JAM);
                        entries.add(ModItems.BERRIES_JAM);
                        entries.add(ModItems.TURQUOISE_JAM_SANDWICH);
                        entries.add(ModItems.JAM_SANDWICH);


                        //Flora
                        entries.add(ModBlocks.NUMEN_SAPLING);
                        entries.add(ModBlocks.UMBRA_SAPLING);
                        entries.add(ModBlocks.LUMEN_SAPLING);
                        entries.add(ModBlocks.NUMEN_LOG);
                        entries.add(ModBlocks.NUMEN_RESIN_LOG);
                        entries.add(ModBlocks.STRIPPED_NUMEN_LOG);
                        entries.add(ModBlocks.UMBRA_LOG);
                        entries.add(ModBlocks.UMBRA_RESIN_LOG);
                        entries.add(ModBlocks.STRIPPED_UMBRA_LOG);
                        entries.add(ModBlocks.LUMEN_LOG);
                        entries.add(ModBlocks.LUMEN_RESIN_LOG);
                        entries.add(ModBlocks.STRIPPED_LUMEN_LOG);
                        entries.add(ModBlocks.NUMEN_LEAVES);
                        entries.add(ModBlocks.UMBRA_LEAVES);
                        entries.add(ModBlocks.LUMEN_LEAVES);
                        entries.add(ModBlocks.TURQUOISE_BUSH);

                        //Wood Planks
                        entries.add(ModBlocks.NUMEN_PLANKS);
                        entries.add(ModBlocks.NUMEN_SLAB);
                        entries.add(ModBlocks.NUMEN_STAIRS);
                        entries.add(ModBlocks.NUMEN_FENCE);
                        entries.add(ModBlocks.NUMEN_FENCE_GATE);
                        entries.add(ModBlocks.NUMEN_DOOR);
                        entries.add(ModItems.NUMEN_BOAT);

                        entries.add(ModBlocks.UMBRA_PLANKS);
                        entries.add(ModBlocks.UMBRA_SLAB);
                        entries.add(ModBlocks.UMBRA_STAIRS);
                        entries.add(ModBlocks.UMBRA_FENCE);
                        entries.add(ModBlocks.UMBRA_FENCE_GATE);
                        entries.add(ModBlocks.UMBRA_DOOR);
                        entries.add(ModItems.UMBRA_BOAT);

                        entries.add(ModBlocks.LUMEN_PLANKS);
                        entries.add(ModBlocks.LUMEN_SLAB);
                        entries.add(ModBlocks.LUMEN_STAIRS);
                        entries.add(ModBlocks.LUMEN_FENCE);
                        entries.add(ModBlocks.LUMEN_FENCE_GATE);
                        entries.add(ModBlocks.LUMEN_DOOR);
                        entries.add(ModItems.LUMEN_BOAT);


                        //Hematite
                        entries.add(ModBlocks.HEMATITE_BLOCK);
                        entries.add(ModBlocks.HEMATITE_SLAB);
                        entries.add(ModBlocks.HEMATITE_STAIRS);
                        entries.add(ModBlocks.HEMATITE_WALL);
                        entries.add(ModBlocks.HEMATITE_BRICKS);
                        entries.add(ModBlocks.HEMATITE_BRICK_SLAB);
                        entries.add(ModBlocks.HEMATITE_BRICK_STAIRS);
                        entries.add(ModBlocks.HEMATITE_BRICK_WALL);

                        //Magnetite Anomaly
                        entries.add(ModBlocks.MAGNETITE_SOIL);
                        entries.add(ModBlocks.MAGNETITE_ROCK);

                        //Graviton Anomaly
                        entries.add(ModBlocks.GRAVITIN);
                        entries.add(ModBlocks.COMPRESSED_ROCK);
                        entries.add(ModItems.GRAVITIN_PARTICLE);


                        // NUMEN STONE
                        entries.add(ModBlocks.NUMEN_STONE);
                        entries.add(ModBlocks.NUMEN_STONE_SLAB);
                        entries.add(ModBlocks.NUMEN_STONE_STAIRS);
                        entries.add(ModBlocks.NUMEN_STONE_WALL);
                        entries.add(ModBlocks.NUMEN_BRICKS);
                        entries.add(ModBlocks.NUMEN_BRICK_SLAB);
                        entries.add(ModBlocks.NUMEN_BRICK_STAIRS);
                        entries.add(ModBlocks.NUMEN_BRICK_WALL);
                        entries.add(ModBlocks.RUNIC_NUMEN_BRICKS);




                        entries.add(ModBlocks.NUMEN_NODE);
                    })
                    .build()
    );

    // Новая алхимическая группа
    public static final ItemGroup NUMENOLOGY_ALCHEMY_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(Numenology.MOD_ID, "numenology_alchemy"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ModItems.NUMEN_ALCHEMY_GROUP)) // Иконка новой вкладки
                    .displayName(Text.translatable("itemgroup.numenology_alchemy"))
                    .entries((context, entries) -> {

                        //Alchemy
                        entries.add(ModItems.CLAY_JUG);
                        entries.add(ModItems.GLASS_FLASK);
                        entries.add(ModItems.GLASS_VIAL);
                        entries.add(ModItems.GLASS_BUEX);
                        entries.add(ModItems.FRUIT_JUICE_JUG);
                        entries.add(ModItems.FIELD_NECTAR_JUG);
                        entries.add(ModItems.TURQUOISE_JUICE_JUG);
                        entries.add(ModItems.FRUIT_MASH_JUG);
                        entries.add(ModItems.FIELD_MASH_JUG);
                        entries.add(ModItems.TURQUOISE_MASH_JUG);
                        entries.add(ModItems.FRUIT_ALCOHOL_FLASK);
                        entries.add(ModItems.FRUIT_ETHER_FLASK);
                        entries.add(ModItems.FRUIT_OIL_FLASK);
                        entries.add(ModItems.FIELD_ALCOHOL_FLASK);
                        entries.add(ModItems.FIELD_ETHER_FLASK);
                        entries.add(ModItems.FIELD_OIL_FLASK);
                        entries.add(ModItems.TURQUOISE_ALCOHOL_FLASK);
                        entries.add(ModItems.TURQUOISE_ETHER_FLASK);
                        entries.add(ModItems.TURQUOISE_OIL_FLASK);
                        entries.add(ModItems.TURQUOISE_BREW);
                        entries.add(ModItems.LIVING_SPARK_TINCTURE);
                        entries.add(ModItems.OWLS_GAZE_TINCTURE);
                        entries.add(ModItems.NUMBNESS_POISON);
                        entries.add(ModItems.CLOUDED_GAZE_POISON);
                        entries.add(ModItems.RADIANT_MEADOWS_OIL);
                        entries.add(ModItems.BANE_OF_ARTHROPODS_OIL);



                    })
                    .build()
    );



    public static void registerItemGroups() {
        Numenology.LOGGER.info("Registering Item Groups for " + Numenology.MOD_ID);
    }
}