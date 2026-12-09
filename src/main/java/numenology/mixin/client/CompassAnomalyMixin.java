package numenology.mixin.client;

import net.minecraft.client.item.CompassAnglePredicateProvider;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import numenology.client.ClientAnomalyZone;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 🧲 Компас в зоне магнитной аномалии ведёт себя как в Незере.
 *
 * В Незере ваниль не может указать стрелкой на точку в другом измерении,
 * поэтому {@code CompassAnglePredicateProvider#getAngle} уходит в
 * {@code getAimlessAngle} — случайный угол с плавной интерполяцией.
 * Мы просто вызываем тот же путь, когда игрок находится в аномалии:
 * никакой собственной математики, ровно ванильное поведение.
 */
@Mixin(CompassAnglePredicateProvider.class)
public class CompassAnomalyMixin {

    /**
     * Ванильный «бесцельный» угол слишком вялый: интерполятор гасит 80% скорости
     * каждый тик, поэтому стрелка лишь мелко дрожит. Поверх него добавляем
     * равномерное вращение по реальному времени — плавное в каждом кадре.
     *
     * Период полного оборота зависит от ступени аномалии:
     *   I  — 2000 мс (поле едва сбивает стрелку)
     *   II — 1400 мс
     *   III — 800 мс (стрелка мечется почти без остановки)
     */
    private static final long[] SPIN_PERIOD_MS = {2000L, 1400L, 800L};

    @Inject(method = "getAngle", at = @At("HEAD"), cancellable = true)
    private void numenology$spinCompassInAnomaly(ItemStack stack,
                                                 ClientWorld world,
                                                 int seed,
                                                 Entity entity,
                                                 CallbackInfoReturnable<Float> cir) {
        // Крутим только у локального игрока: у рамок и прочих сущностей
        // зону не считаем, чтобы не сканировать мир на каждую сущность.
        if (!(entity instanceof ClientPlayerEntity)) {
            return;
        }
        int tier = ClientAnomalyZone.getTier();
        if (world == null || tier <= 0) {
            return;
        }

        float aimless = ((CompassAnglePredicateProviderAccessor) this)
                .numenology$invokeAimlessAngle(seed, world.getTime());

        long period = SPIN_PERIOD_MS[Math.min(tier, SPIN_PERIOD_MS.length) - 1];

        // Реальное время, а не игровое: угол обновляется каждый кадр,
        // поэтому вращение остаётся плавным и не дёргается по тикам.
        float spin = (float) ((Util.getMeasuringTimeMs() % period) / (double) period);

        cir.setReturnValue(MathHelper.floorMod(aimless + spin, 1.0F));
    }
}
