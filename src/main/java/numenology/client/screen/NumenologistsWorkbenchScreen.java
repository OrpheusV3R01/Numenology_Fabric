package numenology.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

import numenology.block.entity.NumenologistsWorkbenchBlockEntity;
import numenology.client.gui.AtlasButtonWidget;
import numenology.client.gui.GuiTextures;
import numenology.item.ModItems;
import numenology.item.custom.NumenAccumulatorItem;
import numenology.screen.NumenologistsWorkbenchScreenHandler;

public class NumenologistsWorkbenchScreen
        extends HandledScreen<NumenologistsWorkbenchScreenHandler> {

    private static final int TEXT_TITLE = 0xFFE8F4F2;
    private static final int TEXT_ENERGY = 0xFF7FE3D4;

    // ===== АТЛАС GUI =====
    // Панель и внешние виджеты лежат на одном листе 512×512 (GuiTextures.ATLAS_SIZE).
    // Регионы атласа:
    //   панель        — (0, 0),     176×208
    //   рамка шкалы   — (200, 0),   12×54
    //   заливка шкалы — (216, 0),   12×54
    //   кнопка режима — (238, 0),   34×15
    private static final int PANEL_U = 0;
    private static final int PANEL_V = 0;

    private static final int BAR_FRAME_U = 200;
    private static final int BAR_FRAME_V = 0;
    private static final int BAR_FILL_U = 216;
    private static final int BAR_FILL_V = 0;

    private static final int BAR_GAP = 4;
    private static final int BAR_Y = 17;
    private static final int BAR_WIDTH = 12;
    private static final int BAR_HEIGHT = 54;

    private static final int BAR_FILL_TOP = 0xFF7FE3D4;
    private static final int BAR_TICK = 0x660B1B19;

    // Регион кнопки режима в атласе: (238, 0), 34×15.
    private static final int BUTTON_U = 238;
    private static final int BUTTON_V = 0;
    private static final int BUTTON_WIDTH = 34;
    private static final int BUTTON_HEIGHT = 15;
    // Центр кнопки совпадает с центром слота накопителя.
    private static final int BUTTON_X = NumenologistsWorkbenchScreenHandler.ACCUMULATOR_X
            + 8 - BUTTON_WIDTH / 2;
    // Нижняя граница кнопки совпадает с низом сетки крафта (y = 91).
    private static final int BUTTON_Y = 91 - BUTTON_HEIGHT;

    // Строка энергии: уменьшенный шрифт, две строки под слотом накопителя.
    private static final float ENERGY_SCALE = 0.7f;
    private static final int ENERGY_X = 8;
    private static final int ENERGY_Y = 61;
    private static final int ENERGY_LINE_HEIGHT = 10;

    private AtlasButtonWidget modeButton;

    public NumenologistsWorkbenchScreen(NumenologistsWorkbenchScreenHandler handler,
                                        PlayerInventory inventory,
                                        Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = NumenologistsWorkbenchScreenHandler.BACKGROUND_WIDTH;
        this.backgroundHeight = NumenologistsWorkbenchScreenHandler.BACKGROUND_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();

        modeButton = new AtlasButtonWidget(
                this.x + BUTTON_X, this.y + BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT,
                GuiTextures.ARTIFACTORY, BUTTON_U, BUTTON_V,
                GuiTextures.ATLAS_SIZE, GuiTextures.ATLAS_SIZE,
                TEXT_TITLE,
                button -> {
                    if (this.client != null && this.client.interactionManager != null) {
                        this.client.interactionManager.clickButton(this.handler.syncId, 0);
                    }
                });
        modeButton.setMessage(modeText());
        modeButton.setTooltip(Tooltip.of(
                Text.translatable("gui.numenology.numenologists_workbench.mode.tooltip")));

        addDrawableChild(modeButton);
    }

    private Text modeText() {
        return handler.isAutonomous()
                ? Text.translatable("gui.numenology.numenologists_workbench.mode.autonomous")
                : Text.translatable("gui.numenology.numenologists_workbench.mode.chunk");
    }

    @Override
    protected void handledScreenTick() {
        super.handledScreenTick();

        if (modeButton != null) {
            modeButton.setMessage(modeText());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        drawCustomTooltips(context, mouseX, mouseY);
        drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        // Панель (вместе со слотами) целиком берётся из атласа.
        context.drawTexture(GuiTextures.ARTIFACTORY, this.x, this.y, PANEL_U, PANEL_V,
                backgroundWidth, backgroundHeight, GuiTextures.ATLAS_SIZE, GuiTextures.ATLAS_SIZE);

        drawAccumulatorBar(context);
    }

    /** Шкала заряда накопителя: спрайт рамки, поверх — заливка, обрезанная снизу. */
    private void drawAccumulatorBar(DrawContext context) {
        int barX = barX();
        int barY = this.y + BAR_Y;

        context.drawTexture(GuiTextures.ARTIFACTORY, barX, barY, BAR_FRAME_U, BAR_FRAME_V,
                BAR_WIDTH, BAR_HEIGHT, GuiTextures.ATLAS_SIZE, GuiTextures.ATLAS_SIZE);

        int stored = Math.max(0, Math.min(
                NumenAccumulatorItem.MAX_STORED, handler.getAccumulatorStored()));
        int fillHeight = Math.round((float) BAR_HEIGHT * stored / NumenAccumulatorItem.MAX_STORED);

        if (fillHeight > 0) {
            int sourceV = BAR_HEIGHT - fillHeight;
            int drawY = barY + sourceV;

            context.drawTexture(GuiTextures.ARTIFACTORY, barX, drawY,
                    BAR_FILL_U, BAR_FILL_V + sourceV,
                    BAR_WIDTH, fillHeight, GuiTextures.ATLAS_SIZE, GuiTextures.ATLAS_SIZE);

            // Светлая кромка по верхнему краю видимой заливки.
            context.fill(barX + 1, drawY + 1, barX + BAR_WIDTH - 1, drawY + 2, BAR_FILL_TOP);
        }

        // Деления на 25 / 50 / 75 %.
        for (int i = 1; i < 4; i++) {
            int tickY = barY + BAR_HEIGHT * i / 4;
            context.fill(barX + 1, tickY, barX + BAR_WIDTH - 1, tickY + 1, BAR_TICK);
        }
    }

    private int barX() {
        return this.x - BAR_GAP - BAR_WIDTH;
    }

    private boolean isOverBar(int mouseX, int mouseY) {
        int barX = barX();
        int barY = this.y + BAR_Y;

        return mouseX >= barX && mouseX < barX + BAR_WIDTH
                && mouseY >= barY && mouseY < barY + BAR_HEIGHT;
    }

    /** Подсказки для пустых слотов и шкалы: буквенные метки больше не нужны. */
    private void drawCustomTooltips(DrawContext context, int mouseX, int mouseY) {
        if (isOverBar(mouseX, mouseY)) {
            context.drawTooltip(this.textRenderer,
                    Text.translatable("gui.numenology.numenologists_workbench.accumulator",
                            handler.getAccumulatorStored(),
                            NumenAccumulatorItem.MAX_STORED),
                    mouseX, mouseY);
            return;
        }

        if (this.focusedSlot == null || this.focusedSlot.hasStack()) return;

        Text label = switch (this.focusedSlot.getIndex()) {
            case NumenologistsWorkbenchBlockEntity.SLOT_SOLUTION_NUMEN ->
                    Text.translatable(ModItems.NUMEN_RESIN_SOLUTION.getTranslationKey());
            case NumenologistsWorkbenchBlockEntity.SLOT_SOLUTION_UMBRA ->
                    Text.translatable(ModItems.UMBRA_RESIN_SOLUTION.getTranslationKey());
            case NumenologistsWorkbenchBlockEntity.SLOT_SOLUTION_LUMEN ->
                    Text.translatable(ModItems.LUMEN_RESIN_SOLUTION.getTranslationKey());
            case NumenologistsWorkbenchBlockEntity.SLOT_ACCUMULATOR ->
                    Text.translatable(ModItems.NUMEN_ACCUMULATOR.getTranslationKey());
            default -> null;
        };

        if (label != null) {
            context.drawTooltip(this.textRenderer, label, mouseX, mouseY);
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        // Заголовок
        context.drawText(this.textRenderer, this.title, 8, 5, TEXT_TITLE, false);

        // Энергия чанка: две строки уменьшенным шрифтом под слотом накопителя.
        context.getMatrices().push();
        context.getMatrices().translate(ENERGY_X, ENERGY_Y, 0);
        context.getMatrices().scale(ENERGY_SCALE, ENERGY_SCALE, 1f);

        context.drawText(this.textRenderer,
                Text.translatable("gui.numenology.numenologists_workbench.energy"),
                0, 0, TEXT_ENERGY, false);
        context.drawText(this.textRenderer,
                Text.translatable("gui.numenology.numenologists_workbench.energy.value",
                        handler.getChunkEnergy(), handler.getChunkMaxEnergy()),
                0, ENERGY_LINE_HEIGHT, TEXT_ENERGY, false);

        context.getMatrices().pop();

        // Инвентарь игрока
        context.drawText(this.textRenderer, this.playerInventoryTitle,
                8, 116, TEXT_TITLE, false);
    }
}
