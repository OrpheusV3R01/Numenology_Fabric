package numenology.recipe;

import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import numenology.item.custom.PoisonVialItem;
import numenology.tag.ModTags;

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

            // Проверяем, является ли предмет оружием
            if (isPoisonableWeapon(stack)) {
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
            if (isPoisonableWeapon(stack)) {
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

        // Строковый тип яда берём у самого предмета — новые яды не придётся
        // дописывать сюда вручную.
        String poisonTypeStr = poisonItem.getType().getId();

        // Записываем NBT-данные яда на оружие (5 зарядов)
        var nbt = resultWeapon.getOrCreateNbt();
        var poisonNbt = nbt.getCompound("NumenologyPoison");
        poisonNbt.putString("Type", poisonTypeStr);
        poisonNbt.putInt("Charges", 5);
        nbt.put("NumenologyPoison", poisonNbt);

        return resultWeapon;
    }

    /**
     * Под смазывание идёт любое оружие ближнего боя: мечи, топоры и трезубцы
     * по классу, всё остальное — по тегу {@link ModTags.Items#POISONABLE_WEAPONS}.
     * Проверка по классу важна для оружия мода и сторонних модов: оно не обязано
     * попадать в наш тег, но смазываться должно так же, как ванильное.
     */
    public static boolean isPoisonableWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem
                || item instanceof AxeItem
                || item instanceof TridentItem
                || stack.isIn(ModTags.Items.POISONABLE_WEAPONS);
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