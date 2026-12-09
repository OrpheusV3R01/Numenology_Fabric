package numenology.block;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import numenology.Numenology;
import numenology.block.entity.*;
import numenology.nodes.NumenNodeBlockEntity;

public class ModBlockEntities {

    public static BlockEntityType<NumenNodeBlockEntity> NUMEN_NODE;
    public static BlockEntityType<NumenCrucibleBlockEntity> NUMEN_CRUCIBLE;
    public static BlockEntityType<ResearchTableBlockEntity> RESEARCH_TABLE;
    public static BlockEntityType<NumenSmelteryBlockEntity> NUMEN_SMELTERY_BE;
    public static BlockEntityType<DryingTableBlockEntity> DRYING_TABLE_BE;
    public static BlockEntityType<DistillationStillBlockEntity> DISTILLATION_STILL_BE;
    public static BlockEntityType<PressDriveBlockEntity> PRESS_DRIVE_BE;
    public static BlockEntityType<PressPlatformBlockEntity> PRESS_PLATFORM_BE;
    public static BlockEntityType<FermentationBarrelBlockEntity> FERMENTATION_BARREL_BE;
    public static BlockEntityType<MagneticMixerBlockEntity> MAGNETIC_MIXER_BE;
    public static BlockEntityType<AromaOilBlockEntity> AROMA_OIL_BE;
    public static BlockEntityType<NumenologistsWorkbenchBlockEntity> NUMENOLOGISTS_WORKBENCH_BE;
    public static void registerBlockEntities() {

        System.out.println("REGISTERING BLOCK ENTITIES");

        AROMA_OIL_BE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "aroma_oil_be"),
                FabricBlockEntityTypeBuilder.create(
                        AromaOilBlockEntity::new,
                        ModBlocks.AROMA_OIL_BLOCK
                ).build(null)
        );

        // =========================
        // NUMEN NODE
        // =========================
        NUMEN_NODE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "numen_node"),
                FabricBlockEntityTypeBuilder.create(
                        NumenNodeBlockEntity::new,
                        ModBlocks.NUMEN_NODE
                ).build(null)
        );


        MAGNETIC_MIXER_BE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "magnetic_mixer"),
                FabricBlockEntityTypeBuilder.create(
                        MagneticMixerBlockEntity::new,
                        ModBlocks.MAGNETIC_MIXER
                ).build(null)
        );

        FERMENTATION_BARREL_BE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "fermentation_barrel"),
                FabricBlockEntityTypeBuilder.create(
                        FermentationBarrelBlockEntity::new,
                        ModBlocks.FERMENTATION_BARREL
                ).build(null)
        );

            NUMEN_SMELTERY_BE = Registry.register(
                    Registries.BLOCK_ENTITY_TYPE,
                    new Identifier(Numenology.MOD_ID, "numen_smeltery"),
                    FabricBlockEntityTypeBuilder.create(
                            NumenSmelteryBlockEntity::new,
                            ModBlocks.NUMEN_SMELTERY
                    ).build()
            );

        PRESS_PLATFORM_BE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "press_platform"),
                FabricBlockEntityTypeBuilder.create(
                        PressPlatformBlockEntity::new,
                        ModBlocks.PRESS_PLATFORM
                ).build(null)
        );

        PRESS_DRIVE_BE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "press_drive"),
                FabricBlockEntityTypeBuilder.create(
                        PressDriveBlockEntity::new,
                        ModBlocks.PRESS_DRIVE
                ).build(null)
        );

        DISTILLATION_STILL_BE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "distillation_still_be"),
                FabricBlockEntityTypeBuilder.create(DistillationStillBlockEntity::new, ModBlocks.DISTILLATION_STILL).build()
        );

        // =========================
        // NUMEN CRUCIBLE
        // =========================
        NUMEN_CRUCIBLE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "numen_crucible"),
                FabricBlockEntityTypeBuilder.create(
                        NumenCrucibleBlockEntity::new,
                        Registries.BLOCK.get(new Identifier(Numenology.MOD_ID, "numen_crucible"))
                ).build(null)
        );

        // =========================
        // RESEARCH TABLE
        // =========================
        RESEARCH_TABLE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "research_table"),
                FabricBlockEntityTypeBuilder.create(
                        ResearchTableBlockEntity::new,
                        ModBlocks.RESEARCH_TABLE
                ).build(null)
        );

        DRYING_TABLE_BE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "drying_table"),
                FabricBlockEntityTypeBuilder.create(
                        DryingTableBlockEntity::new,
                        ModBlocks.DRYING_TABLE
                ).build(null)
        );

        NUMENOLOGISTS_WORKBENCH_BE = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(Numenology.MOD_ID, "numenologists_workbench"),
                FabricBlockEntityTypeBuilder.create(
                        NumenologistsWorkbenchBlockEntity::new,
                        ModBlocks.NUMENOLOGISTS_WORKBENCH
                ).build(null)
        );

        System.out.println("BLOCK ENTITIES REGISTERED");
    }
}