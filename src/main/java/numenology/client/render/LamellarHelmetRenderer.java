package numenology.client.render;

import numenology.client.model.LamellarBootsModel;
import numenology.client.model.LamellarHelmetModel;
import numenology.client.model.NumenSteelBootsModel;
import numenology.item.custom.LamellarBootsItem;
import numenology.item.custom.LamellarHelmetItem;
import numenology.item.custom.NumenSteelBootsItem;

import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class LamellarHelmetRenderer
        extends GeoArmorRenderer<LamellarHelmetItem> {

    public LamellarHelmetRenderer() {
        super(new LamellarHelmetModel());
    }
}