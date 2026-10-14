package numenology.recipe;

import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.AxeItem;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import numenology.item.ModItems;
import numenology.item.custom.PoisonVialItem;

public class WeaponPoisoningRecipe extends SpecialCraftingRecipe {
    public WeaponPoisoningRecipe(Identifier id, CraftingRecipeCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(RecipeInputInventory inventory, World world) {
        boolean foundWeapon = false;
        boolean foundPoison = false;

        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) continue;

            // Проверяем, является ли предмет оружием (мечи, топоры)
            if (stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem) {
                if (foundWeapon) return false; // Оружие должно быть только одно
                foundWeapon = true;
            }
            // Проверяем, является ли предмет нашим ядом
            else if (stack.getItem() instanceof PoisonVialItem) {
                if (foundPoison) return false; // Яд должен быть только один
                foundPoison = true;
            } else {
                return false; // Любой третий лишний предмет ломает рецепт
            }
        }

        return foundWeapon && foundPoison;
    }

    @Override
    public ItemStack craft(RecipeInputInventory inventory, DynamicRegistryManager registryManager) {
        ItemStack weaponStack = ItemStack.EMPTY;
        PoisonVialItem poisonItem = null;

        // Ищем оружие и яд в сетке
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem) {
                weaponStack = stack;
            } else if (stack.getItem() instanceof PoisonVialItem poison) {
                poisonItem = poison;
            }
        }

        if (weaponStack.isEmpty() || poisonItem == null) {
            return ItemStack.EMPTY;
        }

        // Создаем копию оружия со всеми его повреждениями и зачарованиями
        ItemStack resultWeapon = weaponStack.copy();
        resultWeapon.setCount(1);

        // Определяем строковый тип яда на основе предмета
        String poisonTypeStr = "numbness";
        if (poisonItem == ModItems.CLOUDED_GAZE_POISON) {
            poisonTypeStr = "clouded_gaze";
        }

        // Записываем NBT-данные яда на оружие (5 зарядов)
        var nbt = resultWeapon.getOrCreateNbt();
        var poisonNbt = nbt.getCompound("NumenologyPoison");
        poisonNbt.putString("Type", poisonTypeStr);
        poisonNbt.putInt("Charges", 5);
        nbt.put("NumenologyPoison", poisonNbt);

        return resultWeapon;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.WEAPON_POISONING_SERIALIZER;
    }
}