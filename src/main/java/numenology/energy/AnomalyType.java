package numenology.energy;

/**
 * Тип аномалии в чанке. Один чанк держит не больше одной аномалии,
 * иначе пятна разных систем начнут затирать друг друга при отступлении.
 */
public enum AnomalyType {
    NONE,
    MAGNETIC,
    GRAVITON
}
