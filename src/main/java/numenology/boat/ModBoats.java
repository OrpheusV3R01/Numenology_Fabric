package numenology.boat;

import com.terraformersmc.terraform.boat.api.TerraformBoatType;
import com.terraformersmc.terraform.boat.api.TerraformBoatTypeRegistry;
import com.terraformersmc.terraform.boat.api.item.TerraformBoatItemHelper;

import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;

import numenology.Numenology;
import numenology.block.ModBlocks;
import numenology.item.ModItems;

/**
 * Регистрация типов лодок мода через Terraform Boat API
 * (классы API поставляются в составе terraform-wood-api-v1).
 */
public final class ModBoats {

    // Идентификаторы типов лодок — они же используются для путей текстур
    // assets/numenology/textures/entity/boat/<path>.png
    public static final Identifier NUMEN_BOAT_ID = new Identifier(Numenology.MOD_ID, "numen_boat");
    public static final Identifier UMBRA_BOAT_ID = new Identifier(Numenology.MOD_ID, "umbra_boat");
    public static final Identifier LUMEN_BOAT_ID = new Identifier(Numenology.MOD_ID, "lumen_boat");

    public static final RegistryKey<TerraformBoatType> NUMEN_BOAT_KEY = TerraformBoatTypeRegistry.createKey(NUMEN_BOAT_ID);
    public static final RegistryKey<TerraformBoatType> UMBRA_BOAT_KEY = TerraformBoatTypeRegistry.createKey(UMBRA_BOAT_ID);
    public static final RegistryKey<TerraformBoatType> LUMEN_BOAT_KEY = TerraformBoatTypeRegistry.createKey(LUMEN_BOAT_ID);

    private ModBoats() {
    }

    public static void register() {
        // 1. Типы лодок: обычная лодка и доски для разбора
        Registry.register(TerraformBoatTypeRegistry.INSTANCE, NUMEN_BOAT_KEY, new TerraformBoatType.Builder()
                .item(ModItems.NUMEN_BOAT)
                .planks(ModBlocks.NUMEN_PLANKS.asItem())
                .build());

        Registry.register(TerraformBoatTypeRegistry.INSTANCE, UMBRA_BOAT_KEY, new TerraformBoatType.Builder()
                .item(ModItems.UMBRA_BOAT)
                .planks(ModBlocks.UMBRA_PLANKS.asItem())
                .build());

        Registry.register(TerraformBoatTypeRegistry.INSTANCE, LUMEN_BOAT_KEY, new TerraformBoatType.Builder()
                .item(ModItems.LUMEN_BOAT)
                .planks(ModBlocks.LUMEN_PLANKS.asItem())
                .build());

        // 2. Поведение раздатчиков (как у ванильных лодок)
        TerraformBoatItemHelper.registerBoatDispenserBehavior(ModItems.NUMEN_BOAT, NUMEN_BOAT_KEY, false);
        TerraformBoatItemHelper.registerBoatDispenserBehavior(ModItems.UMBRA_BOAT, UMBRA_BOAT_KEY, false);
        TerraformBoatItemHelper.registerBoatDispenserBehavior(ModItems.LUMEN_BOAT, LUMEN_BOAT_KEY, false);

        Numenology.LOGGER.info("Registering boat types for " + Numenology.MOD_ID);
    }
}
