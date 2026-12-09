package numenology.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;

/**
 * 🌀 Гравитон. Один класс на все три ступени: чем ближе к пятну гравитина,
 * тем сильнее поле «разжижает» гравитацию.
 *
 * ВАЖНО: физику эффект сам не трогает — скорость падения, прыжок и рывки
 * применяет {@link numenology.event.GravitonAnomalyHandler}. Так же, как у
 * магнитной аномалии, это позволяет не оставлять за собой «залипших» следов
 * на игроке после снятия эффекта.
 */
public class GravitonStatusEffect extends StatusEffect {

    private final int tier;
    private final double fallDamp;
    private final double jumpBoost;
    private final double yankStrength;
    private final int yankInterval;

    public GravitonStatusEffect(int tier,
                                int color,
                                double fallDamp,
                                double jumpBoost,
                                double yankStrength,
                                int yankInterval) {
        super(StatusEffectCategory.HARMFUL, color);

        this.tier = tier;
        this.fallDamp = fallDamp;
        this.jumpBoost = jumpBoost;
        this.yankStrength = yankStrength;
        this.yankInterval = yankInterval;
    }

    /** Ступень поля: 1, 2 или 3. */
    public int getTier() {
        return tier;
    }

    /** Во сколько раз гасится вертикальная скорость падения за тик. */
    public double getFallDamp() {
        return fallDamp;
    }

    /** Добавка к вертикальному импульсу прыжка. */
    public double getJumpBoost() {
        return jumpBoost;
    }

    /** Импульс рывка вверх. 0 — рывков нет. */
    public double getYankStrength() {
        return yankStrength;
    }

    /** Пауза между рывками в тиках. */
    public int getYankInterval() {
        return yankInterval;
    }

    /**
     * Возвращает активную ступень поля на сущности или null.
     */
    public static GravitonStatusEffect activeOn(LivingEntity entity) {
        for (StatusEffectInstance instance : entity.getStatusEffects()) {
            if (instance.getEffectType() instanceof GravitonStatusEffect graviton) {
                return graviton;
            }
        }
        return null;
    }
}
