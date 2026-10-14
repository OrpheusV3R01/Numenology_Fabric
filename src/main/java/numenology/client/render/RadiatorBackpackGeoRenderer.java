package numenology.client.render;

import numenology.client.model.RadiatorBackpackGeoModel;
import numenology.item.custom.RadiatorBackpackItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class RadiatorBackpackGeoRenderer extends GeoItemRenderer<RadiatorBackpackItem> {
    public RadiatorBackpackGeoRenderer() {
        super(new RadiatorBackpackGeoModel());
    }
}