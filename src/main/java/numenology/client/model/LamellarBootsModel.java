package numenology.client.model;

import net.minecraft.util.Identifier;
import numenology.Numenology;
import numenology.item.custom.LamellarBootsItem;
import numenology.item.custom.NumenSteelBootsItem;
import software.bernie.geckolib.model.GeoModel;

public class LamellarBootsModel extends GeoModel<LamellarBootsItem> {

    @Override
    public Identifier getModelResource(LamellarBootsItem object) {
        return new Identifier(Numenology.MOD_ID,
                "geo/lamellar_boots.geo.json");
    }

    @Override
    public Identifier getTextureResource(LamellarBootsItem object) {
        return new Identifier(Numenology.MOD_ID,
                "textures/armor/lamellar_boots.png");
    }

    @Override
    public Identifier getAnimationResource(LamellarBootsItem animatable) {
        return null;
    }
}