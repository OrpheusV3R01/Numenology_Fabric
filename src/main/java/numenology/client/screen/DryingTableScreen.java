package numenology.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import numenology.Numenology;
import numenology.screen.DryingTableScreenHandler;

public class DryingTableScreen extends HandledScreen<DryingTableScreenHandler> {

    private static final Identifier TEXTURE =
            new Identifier(Numenology.MOD_ID, "textures/gui/drying_table.png");

    public DryingTableScreen(DryingTableScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 186;

        this.titleX = 6;
        this.titleY = 6;
        this.playerInventoryTitleX = 8;
        this.playerInventoryTitleY = this.backgroundHeight - 111;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;

        context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, backgroundHeight, 512, 512);

        // Оригинальные размеры стрелочки
        int uCoordinate = 179;
        int vCoordinate = 0;
        int visualWidth = 30;
        int visualHeight = 20;

        // Координаты отрисовки 4-х стрелочек (между входным и выходным слотом)
        int[] arrowXs = {28, 115, 28, 115};
        int[] arrowYs = {13, 13, 39, 39};

        for (int i = 0; i < 4; i++) {
            int progress = handler.getProgress(i);
            int maxProgress = handler.getMaxProgress(i);

            if (maxProgress > 0 && progress > 0) {
                int scaledWidth = (progress * visualWidth) / maxProgress;

                context.drawTexture(TEXTURE,
                        x + arrowXs[i],
                        y + arrowYs[i],
                        uCoordinate,
                        vCoordinate,
                        scaledWidth,
                        visualHeight,
                        512, 512
                );
            }
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawText(this.textRenderer,
                Text.translatable("gui.numenology.drying_table.title"),
                this.titleX, this.titleY, 4210752, false);

        context.drawText(this.textRenderer,
                this.playerInventoryTitle,
                this.playerInventoryTitleX, this.playerInventoryTitleY, 4210752, false);
    }
}