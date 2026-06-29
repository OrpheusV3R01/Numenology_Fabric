package numenology.client.render;

import numenology.client.model.LamellarLeggingsModel;
import numenology.client.model.NumenSteelLeggingsModel;
import numenology.item.custom.LamellarLeggingsItem;
import numenology.item.custom.NumenSteelLeggingsItem;

import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class LamellarLeggingsRenderer
        extends GeoArmorRenderer<LamellarLeggingsItem> {

    public LamellarLeggingsRenderer() {
        super(new LamellarLeggingsModel());
    }
}