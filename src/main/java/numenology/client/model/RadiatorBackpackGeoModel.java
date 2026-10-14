package numenology.client.model;

import net.minecraft.util.Identifier;
import numenology.Numenology;
import numenology.item.custom.RadiatorBackpackItem;
import software.bernie.geckolib.model.GeoModel;

public class RadiatorBackpackGeoModel extends GeoModel<RadiatorBackpackItem> {

    @Override
    public Identifier getModelResource(RadiatorBackpackItem animatable) {
        return new Identifier(Numenology.MOD_ID, "geo/radiator_backpack.geo.json");
    }

    @Override
    public Identifier getTextureResource(RadiatorBackpackItem animatable) {
        return new Identifier(Numenology.MOD_ID, "textures/item/radiator_backpack_texture.png");
    }

    @Override
    public Identifier getAnimationResource(RadiatorBackpackItem animatable) {
        return null;
    }
}