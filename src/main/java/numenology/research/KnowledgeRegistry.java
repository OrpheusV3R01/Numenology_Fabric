package numenology.research;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import numenology.block.ModBlocks;
import numenology.item.ModItems;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KnowledgeRegistry {

    private static final Map<String, KnowledgeEntry> ENTRIES = new HashMap<>();

    // =========================
    // РЕГИСТРАЦИЯ
    // =========================

    static {

        // 🔹 Естествознание — БАЗОВОЕ ИССЛЕДОВАНИЕ
        register(new KnowledgeEntry(
                "numenology:natural_science",
                List.of()
        ));

        // 🔹 БАЗА — первый контакт
        register(new KnowledgeEntry(
                "numenology:first_contact_numen",
                List.of()
        ));

        // 🔹 ГЕМАТИТ
        register(new KnowledgeEntry(
                "numenology:hematite_processing",
                List.of("numenology:first_contact_numen")
        ));

        // 🔹 ТИГЕЛЬ
        register(new KnowledgeEntry(
                "numenology:crucible_basics",
                List.of(
                        "numenology:hematite_processing"
                )
        ));

        // 🔹 ТРАНСМУТАЦИЯ (Тир 1)
        register(new KnowledgeEntry(
                "numenology:numen_transmutation_tier1",
                List.of("numenology:crucible_basics")
        ));

// =========================
// 🌿 ВОЛШЕБНАЯ ФЛОРА (НЕЗАВИСИМАЯ)
// =========================
        register(new KnowledgeEntry(
                "numenology:magic_flora",
                List.of() // ❗ без зависимостей
        ));

// =========================
// 🌌 УЗЛЫ И АСПЕКТЫ
// =========================
        register(new KnowledgeEntry(
                "numenology:nodes_and_aspects",
                List.of("numenology:magic_flora")
        ));

// =========================
// ⚡ НЕОБУЗДАННАЯ СИЛА
// =========================
        register(new KnowledgeEntry(
                "numenology:force_unleashed",
                List.of("numenology:nodes_and_aspects")
        ));

// =========================
// 🔥 РАСКАЛЁННАЯ КУЗНЯ
// =========================
        register(new KnowledgeEntry(
                "numenology:heated_forge",
                List.of("numenology:numen_transmutation_tier1")
        ));

// =========================
// 🫙 ЖИДКАЯ СТАЛЬ
// =========================
        register(new KnowledgeEntry(
                "numenology:molten_steel",
                List.of("numenology:heated_forge")
        ));

// =========================
// 🧪 ИНСТРУМЕНТЫ ИССЛЕДОВАНИЯ
// =========================
        register(new KnowledgeEntry(
                "numenology:research_tools",
                List.of("numenology:molten_steel")
        ));
// =========================
        // ⚙️ КРУГ 0: ЕСТЕСТВОЗНАНИЕ
        // =========================
        register(new KnowledgeEntry(
                "numenology:mechanical_pressing",
                List.of("numenology:natural_science")
        ));

        // 🔹 ЗАЩИТНАЯ ЭКИПИРОВКА (Круг 0, ответвление от прессовки)
        register(new KnowledgeEntry(
                "numenology:defensive_equipment",
                List.of("numenology:mechanical_pressing")
        ));

        // =========================
        // 🧪 КРУГ II: АЛХИМИЯ
        // =========================
        // Самостоятельное исследование кулинарии (требует только Трансмутацию)
        register(new KnowledgeEntry(
                "numenology:miraculous_cooking",
                List.of("numenology:numen_transmutation_tier1")
        ));

        // Основная ветка брожения (теперь соединена с Трансмутацией)
        register(new KnowledgeEntry(
                "numenology:intoxicating_aroma",
                List.of("numenology:numen_transmutation_tier1",
                        "numenology:mechanical_pressing")
        ));

        // Ветка перегонки
        register(new KnowledgeEntry(
                "numenology:fractional_distillation",
                List.of("numenology:intoxicating_aroma")
        ));

        // Синтез
        register(new KnowledgeEntry(
                "numenology:magnetic_synthesis",
                List.of("numenology:fractional_distillation")
        ));

        // Боевые экстракты
        register(new KnowledgeEntry(
                "numenology:lethal_drinks",
                List.of("numenology:fractional_distillation")
        ));

    }




    public static ItemStack getIcon(String id) {
        return switch (id) {
            //Круг исследований 0
            case "numenology:natural_science" -> new ItemStack(ModItems.SCRIBER_TOOLS);
            //Круг исследований 1
            case "numenology:first_contact_numen" -> new ItemStack(ModItems.NUMEN_CODEX);
            case "numenology:hematite_processing" -> new ItemStack(ModBlocks.HEMATITE_BLOCK);
            case "numenology:magic_flora" -> new ItemStack(ModBlocks.NUMEN_SAPLING);
            case "numenology:nodes_and_aspects" -> new ItemStack(Items.ENDER_EYE);
            case "numenology:force_unleashed" -> new ItemStack(Items.COMPASS);
            case "numenology:heated_forge" -> new ItemStack(ModBlocks.NUMEN_SMELTERY);
            case "numenology:molten_steel" -> new ItemStack(ModItems.NUMEN_STEEL_INGOT);
            case "numenology:research_tools" -> new ItemStack(ModItems.MONOCULAR);
            case "numenology:crucible_basics" -> new ItemStack(ModBlocks.NUMEN_CRUCIBLE);
            case "numenology:numen_transmutation_tier1" -> new ItemStack(ModItems.SLAG);
            case "numenology:mechanical_pressing" -> new ItemStack(ModBlocks.PRESS_PLATFORM);
            case "numenology:defensive_equipment" -> new ItemStack(ModItems.LAMELLAR_CHESTPLATE);
            case "numenology:intoxicating_aroma" -> new ItemStack(ModBlocks.FERMENTATION_BARREL);
            case "numenology:miraculous_cooking" -> new ItemStack(ModItems.TURQUOISE_JAM_SANDWICH);
            case "numenology:fractional_distillation" -> new ItemStack(ModBlocks.DISTILLATION_STILL);
            case "numenology:magnetic_synthesis" -> new ItemStack(ModBlocks.MAGNETIC_MIXER);
            case "numenology:lethal_drinks" -> new ItemStack(ModItems.GLASS_VIAL);
            default -> new ItemStack(Items.BARRIER);
        };
    }

    // =========================
    // API
    // =========================

    private static void register(KnowledgeEntry entry) {
        ENTRIES.put(entry.id, entry);
    }

    public static KnowledgeEntry get(String id) {
        return ENTRIES.get(id);
    }

    // 🔥 НОВОЕ — для UI
    public static Map<String, KnowledgeEntry> getAll() {
        return ENTRIES;
    }

    // 🔥 НОВОЕ — перевод ID → lang ключ
    public static String getTitleKey(String id) {
        return "research." + id.replace(":", ".") + ".title";
    }

    public static String getDescKey(String id) {
        return "research." + id.replace(":", ".") + ".desc";
    }
}