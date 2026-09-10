package numenology.client.model;

import net.minecraft.util.Identifier;
import numenology.Numenology;
import numenology.block.entity.MagneticMixerBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class MagneticMixerModel extends GeoModel<MagneticMixerBlockEntity> {

    @Override
    public Identifier getModelResource(MagneticMixerBlockEntity animatable) {
        return new Identifier(Numenology.MOD_ID, "geo/block/magnetic_mixer.geo.json");
    }

    @Override
    public Identifier getTextureResource(MagneticMixerBlockEntity animatable) {
        return new Identifier(Numenology.MOD_ID, "models/block/magnetic_mixer.png");
    }

    @Override
    public Identifier getAnimationResource(MagneticMixerBlockEntity animatable) {
        // Убедись, что файл анимации называется именно так, либо закомментируй этот метод, если анимации пока нет
        return new Identifier(Numenology.MOD_ID, "animations/block/magnetic_mixer.animation.json");
    }

    @Override
    public void setCustomAnimations(MagneticMixerBlockEntity animatable, long instanceId, software.bernie.geckolib.core.animation.AnimationState<MagneticMixerBlockEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        // Получаем кость жидкости из Blockbench
        software.bernie.geckolib.core.animatable.model.CoreGeoBone liquidBone = this.getAnimationProcessor().getBone("liquid_bone");

        if (liquidBone != null) {
            // Проверяем, есть ли что-то в 0 слоте инвентаря
            boolean hasLiquid = !animatable.getStack(0).isEmpty();

            // Если жидкости нет (hasLiquid = false) -> скрываем кость (setHidden = true)
            // Если жидкость есть (hasLiquid = true) -> показываем кость (setHidden = false)
            liquidBone.setHidden(!hasLiquid);
        }
    }
}