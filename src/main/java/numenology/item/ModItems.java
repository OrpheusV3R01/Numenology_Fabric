package numenology.item;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import numenology.item.custom.*;

import numenology.Numenology;
import numenology.item.custom.CodexItem;

public class ModItems {

    public static final Item DUFFEL_BAG = registerItem("duffel_bag",
            new DuffelBagItem(new net.fabricmc.fabric.api.item.v1.FabricItemSettings().maxCount(1))
    );

    public static final Item NUMEN_STEEL_INGOT = registerItem("numen_steel_ingot",
            new Item(new Item.Settings()));

    public static final Item LAMELLAR_PLATE = registerItem("lamellar_plate",
            new Item(new Item.Settings()));


    public static final Item SUPERCONDUCTOR = registerItem("superconductor",
            new Item(new Item.Settings()));

    public static final Item NUMEN_RESIN = registerItem(
            "numen_resin",
            new Item(new FabricItemSettings())
    );

    public static final Item NUMEN_ITEM_GROUP = registerItem(
            "numen_item_group",
            new Item(new FabricItemSettings())
    );

    public static final Item FOCUSING_LENS = registerItem(
            "focusing_lens",
            new Item(new FabricItemSettings())
    );

    public static final Item NUMENOMETER = registerItem(
            "numenometer",
            new NumenometerItem(new FabricItemSettings().maxCount(1))
    );

    public static final Item IMBUED_LEATHER = registerItem(
            "imbued_leather",
            new Item(new FabricItemSettings())
    );

    public static final Item NUMEN_FABRIC = registerItem(
            "numen_fabric",
            new Item(new FabricItemSettings())
    );

    public static final Item SLAG = registerItem(
            "slag",
            new Item(new Item.Settings())
    );

    public static final Item CANVAS_FABRIC = registerItem(
            "canvas_fabric",
            new Item(new Item.Settings())
    );

    public static final Item JEWELERY_CHISEL = registerItem(
            "jewelery_chisel",
            new Item(new Item.Settings().maxCount(1))
    );

    public static final Item JEWELERY_HAMMER = registerItem(
            "jewelery_hammer",
            new Item(new Item.Settings().maxCount(1))
    );

    public static final Item JEWELERY_PLIERS = registerItem(
            "jewelery_pliers",
            new Item(new Item.Settings().maxCount(1))
    );

    public static final Item JEWELERY_TOOLS = registerItem(
            "jewelery_tools",
            new Item(new Item.Settings().maxCount(1))
    );

    public static final Item CUTTING_TOOLS = registerItem(
            "cutting_tools",
            new Item(new Item.Settings().maxCount(1))
    );

    public static final Item NUMEN_CODEX = registerItem(
            "numen_codex",
            new CodexItem(new Item.Settings().maxCount(1))
    );

    public static final Item NUMEN_NODE_CORE = registerItem(
            "numen_node_core",
            new CodexItem(new Item.Settings().maxCount(1))
    );

    public static final Item SCRIBER_TOOLS = registerItem(
            "scriber_tools",
            new ScriberToolsItem(new Item.Settings().maxCount(1))
    );

    // Убедись, что импортировал dev.emi.trinkets.api.TrinketItem
    public static final Item MONOCULAR = registerItem("monocular",
            new MonocularItem(new FabricItemSettings().maxCount(1))); // Исправлено! Используем твой класс с поддержкой GeckoLib

    // Добавь в список предметов:
    public static final Item FOCUSING_GAUNTLET = registerItem(
            "focusing_gauntlet",
            new FocusingGauntletItem(new net.fabricmc.fabric.api.item.v1.FabricItemSettings().maxCount(1))
    );


    public static final Item NUMEN_SWORD = registerItem("numen_sword",
            new SwordItem(
                    NumenToolMaterial.NUMEN_STEEL,
                    3,       // Добавочный урон меча (Итоговый урон: 1 урон игрока + 4 материала + 3 меча = 8 урона)
                    -2.4f,   // Скорость атаки (Определяет кулдаун замаха)
                    new Item.Settings() // Настройки предмета, прочность подтянется из материала автоматически
            )
    );

    public static final Item NUMEN_PICKAXE = registerItem("numen_pickaxe",
            new PickaxeItem(
                    NumenToolMaterial.NUMEN_STEEL,
                    1,
                    -2.8f,
                    new Item.Settings()
            )
    );

    public static final Item NUMEN_SHOVEL = registerItem("numen_shovel",
            new ShovelItem(
                    NumenToolMaterial.NUMEN_STEEL,
                    1.5f,
                    -3.0f,
                    new Item.Settings()
            )
    );

    public static final Item NUMEN_HOE = registerItem("numen_hoe",
            new HoeItem(
                    NumenToolMaterial.NUMEN_STEEL,
                    -2,
                    -1.0f,
                    new Item.Settings()
            )
    );

    public static final Item NUMEN_AXE = registerItem("numen_axe",
            new AxeItem(
                    NumenToolMaterial.NUMEN_STEEL,
                    5.0f,
                    -3.0f,
                    new Item.Settings()
            )
    );

    public static final Item NUMEN_STEEL_HELMET = registerItem(
            "numen_steel_helmet",
            new ArmorItem(NumenArmorMaterial.NUMEN_STEEL, ArmorItem.Type.HELMET, new Item.Settings().maxCount(1))
    );

    public static final Item NUMEN_STEEL_CHESTPLATE = registerItem(
            "numen_steel_chestplate",
            new NumenSteelChestplateItem(
                    NumenArmorMaterial.NUMEN_STEEL,
                    ArmorItem.Type.CHESTPLATE,
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item NUMEN_STEEL_LEGGINGS = registerItem(
            "numen_steel_leggings",
            new NumenSteelLeggingsItem(
                    NumenArmorMaterial.NUMEN_STEEL,
                    ArmorItem.Type.LEGGINGS,
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item NUMEN_STEEL_BOOTS = registerItem(
            "numen_steel_boots",
            new NumenSteelBootsItem(
                    NumenArmorMaterial.NUMEN_STEEL,
                    ArmorItem.Type.BOOTS,
                    new Item.Settings().maxCount(1)
            )
    );


    public static final Item LAMELLAR_HELMET = registerItem(
            "lamellar_helmet",
            new LamellarHelmetItem(
                    NumenArmorMaterial.LAMELLAR,
                    ArmorItem.Type.HELMET,
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item LAMELLAR_CHESTPLATE = registerItem(
            "lamellar_chestplate",
            new LamellarChestplateItem(
                    NumenArmorMaterial.LAMELLAR,
                    ArmorItem.Type.CHESTPLATE,
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item LAMELLAR_LEGGINGS = registerItem(
            "lamellar_leggings",
            new LamellarLeggingsItem(
                    NumenArmorMaterial.LAMELLAR,
                    ArmorItem.Type.LEGGINGS,
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item LAMELLAR_BOOTS = registerItem(
            "lamellar_boots",
            new LamellarBootsItem(
                    NumenArmorMaterial.LAMELLAR,
                    ArmorItem.Type.BOOTS,
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item TURQUOISE_BERRIES = registerItem("turquoise_berries",
            new Item(new FabricItemSettings().food(
                    new net.minecraft.item.FoodComponent.Builder()
                            .hunger(4) // 2 полных окорочка
                            .saturationModifier(0.6f) // Уровень насыщения как у хлеба
                            // Регенерация I на 5 секунд (100 тиков) с шансом 100%
                            .statusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                                    net.minecraft.entity.effect.StatusEffects.REGENERATION, 100, 0), 1.0f)
                            .alwaysEdible()
                            .build()
            )));

    public static final Item TURQUOISE_JAM = registerItem("turquoise_jam",
            new Item(new FabricItemSettings()
                    .maxCount(16) // Ограничение стака до 16
                    .food(new net.minecraft.item.FoodComponent.Builder()
                            .hunger(7)
                            .saturationModifier(0.6f)
                            .statusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                                    net.minecraft.entity.effect.StatusEffects.REGENERATION, 200, 0), 1.0f)
                            .statusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                                    net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 2400, 0), 1.0f)
                            .alwaysEdible()
                            .build()
                    )));

    public static final Item TURQUOISE_JAM_SANDWICH = registerItem("turquoise_jam_sandwich",
            new Item(new FabricItemSettings()
                    .maxCount(16) // Ограничение стака до 16
                    .food(new net.minecraft.item.FoodComponent.Builder()
                            .hunger(7)
                            .saturationModifier(0.6f)
                            .statusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                                    net.minecraft.entity.effect.StatusEffects.REGENERATION, 200, 0), 1.0f)
                            .statusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                                    net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 600, 0), 1.0f)
                            .alwaysEdible()
                            .build()
                    )));

    public static final Item BERRIES_JAM = registerItem("berries_jam",
            new Item(new FabricItemSettings()
                    .maxCount(16)
                    .food(new net.minecraft.item.FoodComponent.Builder()
                            .hunger(7)
                            .saturationModifier(0.6f)
                            .build()
            )));

    public static final Item JAM_SANDWICH = registerItem("jam_sandwich",
            new Item(new FabricItemSettings()
                    .maxCount(16)
                    .food(new net.minecraft.item.FoodComponent.Builder()
                            .hunger(7)
                            .saturationModifier(0.6f)
                            .build()
                    )));

    public static final Item JAM_JAR = registerItem(
            "jam_jar",
            new ScriberToolsItem(new Item.Settings().maxCount(16))
    );

    // Садовый мешок для пересадки
    public static final Item GARDEN_BAG = registerItem("garden_bag",
            new GardenBagItem(new FabricItemSettings().maxCount(1)));

    public static ItemStack createScriberTools() {
        ItemStack stack = new ItemStack(SCRIBER_TOOLS);
        ScriberToolsItem.setUses(stack, 0);
        return stack;
    }

    public static final Item APPLE_JUICE_JUG = registerItem("apple_juice_jug", new Item(new FabricItemSettings().maxCount(1)));

    public static final Item HARDENED_IRON_INGOT = registerItem("hardened_iron_ingot",
            new Item(new FabricItemSettings()));

    public static final Item MAGNETITE_PLATE = registerItem("magnetite_plate",
            new Item(new FabricItemSettings()));

    public static final Item MAGNETITE_SPHERE = registerItem("magnetite_sphere",
            new Item(new FabricItemSettings()));

    public static final Item MAGNETITE_SPHERES = registerItem("magnetite_spheres",
            new Item(new FabricItemSettings()));

    public static final Item SUPERCONDUCTOR_TUBE = registerItem("superconductor_tube",
            new Item(new FabricItemSettings()));

    public static final Item MAGNETITE_CHUNK = registerItem("magnetite_chunk",
            new Item(new FabricItemSettings()));

    public static final Item IRON_PRESS_HEAD = registerItem("iron_press_head",
            new Item(new FabricItemSettings().maxCount(1)));

    public static final Item NUMEN_PRESS_HEAD = registerItem("numen_press_head",
            new Item(new FabricItemSettings().maxCount(1)));

    public static final Item SUPERCONDUCTOR_PLATE = registerItem("superconductor_plate",
            new Item(new FabricItemSettings()));

    public static final Item HEMATITE_PRESS_HEAD = registerItem("hematite_press_head",
            new Item(new FabricItemSettings().maxCount(1)));

    public static final Item PLATE_MOLD = registerItem("plate_mold",
            new Item(new FabricItemSettings().maxCount(1)));

    public static final Item TUBE_MOLD = registerItem("tube_mold",
            new Item(new FabricItemSettings().maxCount(1)));

    // ==========================================
    // 🏺 ТАРА
    // ==========================================
    public static final Item CLAY_JUG = registerItem("clay_jug",
            new Item(new FabricItemSettings().maxCount(16)));
    public static final Item GLASS_FLASK = registerItem("glass_flask",
            new Item(new FabricItemSettings().maxCount(16)));
    public static final Item GLASS_VIAL = registerItem("glass_vial",
            new Item(new FabricItemSettings().maxCount(16)));

    // ==========================================
    // 🍹 ГОТОВЫЕ НАПИТКИ И ВАРЕВА
    // ==========================================
    public static final Item TURQUOISE_BREW = registerItem("turquoise_brew",
            new DrinkVialItem(new FabricItemSettings()
                    .maxCount(16) // Флаконы с готовыми напитками можно стакать до 16, как зелья в некоторых модах или до 1
                    .food(new net.minecraft.item.FoodComponent.Builder()
                            .hunger(6)
                            .saturationModifier(0.8f)
                            .statusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                                    net.minecraft.entity.effect.StatusEffects.REGENERATION, 200, 1), 1.0f)
                            .statusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                                    net.minecraft.entity.effect.StatusEffects.SPEED, 1800, 0), 1.0f)
                            .statusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                                    net.minecraft.entity.effect.StatusEffects.HASTE, 1800, 0), 1.0f)
                            .alwaysEdible()
                            .build()
                    )));

    // ==========================================
    // 🍎 1. ПЛОДОВАЯ ГРУППА (Яблоки, ягоды)
    // ==========================================
    public static final Item FRUIT_JUICE_JUG = registerItem("fruit_juice_jug",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item FRUIT_MASH_JUG = registerItem("fruit_mash_jug",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item FRUIT_ETHER_FLASK = registerItem("fruit_ether_flask",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item FRUIT_ALCOHOL_FLASK = registerItem("fruit_alcohol_flask",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item FRUIT_OIL_FLASK = registerItem("fruit_oil_flask",
            new Item(new FabricItemSettings().maxCount(1)));

    // ==========================================
    // 🌾 2. ПОЛЕВАЯ ГРУППА (Зерновые, овощи)
    // ==========================================
    public static final Item FIELD_NECTAR_JUG = registerItem("field_nectar_jug",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item FIELD_MASH_JUG = registerItem("field_mash_jug",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item FIELD_ETHER_FLASK = registerItem("field_ether_flask",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item FIELD_ALCOHOL_FLASK = registerItem("field_alcohol_flask",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item FIELD_OIL_FLASK = registerItem("field_oil_flask",
            new Item(new FabricItemSettings().maxCount(1)));

    // ==========================================
    // 💠 3. БИРЮЗОВАЯ ГРУППА (Бирюзовые ягоды)
    // ==========================================
    public static final Item TURQUOISE_JUICE_JUG = registerItem("turquoise_juice_jug",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item TURQUOISE_MASH_JUG = registerItem("turquoise_mash_jug",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item TURQUOISE_ETHER_FLASK = registerItem("turquoise_ether_flask",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item TURQUOISE_ALCOHOL_FLASK = registerItem("turquoise_alcohol_flask",
            new Item(new FabricItemSettings().maxCount(1)));
    public static final Item TURQUOISE_OIL_FLASK = registerItem("turquoise_oil_flask",
            new Item(new FabricItemSettings().maxCount(1)));
    private static Item registerItem(String name, Item item) {
        return Registry.register(
                Registries.ITEM,
                new Identifier(Numenology.MOD_ID, name),
                item
        );
    }

    public static void registerModItems() {
        Numenology.LOGGER.info("Registering items for " + Numenology.MOD_ID);
    }
}