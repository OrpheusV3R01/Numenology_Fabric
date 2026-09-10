package numenology.util;

import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.block.Blocks;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import numenology.item.ModItems; // Твой класс с предметами

public class ModLootTableModifiers {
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
        });
    }
}