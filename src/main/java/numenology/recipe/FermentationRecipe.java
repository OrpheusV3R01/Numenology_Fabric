package numenology.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;

public class FermentationRecipe {

    public final Ingredient baseJuice; // Слот сока (кувшин)
    public final Ingredient catalyst;  // Слот катализатора (может быть пустым)
    public final int time;             // Время в тиках
    public final ItemStack result;     // Результат
    public final String requiredKnowledge;

    public FermentationRecipe(Ingredient baseJuice, Ingredient catalyst, int time, ItemStack result, String requiredKnowledge) {
        this.baseJuice = baseJuice;
        this.catalyst = catalyst;
        this.time = time;
        this.result = result;
        this.requiredKnowledge = requiredKnowledge;
    }

    public boolean matches(ItemStack juiceStack, ItemStack catalystStack) {
        // Проверяем соответствие базового сока
        if (!baseJuice.test(juiceStack)) return false;

        // Если рецепт не требует катализатора — слот катализатора должен быть пуст
        if (catalyst.isEmpty()) {
            return catalystStack.isEmpty();
        }

        // Если катализатор требуется — проверяем его
        return catalyst.test(catalystStack);
    }
}