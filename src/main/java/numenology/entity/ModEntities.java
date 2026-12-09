package numenology.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import numenology.Numenology;

public class ModEntities {

    /**
     * ☠️ Летящая склянка с ядом.
     *
     * Раньше в конструкторе использовался EntityType.SNOWBALL. Из-за этого
     * клиент создавал ванильный SnowballEntity и рисовал снежок, а после
     * сохранения/загрузки чанка снаряд вообще терял кастомную логику.
     */
    public static final EntityType<PoisonBottleEntity> POISON_BOTTLE =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    new Identifier(Numenology.MOD_ID, "poison_bottle"),
                    FabricEntityTypeBuilder.<PoisonBottleEntity>create(SpawnGroup.MISC, PoisonBottleEntity::new)
                            .dimensions(EntityDimensions.fixed(0.25F, 0.25F))
                            .trackRangeBlocks(4)
                            .trackedUpdateRate(10)
                            .build()
            );

    public static void registerEntities() {
        Numenology.LOGGER.info("Registering entities for " + Numenology.MOD_ID);
    }
}
