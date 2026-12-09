package numenology.mixin;

import net.minecraft.entity.LivingEntity;
import numenology.effect.ModEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityJumpLockMixin {

    /**
     * Под эффектом «Оцепенение» существо не может прыгать.
     *
     * Возврат 0.0F работает одинаково на клиенте и на сервере — в отличие от
     * JUMP_BOOST 128, который из-за переполнения byte при сериализации
     * отключал прыжок только игроку, а мобам давал прыжок на ~9 блоков.
     */
    @Inject(method = "getJumpVelocity", at = @At("HEAD"), cancellable = true)
    private void numenology$lockJumpUnderNumbness(CallbackInfoReturnable<Float> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (ModEffects.NUMBNESS != null && entity.hasStatusEffect(ModEffects.NUMBNESS)) {
            cir.setReturnValue(0.0F);
        }
    }
}
