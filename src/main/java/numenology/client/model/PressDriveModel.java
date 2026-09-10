package numenology.client.model;

import net.minecraft.util.Identifier;
import numenology.Numenology;
import numenology.block.custom.PressHeadType;
import numenology.block.entity.PressDriveBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class PressDriveModel extends GeoModel<PressDriveBlockEntity> {

    @Override
    public Identifier getModelResource(PressDriveBlockEntity animatable) {
        return new Identifier(Numenology.MOD_ID, "geo/block/press_drive.geo.json");
    }

    @Override
    public Identifier getTextureResource(PressDriveBlockEntity animatable) {
        return new Identifier(Numenology.MOD_ID, "textures/block/press_drive.png");
    }

    @Override
    public Identifier getAnimationResource(PressDriveBlockEntity animatable) {
        return new Identifier(Numenology.MOD_ID, "animations/block/press_drive.animation.json");
    }

    @Override
    public void setCustomAnimations(PressDriveBlockEntity animatable, long instanceId, software.bernie.geckolib.core.animation.AnimationState<PressDriveBlockEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        // Получаем кости из твоей модели по их именам (они должны строго совпадать с именами в Blockbench!)
        software.bernie.geckolib.core.animatable.model.CoreGeoBone hematiteBone = this.getAnimationProcessor().getBone("head_hematite");
        software.bernie.geckolib.core.animatable.model.CoreGeoBone ironBone = this.getAnimationProcessor().getBone("head_iron");
        software.bernie.geckolib.core.animatable.model.CoreGeoBone numenBone = this.getAnimationProcessor().getBone("head_numen");

        // Узнаем, какая головка сейчас установлена в энтити
        PressHeadType currentHead = animatable.getHeadType();

        // Скрываем кость (setHidden = true), если установлена НЕ она
        if (hematiteBone != null) hematiteBone.setHidden(currentHead != PressHeadType.HEMATITE);
        if (ironBone != null) ironBone.setHidden(currentHead != PressHeadType.IRON);
        if (numenBone != null) numenBone.setHidden(currentHead != PressHeadType.NUMEN);
    }
}