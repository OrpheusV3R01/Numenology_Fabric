package numenology.client.render;

import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import numenology.block.entity.PressDriveBlockEntity;
import numenology.client.model.PressDriveModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class PressDriveRenderer extends GeoBlockRenderer<PressDriveBlockEntity> {

    public PressDriveRenderer(BlockEntityRendererFactory.Context context) {
        super(new PressDriveModel());
    }
}