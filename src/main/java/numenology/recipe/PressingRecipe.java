package numenology.recipe;

import com.google.gson.JsonObject;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.world.World;
import numenology.block.custom.PressHeadType;

public class PressingRecipe implements Recipe<SimpleInventory> {
    private final Identifier id;
    private final ItemStack output;
    private final Ingredient input;
    private final Ingredient mold;
    private final PressHeadType requiredHead;

    public PressingRecipe(Identifier id, ItemStack output, Ingredient input, Ingredient mold, PressHeadType requiredHead) {
        this.id = id;
        this.output = output;
        this.input = input;
        this.mold = mold;
        this.requiredHead = requiredHead;
    }

    public Ingredient getInput() {
        return input;
    }

    public Ingredient getMold() {
        return mold;
    }

    public PressHeadType getRequiredHead() {
        return requiredHead;
    }

    @Override
    public boolean matches(SimpleInventory inventory, World world) {
        if (world.isClient()) return false;

        // Слот 0 - форма, Слот 1 - сырье
        return mold.test(inventory.getStack(0)) && input.test(inventory.getStack(1));
    }

    @Override
    public ItemStack craft(SimpleInventory inventory, DynamicRegistryManager registryManager) {
        return output.copy();
    }

    @Override
    public boolean fits(int width, int height) {
        return true;
    }

    // ИСПРАВЛЕНО: getResult заменен на getOutput
    @Override
    public ItemStack getOutput(DynamicRegistryManager registryManager) {
        return output.copy();
    }

    @Override
    public Identifier getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<PressingRecipe> {
        private Type() { }
        public static final Type INSTANCE = new Type();
        public static final String ID = "pressing";
    }

    public static class Serializer implements RecipeSerializer<PressingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final String ID = "pressing";

        @Override
        public PressingRecipe read(Identifier id, JsonObject json) {
            ItemStack output = net.minecraft.recipe.ShapedRecipe.outputFromJson(JsonHelper.getObject(json, "output"));
            Ingredient input = Ingredient.fromJson(JsonHelper.getObject(json, "input"));
            Ingredient mold = Ingredient.fromJson(JsonHelper.getObject(json, "mold"));

            String headString = JsonHelper.getString(json, "head", "none").toUpperCase();
            PressHeadType headType = PressHeadType.valueOf(headString);

            return new PressingRecipe(id, output, input, mold, headType);
        }

        @Override
        public PressingRecipe read(Identifier id, PacketByteBuf buf) {
            Ingredient input = Ingredient.fromPacket(buf);
            Ingredient mold = Ingredient.fromPacket(buf);
            ItemStack output = buf.readItemStack();
            PressHeadType headType = buf.readEnumConstant(PressHeadType.class);

            return new PressingRecipe(id, output, input, mold, headType);
        }

        @Override
        public void write(PacketByteBuf buf, PressingRecipe recipe) {
            recipe.input.write(buf);
            recipe.mold.write(buf);
            buf.writeItemStack(recipe.output);
            buf.writeEnumConstant(recipe.requiredHead);
        }
    }
}