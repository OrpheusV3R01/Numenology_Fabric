package numenology.client.gui;

import net.minecraft.util.Identifier;

/**
 * Единый стандарт GUI-листов мода: каждый экран рисуется с одного атласа 512×512,
 * на котором размещаются сама панель и внешние виджеты (шкалы, индикаторы и т.п.).
 */
public final class GuiTextures {

    /** Сторона квадратного атласа GUI-листа. */
    public static final int ATLAS_SIZE = 512;

    /** Атлас Артефактория (numenologists_workbench). */
    public static final Identifier ARTIFACTORY =
            new Identifier("numenology", "textures/gui/artifactory.png");

    private GuiTextures() {
    }
}
