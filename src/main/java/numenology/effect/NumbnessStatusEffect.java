package numenology.effect;

import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

import java.util.UUID;

/**
 * ☠️ «Оцепенение» — общий эффект ядов.
 *
 * Сам по себе даёт замедление, эквивалентное Slowness IV (-60% скорости).
 * Полный запрет прыжка реализован в {@link numenology.mixin.LivingEntityJumpLockMixin}:
 * ванильный трюк с JUMP_BOOST 128 работает только на клиенте из-за переполнения
 * byte при сериализации, а на сервере (мобы) даёт прыжок на ~9 блоков.
 */
public class NumbnessStatusEffect extends StatusEffect {
    private static final UUID MOVEMENT_SLOWDOWN_UUID = UUID.fromString("8c1f4a52-6d7e-4b2a-9f31-0a5c7d3e2b14");

    public NumbnessStatusEffect() {
        super(StatusEffectCategory.HARMFUL, 0x2E8C86);
        // Эквивалент Slowness IV: -60% к скорости передвижения.
        this.addAttributeModifier(
                EntityAttributes.GENERIC_MOVEMENT_SPEED,
                MOVEMENT_SLOWDOWN_UUID.toString(),
                -0.6D,
                EntityAttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }
}
