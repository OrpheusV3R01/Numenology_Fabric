package numenology.client.model;

import net.minecraft.util.Identifier;
import numenology.Numenology;
import numenology.item.custom.LamellarLeggingsItem;
import numenology.item.custom.NumenSteelLeggingsItem;
import software.bernie.geckolib.model.GeoModel;

public class LamellarLeggingsModel extends GeoModel<LamellarLeggingsItem> {

    @Override
    public Identifier getModelResource(LamellarLeggingsItem object) {
        return new Identifier(Numenology.MOD_ID,
                "geo/lamellar_leggings.geo.json");
    }

    @Override
    public Identifier getTextureResource(LamellarLeggingsItem object) {
        return new Identifier(Numenology.MOD_ID,
                "textures/armor/lamellar_leggings.png");
    }

    @Override
    public Identifier getAnimationResource(LamellarLeggingsItem animatable) {
        return null;
    }
}