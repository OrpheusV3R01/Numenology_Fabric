package numenology.client.codex;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import numenology.research.KnowledgeManager;
import numenology.research.KnowledgeRegistry;
import numenology.research.PlayerKnowledge;
import numenology.research.ResearchPageEntry;
import numenology.research.ResearchPageRegistry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resource.Resource;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class CodexPanel {

    private final int x, y, width, height;

    private int drawX, drawY;
    private final int bookWidth = 256;
    private final int bookHeight = 256;

    private List<BookPage> cachedPages = new ArrayList<>();
    private String cachedResearch = null;
    private long cachedRevision = -1;

    private static final Identifier PAGE_BUTTONS =
            new Identifier("numenology", "textures/gui/page_buttons.png");

    private static final Identifier NODE_STAMPS =
            new Identifier("numenology", "textures/gui/node_stamps.png");

    private enum State {
        CATEGORY,
        ENTRY
    }

    private enum NodeState {
        COMPLETED,
        SUSPECTED,
        LOCKED
    }

    private enum Category {
        NATURAL_SCIENCE,
        BASICS,        // Основы
        ALCHEMY,       // Алхимия
        ARTIFACTORING  // Артефакторика
    }

    private Category currentCategory = Category.BASICS;

    private State state = State.CATEGORY;

    private static class Node {
        String id;
        Category category; // Локальная привязка к кругу
        int x;
        int y;

        Node(String id, Category category, int x, int y) {
            this.id = id;
            this.category = category;
            this.x = x;
            this.y = y;
        }
    }

    private final List<String> suspectedList = new ArrayList<>();
    private final List<String> completedList = new ArrayList<>();
    private final Set<String> suspectedPageResearch = new HashSet<>();

    private final List<Node> nodeLayout = List.of(
            // ==========================================
            // 0 КРУГ: ЕСТЕСТВОЗНАНИЕ
            // ==========================================
            new Node("numenology:natural_science", Category.NATURAL_SCIENCE, 180, 45),
            new Node("numenology:mechanical_pressing", Category.NATURAL_SCIENCE, 180, 75),
            new Node("numenology:defensive_equipment", Category.NATURAL_SCIENCE, 150, 75),

            // ==========================================
            // 1 КРУГ: ОСНОВЫ
            // ==========================================
            new Node("numenology:first_contact_numen", Category.BASICS, 180, 45),
            new Node("numenology:hematite_processing", Category.BASICS, 180, 75),
            new Node("numenology:crucible_basics", Category.BASICS, 150, 75),
            new Node("numenology:numen_transmutation_tier1", Category.BASICS, 150, 105),

            new Node("numenology:magic_flora", Category.BASICS, 210, 50),
            new Node("numenology:nodes_and_aspects", Category.BASICS, 210, 80),
            new Node("numenology:force_unleashed", Category.BASICS, 210, 110),

            new Node("numenology:heated_forge", Category.BASICS, 180, 105),
            new Node("numenology:molten_steel", Category.BASICS, 180, 135),
            new Node("numenology:research_tools", Category.BASICS, 180, 165),

            // ==========================================
            // 2 КРУГ: АЛХИМИЯ
            // ==========================================
            // Родительская нода-дубликат для ветки кулинарии (слева сверху)
            new Node("numenology:numen_transmutation_tier1", Category.ALCHEMY, 180, 105),
            new Node("numenology:miraculous_cooking", Category.ALCHEMY, 150, 95),

            // Основная ветка брожения и перегонки (справа)
            new Node("numenology:intoxicating_aroma", Category.ALCHEMY, 200, 75),
            new Node("numenology:fractional_distillation", Category.ALCHEMY, 190, 45),
            new Node("numenology:magnetic_synthesis", Category.ALCHEMY, 160, 45),
            new Node("numenology:lethal_drinks", Category.ALCHEMY, 150, 70)
    );

    private String selectedResearch = null;
    private int pageIndex = 0;

    // Кэш categories.json: читается один раз на открытие экрана
    private record CategoryData(String titleKey, String homePageKey, String iconItem, Set<String> researchIds) {}

    private Map<String, CategoryData> categoryCache = null;

    private Map<String, CategoryData> categories() {
        if (categoryCache != null) return categoryCache;

        categoryCache = new HashMap<>();
        MinecraftClient client = MinecraftClient.getInstance();
        Identifier jsonPath = new Identifier("numenology", "numenology_codex/categories.json");

        try {
            Optional<Resource> resource = client.getResourceManager().getResource(jsonPath);
            if (resource.isPresent()) {
                try (InputStreamReader reader = new InputStreamReader(resource.get().getInputStream(), StandardCharsets.UTF_8)) {
                    JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
                    JsonArray categoriesArray = jsonObject.getAsJsonArray("categories");

                    for (JsonElement element : categoriesArray) {
                        JsonObject catObj = element.getAsJsonObject();
                        String id = catObj.get("id").getAsString();

                        Set<String> researchIds = new HashSet<>();
                        if (catObj.has("research_ids")) {
                            for (JsonElement resIdElement : catObj.getAsJsonArray("research_ids")) {
                                researchIds.add(resIdElement.getAsString());
                            }
                        }

                        categoryCache.put(id, new CategoryData(
                                catObj.has("title_key") ? catObj.get("title_key").getAsString() : "",
                                catObj.has("home_page_key") ? catObj.get("home_page_key").getAsString() : "",
                                catObj.has("icon_item") ? catObj.get("icon_item").getAsString() : "",
                                researchIds
                        ));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return categoryCache;
    }

    private String getCategoryId(Category cat) {
        return switch (cat) {
            case NATURAL_SCIENCE -> "circle_0";
            case BASICS -> "circle_1";
            case ALCHEMY -> "circle_2";
            case ARTIFACTORING -> "circle_3";
        };
    }

    public CodexPanel(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    private Node findNode(Category cat, String id) {
        for (Node node : nodeLayout) {
            if (node.category == cat && node.id.equals(id)) {
                return node;
            }
        }
        return null;
    }

    private void drawPageButtons(DrawContext ctx, int mouseX, int mouseY) {

        final float scale = 1.0f;
        int buttonSize = 64; // При масштабе 1.0f ширина кнопки равна 64 px

        // === КООРДИНАТЫ СТРЕЛОК (меняйте числа от 0 до 256) ===
        int leftButtonX = - 23;   // Смещение левой стрелки от левого края (20 px)
        int rightButtonX = 221; // Смещение правой стрелки (256 - 64 - 20 = 172 px)
        int buttonsY = 140;     // Смещение обеих стрелок по высоте (вниз)

        int leftX = drawX + leftButtonX;
        int rightX = drawX + rightButtonX;
        int y = drawY + buttonsY;

        // ===== ЛЕВАЯ КНОПКА =====
        boolean leftEnabled = pageIndex > 0;

        boolean leftHovered =
                mouseX >= leftX && mouseX <= leftX + buttonSize &&
                        mouseY >= y && mouseY <= y + buttonSize;

        int uLeft = 0;
        int vLeft;

        if (!leftEnabled) vLeft = 128;
        else if (leftHovered) vLeft = 64;
        else vLeft = 0;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(leftX, y, 0);
        ctx.getMatrices().scale(scale, scale, 1f);

        ctx.drawTexture(PAGE_BUTTONS, 0, 0, uLeft, vLeft, 64, 64, 128, 192);

        ctx.getMatrices().pop();

        // ===== ПРАВАЯ КНОПКА =====
        boolean rightEnabled = pageIndex + 2 < cachedPages.size();

        boolean rightHovered =
                mouseX >= rightX && mouseX <= rightX + buttonSize &&
                        mouseY >= y && mouseY <= y + buttonSize;

        int uRight = 64;
        int vRight;

        if (!rightEnabled) vRight = 128;
        else if (rightHovered) vRight = 64;
        else vRight = 0;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(rightX, y, 0);
        ctx.getMatrices().scale(scale, scale, 1f);

        ctx.drawTexture(PAGE_BUTTONS, 0, 0, uRight, vRight, 64, 64, 128, 192);

        ctx.getMatrices().pop();
    }

    public void update() {
        suspectedList.clear();
        completedList.clear();
        suspectedPageResearch.clear();

        var client = MinecraftClient.getInstance();
        if (client.player == null) return;

        var data = KnowledgeManager.getUnsafeClient(client.player.getUuid());

        suspectedList.addAll(data.getAllSuspected().keySet());
        completedList.addAll(data.getCompleted());

        // Отмечаем исследования, у которых есть подозреваемая доп. страница
        for (String pageId : data.getAllSuspectedPages().keySet()) {
            ResearchPageEntry entry = ResearchPageRegistry.get(pageId);
            if (entry != null) {
                suspectedPageResearch.add(entry.researchId);
            }
        }
    }

    public void render(DrawContext ctx, int mouseX, int mouseY) {

        drawX = x + (width - bookWidth) / 2;
        drawY = y + (height - bookHeight) / 2;

        Identifier texture = new Identifier("numenology", "textures/gui/codex_book.png");

        ctx.drawTexture(texture,
                drawX, drawY,
                0, 0,
                bookWidth, bookHeight,
                512, 512);

        int mid = drawX + bookWidth / 2 - 6;

        drawCategoryTabs(ctx, mouseX, mouseY);

        if (state == State.CATEGORY) {
            renderCategory(ctx, mouseX, mouseY, mid);
        } else {
            renderEntry(ctx, mouseX, mouseY, mid);
        }

        if (state == State.ENTRY) {
            drawPageButtons(ctx, mouseX, mouseY);
        }
    }

    private void setCategory(Category category) {
        this.currentCategory = category;
        this.selectedResearch = null;
        this.pageIndex = 0;
        this.state = State.CATEGORY;
    }

    private void renderCategory(DrawContext ctx, int mouseX, int mouseY, int mid) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        int leftX = drawX + 35;
        int rightX = mid + 40;
        int topY = drawY + 45;
        int maxWidth = (bookWidth / 2) - 40;

        Text titleText = Text.translatable(getCategoryJsonKey(currentCategory, "title_key"));
        float titleScale = 0.9f;

        drawWrappedScaledText(ctx, tr,
                titleText,
                leftX,
                topY,
                maxWidth,
                0x004040,
                titleScale
        );

        int scaledTitleWidth = (int)(maxWidth / titleScale);
        var titleLines = tr.wrapLines(titleText, scaledTitleWidth);
        int titleHeight = (int)(titleLines.size() * (tr.fontHeight + 2) * titleScale);

        int descY = topY + titleHeight + 8;

        drawWrappedScaledText(ctx, tr,
                Text.translatable(getCategoryJsonKey(currentCategory, "home_page_key")),
                leftX,
                descY,
                maxWidth,
                0x004040,
                0.7f
        );

        // РЕНДЕР ЛИНИЙ (ДО НОД)
        for (Node node : nodeLayout) {
            if (node.category != currentCategory) continue;
            if (!belongsToCategory(node.id)) continue;

            if (getNodeState(node.id) == NodeState.LOCKED) continue;

            var entry = KnowledgeRegistry.get(node.id);
            if (entry == null) continue;

            for (String depId : entry.requirements) {
                Node parent = findNode(currentCategory, depId);
                if (parent == null) continue;
                if (!belongsToCategory(parent.id)) continue;

                if (getNodeState(parent.id) != NodeState.LOCKED) {
                    drawConnection(ctx, node, parent);
                }
            }
        }

        // 1. РЕНДЕР ВСЕХ НОД
        for (Node node : nodeLayout) {
            if (node.category != currentCategory) continue;
            if (!belongsToCategory(node.id)) continue;
            if (getNodeState(node.id) == NodeState.LOCKED) continue;

            int nodeX = drawX + node.x;
            int nodeY = drawY + node.y;

            drawNode(ctx, tr, node.id, nodeX, nodeY, mouseX, mouseY);
        }

        // 2. ФИНАЛЬНЫЙ ПРОХОД: РЕНДЕР ПОДСКАЗКИ ПОВЕРХ ВСЕГО
        for (Node node : nodeLayout) {
            if (node.category != currentCategory) continue;
            if (!belongsToCategory(node.id)) continue;
            if (getNodeState(node.id) == NodeState.LOCKED) continue;

            int nodeX = drawX + node.x;
            int nodeY = drawY + node.y;

            // Проверяем наведение по размеру марки 24x24
            if (mouseX >= nodeX - 4 && mouseX <= nodeX + 20 &&
                    mouseY >= nodeY - 4 && mouseY <= nodeY + 20) {

                Text title = Text.translatable(KnowledgeRegistry.getTitleKey(node.id));
                drawNodeTooltip(ctx, tr, title, mouseX, mouseY);
                break; // Нашли активную ноду — больше искать не нужно
            }
        }
    }

    private void renderEntry(DrawContext ctx, int mouseX, int mouseY, int mid) {
        if (selectedResearch == null) return;
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        boolean researchChanged = !selectedResearch.equals(cachedResearch);
        long revision = KnowledgeManager.getClientRevision();

        // Перечитываем страницы не только при смене исследования,
        // но и когда набор знаний изменился (вставили записку-страницу).
        if (researchChanged || revision != cachedRevision) {
            if (researchChanged) {
                pageIndex = 0;
            }

            cachedResearch = selectedResearch;
            cachedRevision = revision;
            cachedPages = loadResearchPages(selectedResearch);

            // Страниц могло стать меньше — не оставляем пустой разворот
            int maxStart = Math.max(0, cachedPages.size() - 1);
            if (pageIndex > maxStart) pageIndex = maxStart;
            if (pageIndex % 2 != 0) pageIndex--;
        }

        int leftX = drawX + 40;
        int topY = drawY + 45;

        if (pageIndex == 0) {
            drawWrappedScaledTextCentered(ctx, tr,
                    Text.translatable(KnowledgeRegistry.getTitleKey(selectedResearch)),
                    leftX + ((bookWidth / 2 - 60) / 2) + 5,
                    topY,
                    (bookWidth / 2) - 60,
                    0x2E2E2E,
                    0.9f
            );
        }

        int firstPageOffset = drawY + 70;
        int standardPageOffset = drawY + 50;

        // 1. Левая страница
        if (pageIndex < cachedPages.size()) {
            int y = (pageIndex == 0) ? firstPageOffset : standardPageOffset;
            cachedPages.get(pageIndex).render(ctx, tr, drawX, y, mouseX, mouseY, false);
        }

        // 2. Правая страница
        if (pageIndex + 1 < cachedPages.size()) {
            int y = standardPageOffset;
            cachedPages.get(pageIndex + 1).render(ctx, tr, drawX, y, mouseX, mouseY, true);
        }
    }

    private NodeState getNodeState(String id) {
        if (completedList.contains(id)) return NodeState.COMPLETED;
        if (suspectedList.contains(id)) return NodeState.SUSPECTED;
        return NodeState.LOCKED;
    }

    private boolean belongsToCategory(String id) {
        CategoryData data = categories().get(getCategoryId(currentCategory));
        return data != null && data.researchIds().contains(id);
    }

    private void drawNode(DrawContext ctx, TextRenderer tr, String id,
                          int nodeX, int nodeY,
                          int mouseX, int mouseY) {

        NodeState state = getNodeState(id);
        if (state == NodeState.LOCKED) return;

        ItemStack stack = KnowledgeRegistry.getIcon(id);

        // 1. Отрисовка подложки-марки
        int stampV = (state == NodeState.COMPLETED) ? 24 : 0;
        ctx.drawTexture(NODE_STAMPS, nodeX - 4, nodeY - 4, 0, stampV, 24, 24, 24, 48);

        // 2. Отрисовка предмета
        switch (state) {
            case COMPLETED -> ctx.drawItem(stack, nodeX, nodeY);

            case SUSPECTED -> {
                ctx.drawItem(stack, nodeX, nodeY);

                float time = (System.currentTimeMillis() % 2000) / 2000f;
                float pulse = (float)((Math.sin(time * Math.PI * 2) + 1f) / 2f);

                int alpha = (int)(pulse * 80);
                ctx.fill(nodeX, nodeY, nodeX + 16, nodeY + 16, (alpha << 24));
            }

            case LOCKED -> {}
        }

        // 3. Золотая отметка: у исследования есть подозреваемая доп. страница
        if (suspectedPageResearch.contains(id)) {
            ctx.fill(nodeX + 13, nodeY - 4, nodeX + 19, nodeY + 2, 0xFF3A2A00);
            ctx.fill(nodeX + 14, nodeY - 3, nodeX + 18, nodeY + 1, 0xFFFFC640);
        }
    }

    private void drawNodeTooltip(DrawContext ctx, TextRenderer tr, Text text, int mouseX, int mouseY) {
        int padding = 4;
        int textWidth = tr.getWidth(text);
        int textHeight = tr.fontHeight;

        // Позиция всплывающего окна чуть правее и ниже курсора
        int tooltipX = mouseX + 8;
        int tooltipY = mouseY - 6;

        int boxWidth = textWidth + padding * 2;
        int boxHeight = textHeight + padding * 2;

        // Защита от вылета за правый край экрана
        if (tooltipX + boxWidth > drawX + bookWidth) {
            tooltipX = mouseX - boxWidth - 4;
        }

        ctx.getMatrices().push();
        // z = 400 гарантирует, что подсказка будет выше любых иконок предметов
        ctx.getMatrices().translate(0, 0, 400.0f);

        // 1. Рамка и фон подложки (стиль пергаментной записки)
        int bgBorder = 0xFF5A4A3A; // Темно-коричневый чернильный контур
        int bgColor   = 0xFFF1E6D0; // Светлый винтажный пергамент

        // Внешняя рамка
        ctx.fill(tooltipX - 1, tooltipY - 1, tooltipX + boxWidth + 1, tooltipY + boxHeight + 1, bgBorder);
        // Внутреннее поле
        ctx.fill(tooltipX, tooltipY, tooltipX + boxWidth, tooltipY + boxHeight, bgColor);

        // 2. Сам текст (темно-серый/чернильный цвет)
        ctx.drawText(tr, text, tooltipX + padding, tooltipY + padding, 0x2A2015, false);

        ctx.getMatrices().pop();
    }

    public boolean mouseClicked(double mouseX, double mouseY) {

        if (state == State.CATEGORY) {
            for (Node node : nodeLayout) {
                if (node.category != currentCategory) continue;
                if (!belongsToCategory(node.id)) continue;

                int nodeX = drawX + node.x;
                int nodeY = drawY + node.y;

                if (inside(mouseX, mouseY, nodeX, nodeY)) {
                    NodeState nodeState = getNodeState(node.id);
                    if (nodeState == NodeState.LOCKED) continue;

                    if (nodeState == NodeState.COMPLETED) {
                        selectedResearch = node.id;
                        state = State.ENTRY;
                    } else if (nodeState == NodeState.SUSPECTED) {
                        selectedResearch = node.id;
                    }
                    return true;
                }
            }
        }

        if (state == State.ENTRY) {

            int buttonSize = 64;

            // Координаты берем точно такие же, как в drawPageButtons:
            int leftX = drawX - 23;
            int rightX = drawX + 221;
            int y = drawY + 140;

            // ← Левая кнопка
            if (mouseX >= leftX && mouseX <= leftX + buttonSize &&
                    mouseY >= y && mouseY <= y + buttonSize) {
                if (pageIndex > 0) {
                    pageIndex -= 2;
                }
                return true;
            }

            // → Правая кнопка (заменено rightY на y)
            if (mouseX >= rightX && mouseX <= rightX + buttonSize &&
                    mouseY >= y && mouseY <= y + buttonSize) {
                if (pageIndex + 2 < cachedPages.size()) {
                    pageIndex += 2;
                }
                return true;
            }
        }

        int tabX = drawX - 5;
        int tabY = drawY + 50;
        int tabWidth = 24;
        int tabHeight = 20;

        Category[] categories = Category.values();

        for (int i = 0; i < categories.length; i++) {

            int y = tabY + i * (tabHeight + 4);

            if (mouseX >= tabX && mouseX <= tabX + tabWidth &&
                    mouseY >= y && mouseY <= y + tabHeight) {

                setCategory(categories[i]);
                return true;
            }
        }

        if (state == State.ENTRY) {
            state = State.CATEGORY;
            return true;
        }

        return false;
    }

    private List<BookPage> loadResearchPages(String researchId) {
        List<BookPage> pages = new ArrayList<>();
        if (researchId == null) return pages;

        // Базовые страницы исследования
        String pathId = researchId.contains(":") ? researchId.split(":")[1] : researchId;
        pages.addAll(loadPageResource(new Identifier("numenology", "research/" + pathId + ".json")));

        // Изученные дополнительные страницы — в порядке регистрации
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            PlayerKnowledge data = KnowledgeManager.getUnsafeClient(client.player.getUuid());

            for (ResearchPageEntry page : ResearchPageRegistry.getForResearch(researchId)) {
                if (data.hasCompletedPage(page.id)) {
                    pages.addAll(loadPageResource(page.content));
                }
            }
        }

        if (pages.isEmpty()) {
            pages.add(new TextPage(KnowledgeRegistry.getDescKey(researchId)));
        }

        return pages;
    }

    private List<BookPage> loadPageResource(Identifier jsonPath) {
        List<BookPage> pages = new ArrayList<>();
        MinecraftClient client = MinecraftClient.getInstance();

        try {
            Optional<Resource> resourceOpt = client.getResourceManager().getResource(jsonPath);
            if (resourceOpt.isEmpty()) return pages;

            try (InputStreamReader reader = new InputStreamReader(resourceOpt.get().getInputStream(), StandardCharsets.UTF_8)) {
                JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
                if (!jsonObject.has("pages")) return pages;

                JsonArray pagesArray = jsonObject.getAsJsonArray("pages");
                for (JsonElement element : pagesArray) {
                    JsonObject pageObj = element.getAsJsonObject();
                    String type = pageObj.get("type").getAsString();

                    if ("text".equals(type)) {
                        String textKey = pageObj.get("text").getAsString();
                        pages.add(new TextPage(textKey));
                    } else if ("crafting".equals(type)) {
                        String recipeId = pageObj.get("recipe").getAsString();
                        String textKey = pageObj.has("text") ? pageObj.get("text").getAsString() : "";

                        int xOffset = pageObj.has("x_offset") ? pageObj.get("x_offset").getAsInt() : 0;
                        int yOffset = pageObj.has("y_offset") ? pageObj.get("y_offset").getAsInt() : 0;

                        pages.add(new CraftingPage(recipeId, xOffset, yOffset, textKey));
                    } else if ("image".equals(type)) {
                        String textKey = pageObj.has("text") ? pageObj.get("text").getAsString() : "";
                        String imagePath = pageObj.get("image").getAsString();

                        int imgWidth = pageObj.has("width") ? pageObj.get("width").getAsInt() : 128;
                        int imgHeight = pageObj.has("height") ? pageObj.get("height").getAsInt() : 128;

                        int xOffset = pageObj.has("x_offset") ? pageObj.get("x_offset").getAsInt() : 0;
                        int yOffset = pageObj.has("y_offset") ? pageObj.get("y_offset").getAsInt() : 0;

                        float scale = pageObj.has("scale") ? pageObj.get("scale").getAsFloat() : 1.0f;

                        pages.add(new ImagePage(textKey, imagePath, imgWidth, imgHeight, xOffset, yOffset, scale));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return pages;
    }

    private boolean inside(double mx, double my, int x, int y) {
        return mx >= x - 4 && mx <= x + 20 && my >= y - 4 && my <= y + 20;
    }

    public String getSelectedResearch() {
        return selectedResearch;
    }

    // Выбрана ли нода, которую можно закрепить прямо сейчас
    public boolean isSelectedSuspected() {
        return selectedResearch != null && suspectedList.contains(selectedResearch);
    }

    public boolean isSelectedCompleted() {
        return completedList.contains(selectedResearch);
    }

    private void drawScaledText(DrawContext ctx, TextRenderer tr, Text text,
                                int x, int y, int color, float scale) {

        ctx.getMatrices().push();
        ctx.getMatrices().scale(scale, scale, 1f);

        ctx.drawText(tr, text,
                (int)(x / scale),
                (int)(y / scale),
                color,
                false
        );

        ctx.getMatrices().pop();
    }

    private void drawConnection(DrawContext ctx, Node a, Node b) {

        int x1 = drawX + a.x + 8;
        int y1 = drawY + a.y + 8;

        int x2 = drawX + b.x + 8;
        int y2 = drawY + b.y + 8;

        drawLine(ctx, x1, y1, x2, y2);
    }

    private void drawLine(DrawContext ctx, int x1, int y1, int x2, int y2) {

        int dx = x2 - x1;
        int dy = y2 - y1;

        int steps = Math.max(Math.abs(dx), Math.abs(dy));

        for (int i = 0; i <= steps; i++) {
            int x = x1 + dx * i / steps;
            int y = y1 + dy * i / steps;

            // 0xFF5A4A3A — чернильно-коричневый цвет линий под цвет марки
            ctx.fill(x, y, x + 1, y + 1, 0xFF648CD1);
        }
    }

    private void drawWrappedScaledText(DrawContext ctx, TextRenderer tr, Text text,
                                       int x, int y, int maxWidth,
                                       int color, float scale) {

        int scaledWidth = (int)(maxWidth / scale);
        var lines = tr.wrapLines(text, scaledWidth);

        int offsetY = 0;

        ctx.getMatrices().push();
        ctx.getMatrices().scale(scale, scale, 1f);

        for (var line : lines) {
            ctx.drawText(tr, line,
                    (int)(x / scale),
                    (int)((y + offsetY) / scale),
                    color,
                    false
            );
            offsetY += (int)((tr.fontHeight + 2));
        }

        ctx.getMatrices().pop();
    }

    private void drawWrappedScaledTextCentered(DrawContext ctx, TextRenderer tr, Text text,
                                               int x, int y, int maxWidth,
                                               int color, float scale) {

        int scaledWidth = (int)(maxWidth / scale);
        var lines = tr.wrapLines(text, scaledWidth);

        int offsetY = 0;

        ctx.getMatrices().push();
        ctx.getMatrices().scale(scale, scale, 1f);

        for (var line : lines) {

            int lineWidth = tr.getWidth(line);

            ctx.drawText(tr, line,
                    (int)((x - lineWidth / 2) / scale),
                    (int)((y + offsetY) / scale),
                    color,
                    false
            );

            offsetY += (tr.fontHeight + 2);
        }

        ctx.getMatrices().pop();
    }

    private void drawCategoryTabs(DrawContext ctx, int mouseX, int mouseY) {

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;

        int tabX = drawX - 7;
        int tabY = drawY + 50;
        int tabWidth = 24;
        int tabHeight = 20;

        Category[] categories = Category.values();

        for (int i = 0; i < categories.length; i++) {

            Category cat = categories[i];
            int y = tabY + i * (tabHeight + 2);

            boolean hovered =
                    mouseX >= tabX && mouseX <= tabX + tabWidth &&
                            mouseY >= y && mouseY <= y + tabHeight;

            boolean active = currentCategory == cat;

            int color = active
                    ? 0xFFBFA76A
                    : hovered ? 0xFF8C7A4F : 0xFF5A5035;

            Identifier tabs = new Identifier("numenology", "textures/gui/codex_tabs.png");

            int u = 0;
            int v = 0;

            if (active) {
                v = 40;
            } else if (hovered) {
                v = 20;
            }

            ctx.drawTexture(
                    tabs,
                    tabX, y,
                    u, v,
                    tabWidth, 20,
                    32, 60
            );

            ItemStack icon = getCategoryIcon(cat);

            if (!icon.isEmpty()) {
                ctx.getMatrices().push();

                float scale = 0.75f;
                ctx.getMatrices().translate(tabX + 10, y + 4, 0);
                ctx.getMatrices().scale(scale, scale, 1f);

                ctx.drawItem(icon, 0, 0);

                ctx.getMatrices().pop();
            }
        }
    }

    private String getCategoryShortName(Category cat) {
        return switch (cat) {
            case NATURAL_SCIENCE -> "О";
            case BASICS -> "О";
            case ALCHEMY -> "А";
            case ARTIFACTORING -> "А";
        };
    }

    private ItemStack getCategoryIcon(Category cat) {
        String iconItemId = getCategoryJsonKey(cat, "icon_item");
        try {
            var item = net.minecraft.registry.Registries.ITEM.get(new Identifier(iconItemId));
            return new ItemStack(item);
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    private String getCategoryJsonKey(Category cat, String fieldName) {
        CategoryData data = categories().get(getCategoryId(cat));
        if (data == null) return "numenology.category.basics.title";

        return switch (fieldName) {
            case "title_key" -> data.titleKey();
            case "home_page_key" -> data.homePageKey();
            case "icon_item" -> data.iconItem();
            default -> "";
        };
    }
}