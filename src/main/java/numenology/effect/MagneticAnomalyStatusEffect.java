package numenology.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;

/**
 * 🧲 Магнитная аномалия. Один класс на все три ступени:
 * ступень тем сильнее, чем больше надето металлических элементов брони.
 *
 * ВАЖНО: модификаторы движения и атаки эффект сам НЕ навешивает.
 * Их применяет и снимает {@link numenology.event.MagneticAnomalyHandler} —
 * иначе при снятии эффекта часть модификаторов может остаться на игроке
 * (они сохраняются в NBT игрока и переживают перезаход).
 */
public class MagneticAnomalyStatusEffect extends StatusEffect {

    private final int tier;
    private final double movementSlow;
    private final double attackSlow;
    private final float miningMultiplier;
    private final double pullStrength;
    private final double pullMaxSpeed;

    public MagneticAnomalyStatusEffect(int tier,
                                       int color,
                                       double movementSlow,
                                       double attackSlow,
                                       float miningMultiplier,
                                       double pullStrength,
                                       double pullMaxSpeed) {
        super(StatusEffectCategory.HARMFUL, color);

        this.tier = tier;
        this.movementSlow = movementSlow;
        this.attackSlow = attackSlow;
        this.miningMultiplier = miningMultiplier;
        this.pullStrength = pullStrength;
        this.pullMaxSpeed = pullMaxSpeed;
    }

    /**
     * Ступень аномалии: 1, 2 или 3. Нужна для визуала, звука и отладки.
     */
    public int getTier() {
        return tier;
    }

    public double getMovementSlow() {
        return movementSlow;
    }

    public double getAttackSlow() {
        return attackSlow;
    }

    public float getMiningMultiplier() {
        return miningMultiplier;
    }

    public double getPullStrength() {
        return pullStrength;
    }

    public double getPullMaxSpeed() {
        return pullMaxSpeed;
    }

    /**
     * Возвращает активную ступень аномалии на сущности или null.
     */
    public static MagneticAnomalyStatusEffect activeOn(LivingEntity entity) {
        for (StatusEffectInstance instance : entity.getStatusEffects()) {
            if (instance.getEffectType() instanceof MagneticAnomalyStatusEffect anomaly) {
                return anomaly;
            }
        }
        return null;
    }
}
