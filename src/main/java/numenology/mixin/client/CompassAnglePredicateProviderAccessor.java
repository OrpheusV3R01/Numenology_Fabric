package numenology.mixin.client;

import net.minecraft.client.item.CompassAnglePredicateProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Доступ к ванильному расчёту «бесцельного» угла компаса.
 * Именно он используется в Незере, где стрелка не может указать на цель.
 */
@Mixin(CompassAnglePredicateProvider.class)
public interface CompassAnglePredicateProviderAccessor {

    @Invoker("getAimlessAngle")
    float numenology$invokeAimlessAngle(int seed, long time);
}
