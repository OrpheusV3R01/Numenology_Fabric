package numenology.client.render;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.util.Identifier;
import numenology.block.entity.MagneticMixerBlockEntity;
import numenology.client.model.MagneticMixerModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class MagneticMixerRenderer extends GeoBlockRenderer<MagneticMixerBlockEntity> {

    public MagneticMixerRenderer(BlockEntityRendererFactory.Context context) {
        super(new MagneticMixerModel());
    }

    // Оставляем этот метод, чтобы стеклянная колба была полупрозрачной
    @Override
    public RenderLayer getRenderType(MagneticMixerBlockEntity animatable, Identifier texture, VertexConsumerProvider bufferSource, float partialTick) {
        return RenderLayer.getEntityTranslucent(texture);
    }
}