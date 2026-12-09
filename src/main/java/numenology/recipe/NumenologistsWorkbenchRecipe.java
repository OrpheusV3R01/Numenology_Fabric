package numenology.recipe;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

/**
 * Рецепт «Артефактория Нуменолога»: сетка 3×3 по образцу shaped-рецепта,
 * плюс три вида растворов смолы и стоимость в Нумене.
 */
public class NumenologistsWorkbenchRecipe implements Recipe<Inventory> {

    private final Identifier id;

    private final int width;
    private final int height;
    private final DefaultedList<Ingredient> ingredients;

    private final int solutionNumen;
    private final int solutionUmbra;
    private final int solutionLumen;

    private final int numenCost;
    private final String requiredKnowledge;

    private final ItemStack output;

    public NumenologistsWorkbenchRecipe(Identifier id,
                                        int width, int height,
                                        DefaultedList<Ingredient> ingredients,
                                        int solutionNumen, int solutionUmbra, int solutionLumen,
                                        int numenCost, String requiredKnowledge,
                                        ItemStack output) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.ingredients = ingredients;
        this.solutionNumen = solutionNumen;
        this.solutionUmbra = solutionUmbra;
        this.solutionLumen = solutionLumen;
        this.numenCost = numenCost;
        this.requiredKnowledge = requiredKnowledge == null ? "" : requiredKnowledge;
        this.output = output;
    }

    // ===== СОВПАДЕНИЕ С СЕТКОЙ =====

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (inventory.size() < 9) return false;

        for (int offsetY = 0; offsetY <= 3 - this.height; offsetY++) {
            for (int offsetX = 0; offsetX <= 3 - this.width; offsetX++) {
                if (this.matchesAt(inventory, offsetX, offsetY)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Проверка совпадения с конкретным смещением — используется и при списании ингредиентов. */
    public boolean matchesAt(Inventory inventory, int offsetX, int offsetY) {
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                int patternX = x - offsetX;
                int patternY = y - offsetY;

                Ingredient ingredient = Ingredient.EMPTY;
                if (patternX >= 0 && patternY >= 0
                        && patternX < this.width && patternY < this.height) {
                    ingredient = this.ingredients.get(patternX + patternY * this.width);
                }

                if (!ingredient.test(inventory.getStack(x + y * 3))) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public ItemStack craft(Inventory inventory, DynamicRegistryManager registryManager) {
        return this.output.copy();
    }

    @Override
    public boolean fits(int width, int height) {
        return width <= 3 && height <= 3;
    }

    @Override
    public ItemStack getOutput(DynamicRegistryManager registryManager) {
        return this.output;
    }

    @Override
    public DefaultedList<Ingredient> getIngredients() {
        return this.ingredients;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.NUMENOLOGISTS_WORKBENCH_SERIALIZER;
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.NUMENOLOGISTS_WORKBENCH_TYPE;
    }

    // ===== ДОСТУП =====

    public int getWidth() { return this.width; }

    public int getHeight() { return this.height; }

    public int getSolutionNumen() { return this.solutionNumen; }

    public int getSolutionUmbra() { return this.solutionUmbra; }

    public int getSolutionLumen() { return this.solutionLumen; }

    public int getNumenCost() { return this.numenCost; }

    public String getRequiredKnowledge() { return this.requiredKnowledge; }
}
