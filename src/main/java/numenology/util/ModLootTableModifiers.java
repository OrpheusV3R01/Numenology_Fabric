package numenology.util;

import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableSource;
import net.minecraft.block.Blocks;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.LeafEntry;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetNbtLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

import numenology.item.ModItems;
import numenology.research.ResearchPageEntry;
import numenology.research.ResearchPageRegistry;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class ModLootTableModifiers {

    // Шанс, что в сундуке вообще появится записка
    private static final float NOTE_POOL_CHANCE = 0.13f;

    // Сундуки, в которых могут встретиться записки
    private static final Set<Identifier> NOTE_CHEST_TABLES = Set.of(
            new Identifier("minecraft", "chests/stronghold_library"),
            new Identifier("minecraft", "chests/stronghold_corridor"),
            new Identifier("minecraft", "chests/stronghold_crossing"),
            new Identifier("minecraft", "chests/ancient_city"),
            new Identifier("minecraft", "chests/simple_dungeon"),
            new Identifier("minecraft", "chests/desert_pyramid")
    );

    // Базовые записки (без доп. страницы): исследование -> сундуки, где оно встречается.
    // Вес 1 — доп. страницы (вес 6) выпадают заметно чаще.
    private static final Map<Identifier, List<String>> BASE_NOTES = Map.of(
            new Identifier("minecraft", "chests/stronghold_library"),
            List.of("numenology:research_tools"),
            new Identifier("minecraft", "chests/simple_dungeon"),
            List.of("numenology:magic_flora"),
            new Identifier("minecraft", "chests/desert_pyramid"),
            List.of("numenology:intoxicating_aroma")
    );

    public static void modifyLootTables() {
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, tableBuilder, source) -> {
            // Проверяем, что ломают именно железную руду (обычную или глубинную)
            if (Blocks.IRON_ORE.getLootTableId().equals(id) || Blocks.DEEPSLATE_IRON_ORE.getLootTableId().equals(id)) {

                LootPool.Builder poolBuilder = LootPool.builder()
                        .rolls(ConstantLootNumberProvider.create(1))
                        .conditionally(RandomChanceLootCondition.builder(0.15f)) // 15% шанс
                        .with(ItemEntry.builder(ModItems.MAGNETITE_CHUNK)); // Замени на свой предмет

                tableBuilder.pool(poolBuilder);
            }

            addNotePool(id, tableBuilder, source);
        });
    }

    /**
     * Один пул на таблицу: доп. страницы (вес из реестра) + базовые записки (вес 1).
     * Так две записки не могут выпасть из одного сундука независимыми пулами.
     */
    private static void addNotePool(Identifier id, LootTable.Builder tableBuilder, LootTableSource source) {
        if (!source.isBuiltin()) return;
        if (!NOTE_CHEST_TABLES.contains(id)) return;

        LootPool.Builder poolBuilder = LootPool.builder()
                .rolls(ConstantLootNumberProvider.create(1))
                .conditionally(RandomChanceLootCondition.builder(NOTE_POOL_CHANCE));

        boolean hasEntries = false;

        // Доп. страницы исследования
        for (ResearchPageEntry page : ResearchPageRegistry.getForLootTable(id)) {
            poolBuilder.with(noteEntry(page.researchId, page.id).weight(page.lootWeight));
            hasEntries = true;
        }

        // Базовые исследования
        for (String researchId : BASE_NOTES.getOrDefault(id, List.of())) {
            poolBuilder.with(noteEntry(researchId, null).weight(1));
            hasEntries = true;
        }

        if (hasEntries) {
            tableBuilder.pool(poolBuilder);
        }
    }

    private static LeafEntry.Builder<?> noteEntry(String researchId, String pageId) {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("Research", researchId);
        if (pageId != null) {
            nbt.putString("Page", pageId);
        }
        nbt.putBoolean("Loot", true);

        return ItemEntry.builder(ModItems.RESEARCH_NOTE)
                .apply(SetNbtLootFunction.builder(nbt));
    }
}
