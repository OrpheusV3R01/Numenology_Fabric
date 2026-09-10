package numenology.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;

public class MagneticMixerRecipe {

    public final Ingredient baseFluid; // Слот 0
    public final Ingredient reagent;   // Слот 1
    public final int time;
    public final ItemStack result;
    public final String requiredKnowledge;

    public MagneticMixerRecipe(Ingredient baseFluid, Ingredient reagent, int time, ItemStack result, String requiredKnowledge) {
        this.baseFluid = baseFluid;
        this.reagent = reagent;
        this.time = time;
        this.result = result;
        this.requiredKnowledge = requiredKnowledge;
    }

    public boolean matches(ItemStack fluidStack, ItemStack reagentStack) {
        return baseFluid.test(fluidStack) && reagent.test(reagentStack);
    }
}