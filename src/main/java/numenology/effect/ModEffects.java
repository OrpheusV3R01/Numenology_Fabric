package numenology.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import numenology.Numenology;

public class ModEffects {

    public static final StatusEffect CONCUSSION = registerEffect(
            "concussion",
            new ConcussionStatusEffect()
    );

    // ☠️ Оцепенение: замедление + полный запрет прыжка (см. LivingEntityJumpLockMixin).
    // Принадлежит только одноимённому яду — «Туманный взор» его не накладывает.
    public static final StatusEffect NUMBNESS = registerEffect(
            "numbness",
            new NumbnessStatusEffect()
    );

    // 🧲 Магнитная аномалия: три ступени по количеству металлической брони.
    // I — 1 элемент, II — 2 элемента, III — 3–4 элемента.

    public static final StatusEffect MAGNETIC_ANOMALY_I = registerEffect(
            "magnetic_anomaly_i",
            new MagneticAnomalyStatusEffect(
                    1,      // ступень
                    0x5C6069,
                    -0.15D, // движение
                    -0.20D, // атака
                    0.85F,  // скорость добычи
                    0.012D, // сила притяжения
                    0.05D   // потолок скорости притяжения
            )
    );

    public static final StatusEffect MAGNETIC_ANOMALY_II = registerEffect(
            "magnetic_anomaly_ii",
            new MagneticAnomalyStatusEffect(
                    2,      // ступень
                    0x535761,
                    -0.28D,
                    -0.35D,
                    0.65F,
                    0.021D,
                    0.085D
            )
    );

    public static final StatusEffect MAGNETIC_ANOMALY_III = registerEffect(
            "magnetic_anomaly_iii",
            new MagneticAnomalyStatusEffect(
                    3,      // ступень
                    0x4B4E57,
                    -0.40D,
                    -0.50D,
                    0.50F,
                    0.030D,
                    0.12D
            )
    );

    /** Все ступени — для снятия «чужих» уровней при смене брони. */
    public static final StatusEffect[] MAGNETIC_ANOMALY_LEVELS = {
            MAGNETIC_ANOMALY_I,
            MAGNETIC_ANOMALY_II,
            MAGNETIC_ANOMALY_III
    };

    // 🌀 Гравитон: три ступени по расстоянию до гравитина.
    // I — край поля, II — ближняя зона, III — ядро коллапса с рывками вверх.

    public static final StatusEffect GRAVITON_I = registerEffect(
            "graviton_i",
            new GravitonStatusEffect(
                    1,      // ступень
                    0x3AA8A0,
                    0.86D,  // гашение падения
                    0.05D,  // добавка к прыжку
                    0.0D,   // рывков нет
                    0
            )
    );

    public static final StatusEffect GRAVITON_II = registerEffect(
            "graviton_ii",
            new GravitonStatusEffect(
                    2,
                    0x2E8C86,
                    0.74D,
                    0.12D,
                    0.0D,
                    0
            )
    );

    public static final StatusEffect GRAVITON_III = registerEffect(
            "graviton_iii",
            new GravitonStatusEffect(
                    3,
                    0x1F6E6A,
                    0.62D,
                    0.20D,
                    0.42D,  // рывок вверх
                    70      // раз в 3.5 секунды
            )
    );

    /** Все ступени гравитона — чтобы на игроке всегда была ровно одна. */
    public static final StatusEffect[] GRAVITON_LEVELS = {
            GRAVITON_I,
            GRAVITON_II,
            GRAVITON_III
    };

    private static StatusEffect registerEffect(String name, StatusEffect effect) {
        return Registry.register(
                Registries.STATUS_EFFECT,
                new Identifier(Numenology.MOD_ID, name),
                effect
        );
    }

    public static void registerEffects() {
        Numenology.LOGGER.info("Registering status effects for " + Numenology.MOD_ID);
    }
}
