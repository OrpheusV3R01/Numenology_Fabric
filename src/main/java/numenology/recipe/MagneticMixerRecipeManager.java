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

public class MagneticMixerRecipeManager {

    public static final List<MagneticMixerRecipe> RECIPES = new ArrayList<>();

    public static void load(ResourceManager resourceManager) {
        RECIPES.clear();
        System.out.println("LOADING MAGNETIC MIXER RECIPES...");

        try {
            // 🔥 ИСПРАВЛЕНО: Теперь ищем файлы строго в папке recipes/magnetic_mixing
            var resources = resourceManager.findResources("recipes/magnetic_mixing", id -> id.getPath().endsWith(".json"));

            for (var entry : resources.entrySet()) {
                try (InputStreamReader reader = new InputStreamReader(entry.getValue().getInputStream())) {
                    JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();

                    // Читаем два ингредиента
                    Ingredient baseFluid = Ingredient.fromJson(obj.get("base_fluid"));
                    Ingredient reagent = Ingredient.fromJson(obj.get("reagent"));

                    int time = obj.get("time").getAsInt();

                    JsonObject resultObj = obj.getAsJsonObject("result");
                    Identifier resultId = new Identifier(resultObj.get("item").getAsString());
                    ItemStack resultStack = new ItemStack(Registries.ITEM.get(resultId));

                    if (resultObj.has("count")) {
                        resultStack.setCount(resultObj.get("count").getAsInt());
                    }

                    // Логика знаний
                    String knowledge = obj.has("required_knowledge")
                            ? obj.get("required_knowledge").getAsString()
                            : "numenology:first_contact_numen";

                    RECIPES.add(new MagneticMixerRecipe(baseFluid, reagent, time, resultStack, knowledge));

                    System.out.println("Loaded mixer recipe | knowledge: " + knowledge);
                }
            }
            System.out.println("TOTAL MIXER RECIPES: " + RECIPES.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static MagneticMixerRecipe getRecipe(ItemStack fluidStack, ItemStack reagentStack) {
        for (MagneticMixerRecipe recipe : RECIPES) {
            if (recipe.matches(fluidStack, reagentStack)) return recipe;
        }
        return null;
    }
}