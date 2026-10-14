package numenology.util;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmeltingRecipe;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import numenology.block.ModBlocks;
import numenology.item.ModItems;

import java.util.*;

public class ResonatorHelper {

    public static final TagKey<Block> COMMON_ORES = TagKey.of(RegistryKeys.BLOCK, new Identifier("c", "ores"));
    private static final Map<Item, Block> AUTO_ITEM_TO_ORE = new HashMap<>();

    public static void buildDynamicCache(MinecraftServer server) {
        AUTO_ITEM_TO_ORE.clear();

        // 1. Ручная связка для Numenology (смола -> нуменовая руда)
        AUTO_ITEM_TO_ORE.put(ModItems.NUMEN_RESIN, ModBlocks.NUMEN_ORE);

        // 2. Сканирование рецептов плавки (для модов вроде Galosphere)
        List<SmeltingRecipe> smeltingRecipes = server.getRecipeManager().listAllOfType(RecipeType.SMELTING);
        for (SmeltingRecipe recipe : smeltingRecipes) {
            ItemStack output = recipe.getOutput(server.getRegistryManager());
            if (output.isEmpty()) continue;

            for (var ingredient : recipe.getIngredients()) {
                for (ItemStack inputStack : ingredient.getMatchingStacks()) {
                    if (inputStack.getItem() instanceof BlockItem blockItem) {
                        Block block = blockItem.getBlock();
                        if (isOreBlock(block)) {
                            AUTO_ITEM_TO_ORE.putIfAbsent(output.getItem(), block);
                            AUTO_ITEM_TO_ORE.putIfAbsent(inputStack.getItem(), block);
                        }
                    }
                }
            }
        }
    }

    public static boolean isOreBlock(Block block) {
        if (block == Blocks.AIR) return false;

        // Блоки твоего мода
        if (block == ModBlocks.NUMEN_ORE || block == ModBlocks.DEEPSLATE_NUMEN_ORE) {
            return true;
        }

        // Проверка по тегу c:ores
        if (block.getDefaultState().isIn(COMMON_ORES)) return true;

        // Проверка по вхождению в ID
        String path = Registries.BLOCK.getId(block).getPath();
        return path.endsWith("_ore") || path.contains("ore_") || path.equals("ancient_debris");
    }

    public static Block resolveTargetBlock(ItemStack stack) {
        if (stack.isEmpty()) return null;

        Item item = stack.getItem();
        Block resolved = null;

        if (item == ModItems.NUMEN_RESIN) {
            resolved = ModBlocks.NUMEN_ORE;
        } else if (AUTO_ITEM_TO_ORE.containsKey(item)) {
            resolved = AUTO_ITEM_TO_ORE.get(item);
        } else if (item instanceof BlockItem blockItem) {
            resolved = blockItem.getBlock();
        }

        // Приводим к базовой версии руды (убираем deepslate)
        return normalizeToRegularOre(resolved);
    }

    public static Block normalizeToRegularOre(Block block) {
        if (block == null) return null;

        Identifier id = Registries.BLOCK.getId(block);
        String path = id.getPath();

        if (path.startsWith("deepslate_")) {
            String regularPath = path.substring("deepslate_".length());
            return Registries.BLOCK.getOrEmpty(new Identifier(id.getNamespace(), regularPath))
                    .orElse(block);
        }

        return block;
    }

    public static Set<Block> getMatchingBlocks(Block baseBlock) {
        Set<Block> matches = new HashSet<>();
        matches.add(baseBlock);

        Identifier baseId = Registries.BLOCK.getId(baseBlock);

        // 1. Вычисляем чистый корень названия руды (например, "iron", "numen", "silver", "lead")
        String oreKey = extractOreKey(baseId.getPath());

        // 2. Сканируем теги: берем только теги конкретно этого типа руды
        // (например, c:silver_ores, c:ores/silver, c:ores_in_ground/deepslate_silver)
        Registries.BLOCK.streamTags().forEach(tagKey -> {
            String tagPath = tagKey.id().getPath().toLowerCase();

            // Игнорируем гигантские общие контейнеры всех руд мира
            if (tagPath.equals("ores") || tagPath.equals("ores_in_ground")) {
                return;
            }

            // Если тег относится именно к нашему материалу (содержит oreKey) и блок в нём состоит
            if (baseBlock.getDefaultState().isIn(tagKey) && tagPath.contains(oreKey)) {
                for (var entry : Registries.BLOCK.iterateEntries(tagKey)) {
                    matches.add(entry.value());
                }
            }
        });

        // 3. Динамический фолбэк по реестру блоков:
        // Находит любые вариации в том же моде (каменная, сланцевая, туфовая и т.д.)
        for (Block block : Registries.BLOCK) {
            Identifier id = Registries.BLOCK.getId(block);
            if (id.getNamespace().equals(baseId.getNamespace())) {
                String path = id.getPath();
                if (isOreBlock(block) && extractOreKey(path).equals(oreKey)) {
                    matches.add(block);
                }
            }
        }

        return matches;
    }

    private static String extractOreKey(String path) {
        return path.replace("deepslate_", "")
                .replace("nether_", "")
                .replace("end_", "")
                .replace("tuff_", "")
                .replace("blackstone_", "")
                .replace("_ore", "")
                .replace("ore_", "");
    }
}