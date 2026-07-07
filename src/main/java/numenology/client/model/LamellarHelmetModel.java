package numenology.client.model;

import net.minecraft.util.Identifier;
import numenology.Numenology;
import numenology.item.custom.LamellarBootsItem;
import numenology.item.custom.LamellarHelmetItem;
import numenology.item.custom.NumenSteelBootsItem;
import software.bernie.geckolib.model.GeoModel;

public class LamellarHelmetModel extends GeoModel<LamellarHelmetItem> {

    @Override
    public Identifier getModelResource(LamellarHelmetItem object) {
        return new Identifier(Numenology.MOD_ID,
                "geo/lamellar_helmet.geo.json");
    }

    @Override
    public Identifier getTextureResource(LamellarHelmetItem object) {
        return new Identifier(Numenology.MOD_ID,
                "textures/armor/lamellar_helmet.png");
    }

    @Override
    public Identifier getAnimationResource(LamellarHelmetItem animatable) {
        return null;
    }
}