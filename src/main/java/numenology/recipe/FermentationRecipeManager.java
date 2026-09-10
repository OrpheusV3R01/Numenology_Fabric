package numenology.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class FermentationRecipeManager {

    public static final List<FermentationRecipe> RECIPES = new ArrayList<>();

    public static void load(ResourceManager resourceManager) {
        RECIPES.clear();
        System.out.println("LOADING FERMENTATION RECIPES...");

        try {
            var resources = resourceManager.findResources("recipes/fermentation", id -> id.getPath().endsWith(".json"));

            for (var entry : resources.entrySet()) {
                try (InputStreamReader reader = new InputStreamReader(entry.getValue().getInputStream())) {
                    JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();

                    Ingredient baseJuice = Ingredient.fromJson(obj.get("base_juice"));

                    Ingredient catalyst = obj.has("catalyst")
                            ? Ingredient.fromJson(obj.get("catalyst"))
                            : Ingredient.EMPTY;

                    int time = obj.get("time").getAsInt();

                    JsonObject resultObj = obj.getAsJsonObject("result");
                    Identifier resultId = new Identifier(resultObj.get("item").getAsString());
                    ItemStack resultStack = new ItemStack(Registries.ITEM.get(resultId));

                    if (resultObj.has("count")) {
                        resultStack.setCount(resultObj.get("count").getAsInt());
                    }

                    String knowledge = obj.has("required_knowledge")
                            ? obj.get("required_knowledge").getAsString()
                            : "numenology:first_contact_numen";

                    RECIPES.add(new FermentationRecipe(baseJuice, catalyst, time, resultStack, knowledge));
                    System.out.println("Loaded fermentation recipe: " + entry.getKey());
                }
            }
            System.out.println("TOTAL FERMENTATION RECIPES: " + RECIPES.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Точный поиск рецепта под сок + катализатор */
    public static FermentationRecipe getRecipe(ItemStack juiceStack, ItemStack catalystStack) {
        for (FermentationRecipe recipe : RECIPES) {
            if (recipe.matches(juiceStack, catalystStack)) return recipe;
        }
        return null;
    }

    /** Проверяет, используется ли предмет хоть в каком-то рецепте брожения */
    public static boolean isValidJuice(ItemStack juiceStack) {
        for (FermentationRecipe recipe : RECIPES) {
            if (recipe.baseJuice.test(juiceStack)) return true;
        }
        return false;
    }

    /** Находит рецепт для инициализации таймера при заливке */
    public static FermentationRecipe getRecipeForJuice(ItemStack juiceStack) {
        // Сначала ищем рецепт без катализатора (базовый)
        for (FermentationRecipe recipe : RECIPES) {
            if (recipe.baseJuice.test(juiceStack) && recipe.catalyst.isEmpty()) {
                return recipe;
            }
        }
        // Если базового нет — берем первый подходящий рецепт с катализатором
        for (FermentationRecipe recipe : RECIPES) {
            if (recipe.baseJuice.test(juiceStack)) {
                return recipe;
            }
        }
        return null;
    }
}