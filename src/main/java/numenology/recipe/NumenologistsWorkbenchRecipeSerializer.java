package numenology.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.collection.DefaultedList;

public class NumenologistsWorkbenchRecipeSerializer
        implements RecipeSerializer<NumenologistsWorkbenchRecipe> {

    // ===== JSON =====

    @Override
    public NumenologistsWorkbenchRecipe read(Identifier id, JsonObject json) {

        JsonArray patternArray = JsonHelper.getArray(json, "pattern");
        JsonObject keyObject = JsonHelper.getObject(json, "key");

        int height = patternArray.size();
        if (height < 1 || height > 3) {
            throw new JsonSyntaxException("Invalid pattern: " + height + " rows, expected 1..3");
        }

        String[] rows = new String[height];
        int width = -1;

        for (int i = 0; i < height; i++) {
            String row = JsonHelper.asString(patternArray.get(i), "pattern[" + i + "]");
            if (row.isEmpty()) {
                throw new JsonSyntaxException("Pattern row " + i + " is empty");
            }
            if (width == -1) {
                width = row.length();
            } else if (row.length() != width) {
                throw new JsonSyntaxException("Pattern rows must be the same length");
            }
            rows[i] = row;
        }

        if (width > 3) {
            throw new JsonSyntaxException("Invalid pattern: " + width + " columns, expected 1..3");
        }

        DefaultedList<Ingredient> ingredients =
                DefaultedList.ofSize(width * height, Ingredient.EMPTY);

        for (int y = 0; y < height; y++) {
            String row = rows[y];
            for (int x = 0; x < width; x++) {
                char symbol = row.charAt(x);
                Ingredient ingredient;

                if (symbol == ' ') {
                    ingredient = Ingredient.EMPTY;
                } else {
                    JsonElement element = keyObject.get(String.valueOf(symbol));
                    if (element == null) {
                        throw new JsonSyntaxException(
                                "Pattern references symbol '" + symbol + "' but it is missing in the key");
                    }
                    ingredient = Ingredient.fromJson(element);
                }

                ingredients.set(x + y * width, ingredient);
            }
        }

        JsonObject solution = json.has("solution") ? JsonHelper.getObject(json, "solution") : new JsonObject();
        int solutionNumen = JsonHelper.getInt(solution, "numen", 0);
        int solutionUmbra = JsonHelper.getInt(solution, "umbra", 0);
        int solutionLumen = JsonHelper.getInt(solution, "lumen", 0);

        if (solutionNumen < 0 || solutionUmbra < 0 || solutionLumen < 0) {
            throw new JsonSyntaxException("solution values must be non-negative");
        }

        int numenCost = JsonHelper.getInt(json, "numen_cost", 0);
        if (numenCost < 0) {
            throw new JsonSyntaxException("numen_cost must be non-negative");
        }

        String requiredKnowledge = JsonHelper.getString(json, "required_knowledge", "");

        ItemStack output = ShapedRecipe.outputFromJson(JsonHelper.getObject(json, "result"));

        return new NumenologistsWorkbenchRecipe(
                id,
                width, height, ingredients,
                solutionNumen, solutionUmbra, solutionLumen,
                numenCost, requiredKnowledge,
                output
        );
    }

    // ===== СЕТЬ =====

    @Override
    public NumenologistsWorkbenchRecipe read(Identifier id, PacketByteBuf buf) {

        int width = buf.readVarInt();
        int height = buf.readVarInt();

        DefaultedList<Ingredient> ingredients =
                DefaultedList.ofSize(width * height, Ingredient.EMPTY);

        for (int i = 0; i < ingredients.size(); i++) {
            ingredients.set(i, Ingredient.fromPacket(buf));
        }

        int solutionNumen = buf.readVarInt();
        int solutionUmbra = buf.readVarInt();
        int solutionLumen = buf.readVarInt();

        int numenCost = buf.readVarInt();
        String requiredKnowledge = buf.readString(32767);

        ItemStack output = buf.readItemStack();

        return new NumenologistsWorkbenchRecipe(
                id,
                width, height, ingredients,
                solutionNumen, solutionUmbra, solutionLumen,
                numenCost, requiredKnowledge,
                output
        );
    }

    @Override
    public void write(PacketByteBuf buf, NumenologistsWorkbenchRecipe recipe) {

        buf.writeVarInt(recipe.getWidth());
        buf.writeVarInt(recipe.getHeight());

        for (Ingredient ingredient : recipe.getIngredients()) {
            ingredient.write(buf);
        }

        buf.writeVarInt(recipe.getSolutionNumen());
        buf.writeVarInt(recipe.getSolutionUmbra());
        buf.writeVarInt(recipe.getSolutionLumen());

        buf.writeVarInt(recipe.getNumenCost());
        buf.writeString(recipe.getRequiredKnowledge());

        buf.writeItemStack(recipe.getOutput(null));
    }
}
