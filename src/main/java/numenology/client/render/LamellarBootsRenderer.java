package numenology.client.render;

import numenology.client.model.LamellarBootsModel;
import numenology.client.model.NumenSteelBootsModel;
import numenology.item.custom.LamellarBootsItem;
import numenology.item.custom.NumenSteelBootsItem;

import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class LamellarBootsRenderer
        extends GeoArmorRenderer<LamellarBootsItem> {

    public LamellarBootsRenderer() {
        super(new LamellarBootsModel());
    }
}