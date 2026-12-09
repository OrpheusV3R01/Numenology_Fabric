package numenology.energy;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import numenology.item.ModItems;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Связка «предмет → аспекты».
 *
 * <p>Наполненность измеряется в плеро (Pl) — от латинского <i>plero</i>
 * («наполняю, полон»). Один плеро описывает одну единицу аспекта внутри
 * предмета; при масштабировании используются десятичные приставки
 * (кПл, МПл и т. д.).</p>
 *
 * <p>Реестр статический: привязки задаются кодом в {@link #registerDefaults()}
 * и не меняются во время игры. Предмет без привязки возвращает пустую карту.</p>
 */
public final class AspectBindings {

    private static final Map<Item, Map<NumenAspect, Integer>> BINDINGS = new HashMap<>();

    private AspectBindings() {
    }

    /**
     * Привязывает аспект к предмету. Повторный вызов с тем же аспектом
     * перезаписывает значение в плеро.
     */
    public static void bind(Item item, NumenAspect aspect, int plero) {
        if (item == null || aspect == null) return;
        BINDINGS.computeIfAbsent(item, key -> new LinkedHashMap<>()).put(aspect, Math.max(0, plero));
    }

    /** Все аспекты предмета с их наполненностью в плеро. */
    public static Map<NumenAspect, Integer> get(Item item) {
        Map<NumenAspect, Integer> aspects = item == null ? null : BINDINGS.get(item);
        return aspects == null ? Collections.emptyMap() : Collections.unmodifiableMap(aspects);
    }

    /** Все аспекты стака. */
    public static Map<NumenAspect, Integer> get(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Collections.emptyMap();
        return get(stack.getItem());
    }

    /** Наполненность предмета конкретным аспектом в плеро. */
    public static int getPlero(ItemStack stack, NumenAspect aspect) {
        if (aspect == null) return 0;
        return get(stack).getOrDefault(aspect, 0);
    }

    /** Содержит ли предмет заданный аспект. */
    public static boolean has(ItemStack stack, NumenAspect aspect) {
        return getPlero(stack, aspect) > 0;
    }

    /** Суммарная наполненность предмета всеми аспектами в плеро. */
    public static int getTotalPlero(ItemStack stack) {
        int total = 0;
        for (int plero : get(stack).values()) {
            total += plero;
        }
        return total;
    }

    /**
     * Доминирующий аспект предмета — с наибольшей наполненностью.
     * При равенстве побеждает аспект, привязанный раньше.
     * Возвращает {@code null}, если привязок нет.
     */
    public static NumenAspect getDominant(ItemStack stack) {
        NumenAspect dominant = null;
        int max = 0;
        for (Map.Entry<NumenAspect, Integer> entry : get(stack).entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                dominant = entry.getKey();
            }
        }
        return dominant;
    }

    /**
     * Стартовые привязки энергоматериалов.
     * Вызывается из {@code Numenology.onInitialize()} после регистрации предметов.
     */
    public static void registerDefaults() {
        // 💧 Чистые смолы несут свой заряд.
        bind(ModItems.NUMEN_RESIN, ModAspects.NUMEN, 25);
        bind(ModItems.UMBRA_RESIN, ModAspects.UMBRA, 25);
        bind(ModItems.LUMEN_RESIN, ModAspects.LUMEN, 25);

        // 🌀 Обеднённый Нумен после коллапса — низкая наполненность.
        bind(ModItems.GRAVITIN_PARTICLE, ModAspects.NUMEN, 8);

        // ☀ Аураморезин: положительная матрица с примесью универсального Нумена.
        bind(ModItems.AURAMORESIN, ModAspects.LUMEN, 20);
        bind(ModItems.AURAMORESIN, ModAspects.NUMEN, 10);

        // 🌑 Гравитиновый композит удерживает все три класса заряда.
        bind(ModItems.GRAVITIN_COMPOSITE, ModAspects.UMBRA, 20);
        bind(ModItems.GRAVITIN_COMPOSITE, ModAspects.NUMEN, 15);
        bind(ModItems.GRAVITIN_COMPOSITE, ModAspects.LUMEN, 10);
    }
}
