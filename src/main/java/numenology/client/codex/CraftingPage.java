package numenology.client.codex;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Optional;

public class CraftingPage extends BookPage {
    private final Identifier recipeId;
    private CraftingRecipe cachedRecipe;
    private final int xOffset;
    private final int yOffset;
    private final String textKey;

    private static final Identifier CRAFT_GRID_TEX =
            new Identifier("numenology", "textures/gui/crafting_grid.png");

    /**
     * Основной конструктор для комбинированных страниц (Текст + Рецепт)
     */
    public CraftingPage(String recipeId, int xOffset, int yOffset, String textKey) {
        this.recipeId = new Identifier(recipeId);
        this.xOffset = xOffset;
        this.yOffset = yOffset;
        this.textKey = textKey;
    }

    /**
     * Конструктор с поддержкой смещений (без текста)
     */
    public CraftingPage(String recipeId, int xOffset, int yOffset) {
        this(recipeId, xOffset, yOffset, "");
    }

    /**
     * Конструктор по умолчанию для обратной совместимости с CodexPanel
     */
    public CraftingPage(String recipeId) {
        this(recipeId, 0, 0, "");
    }

    private CraftingRecipe getRecipe() {
        if (cachedRecipe == null) {
            var world = MinecraftClient.getInstance().world;
            if (world != null) {
                Optional<?> recipe = world.getRecipeManager().get(recipeId);
                if (recipe.isPresent() && recipe.get() instanceof CraftingRecipe) {
                    this.cachedRecipe = (CraftingRecipe) recipe.get();
                }
            }
        }
        return cachedRecipe;
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr, int startX, int startY, int mouseX, int mouseY, boolean isRightPage) {
        // Базовая X координата страницы книги
        int pageX = startX + (isRightPage ? 140 : 35);
        int maxWidth = 95; // Доступная ширина для текста
        int currentY = startY;

        // 1. ОТРИСОВКА ТЕКСТА ОПИСАНИЯ РЕЦЕПТА (Масштаб 0.75f)
        if (textKey != null && !textKey.isEmpty()) {
            Text translatableText = Text.translatable(textKey);

            float textScale = 0.75f;
            int scaledWidth = (int)(maxWidth / textScale);
            var lines = tr.wrapLines(translatableText, scaledWidth);

            ctx.getMatrices().push();
            ctx.getMatrices().scale(textScale, textScale, 1f);

            int localOffsetY = 0;
            for (var line : lines) {
                ctx.drawText(tr, line,
                        (int)(pageX / textScale),
                        (int)((currentY + localOffsetY) / textScale),
                        0x333333,
                        false
                );
                localOffsetY += (tr.fontHeight + 2);
            }
            ctx.getMatrices().pop();

            // Сдвигаем текущую Y-координату для сетки крафта ниже текста
            currentY += localOffsetY + 6;
        }

        // 2. НАСТРОЙКА РАЗМЕРОВ И КООРДИНАТ СЕТКИ КРАФТА (Холст 128x128)
        int textureWidth = 128;
        int textureHeight = 128;

        float craftScale = 0.5f;
        int displayedWidth = (int) (textureWidth * craftScale);

        // Автоматическое центрирование по ширине страницы + смещения из JSON
        int gridX = pageX + (maxWidth - displayedWidth) / 2 + xOffset;
        int gridY = currentY + yOffset;

        CraftingRecipe recipe = getRecipe();
        if (recipe == null) {
            ctx.drawText(tr, "Рецепт не найден...", pageX, gridY + 10, 0xFF0000, false);
            return;
        }

        // ОТКРЫВАЕМ МАТРИЦУ ДЛЯ СИНХРОННОГО МАСШТАБИРОВАНИЯ
        ctx.getMatrices().push();
        ctx.getMatrices().translate(gridX, gridY, 0);
        ctx.getMatrices().scale(craftScale, craftScale, 1f);

        // Рисуем подложку вклейки
        ctx.drawTexture(CRAFT_GRID_TEX, 0, 0, 0, 0, textureWidth, textureHeight, textureWidth, textureHeight);

        // 3. КООРДИНАТЫ СЛОТОВ ДЛЯ ШАБЛОНА СЕТКИ 3х3 (128x128)
        // Подогнаны под нарисованные ячейки crafting_grid.png:
        // ячейки 23x24 с шагом 25, предмет 16x16 центрируется в них.
        int[][] slotCoordinates = new int[][] {
                {31, 28}, {56, 28}, {81, 28},  // Верхний ряд (слоты 0, 1, 2)
                {31, 52}, {56, 52}, {81, 52},  // Средний ряд  (слоты 3, 4, 5)
                {31, 77}, {56, 77}, {81, 77}   // Нижний ряд   (слоты 6, 7, 8)
        };

        // 4. ПРАВИЛЬНАЯ РАСКЛАДКА ИНГРЕДИЕНТОВ
        if (recipe instanceof ShapedRecipe shaped) {
            int recipeWidth = shaped.getWidth();
            int recipeHeight = shaped.getHeight();
            var ingredients = recipe.getIngredients();

            for (int row = 0; row < recipeHeight; row++) {
                for (int col = 0; col < recipeWidth; col++) {
                    int ingredientIndex = row * recipeWidth + col;
                    int slotIndex = row * 3 + col; // Преобразование позиции в ячейку сетки 3х3

                    if (ingredientIndex < ingredients.size() && slotIndex < slotCoordinates.length) {
                        renderIngredient(ctx, ingredients.get(ingredientIndex), slotCoordinates[slotIndex][0], slotCoordinates[slotIndex][1]);
                    }
                }
            }
        } else {
            // Для бесформенных рецептов (ShapelessRecipe) заполняем ячейки по порядку
            var ingredients = recipe.getIngredients();
            for (int i = 0; i < ingredients.size() && i < slotCoordinates.length; i++) {
                renderIngredient(ctx, ingredients.get(i), slotCoordinates[i][0], slotCoordinates[i][1]);
            }
        }

        // Закрываем матрицу крафта
        ctx.getMatrices().pop();
    }

    private void renderIngredient(DrawContext ctx, Ingredient ingredient, int localX, int localY) {
        if (ingredient.isEmpty()) return;

        ItemStack[] matchingStacks = ingredient.getMatchingStacks();
        if (matchingStacks.length > 0) {
            int index = (int) ((System.currentTimeMillis() / 1000) % matchingStacks.length);
            ctx.drawItem(matchingStacks[index], localX, localY);
        }
    }
}