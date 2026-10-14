package numenology.effect;

import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.util.Identifier;

import java.util.UUID;

public class ConcussionStatusEffect extends StatusEffect {
    private static final UUID SLOWDOWN_UUID = UUID.fromString("710743ad-7edc-4d30-ab1c-7019560ed87e");

    public ConcussionStatusEffect() {
        super(StatusEffectCategory.HARMFUL, 0x4A423B);
        // Резкое замедление скорости передвижения (-65%)
        this.addAttributeModifier(
                EntityAttributes.GENERIC_MOVEMENT_SPEED,
                SLOWDOWN_UUID.toString(),
                -0.65D,
                EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }
}