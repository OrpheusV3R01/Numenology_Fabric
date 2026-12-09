package numenology.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Кнопка, которая рисует себя из региона GUI-атласа (см. {@link GuiTextures}),
 * а не из ванильной текстуры виджетов. Подпись центрируется поверх кнопки
 * уменьшенным шрифтом.
 */
public class AtlasButtonWidget extends ButtonWidget {

    private static final int HOVER_TINT = 0x22FFFFFF;
    private static final float LABEL_SCALE = 0.6f;
    private static final int LABEL_PADDING = 4;

    private final Identifier texture;
    private final int u;
    private final int v;
    private final int textureWidth;
    private final int textureHeight;
    private final int textColor;

    public AtlasButtonWidget(int x, int y, int width, int height,
                             Identifier texture, int u, int v,
                             int textureWidth, int textureHeight,
                             int textColor, PressAction onPress) {
        super(x, y, width, height, Text.empty(), onPress, DEFAULT_NARRATION_SUPPLIER);

        this.texture = texture;
        this.u = u;
        this.v = v;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.textColor = textColor;
    }

    @Override
    protected void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawTexture(texture, getX(), getY(), u, v,
                getWidth(), getHeight(), textureWidth, textureHeight);

        if (isHovered()) {
            context.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), HOVER_TINT);
        }

        drawLabel(context);
    }

    private void drawLabel(DrawContext context) {
        Text message = getMessage();
        if (message == null || message.getString().isEmpty()) return;

        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        int textWidth = textRenderer.getWidth(message);
        if (textWidth <= 0) return;

        float scale = LABEL_SCALE;
        float maxWidth = getWidth() - LABEL_PADDING;
        if (textWidth * scale > maxWidth) {
            scale = maxWidth / textWidth;
        }

        int offsetX = Math.round((getWidth() - textWidth * scale) / 2f);
        int offsetY = Math.round((getHeight() - textRenderer.fontHeight * scale) / 2f);

        context.getMatrices().push();
        context.getMatrices().translate(getX() + offsetX, getY() + offsetY, 0);
        context.getMatrices().scale(scale, scale, 1f);
        context.drawText(textRenderer, message, 0, 0, textColor, false);
        context.getMatrices().pop();
    }
}
