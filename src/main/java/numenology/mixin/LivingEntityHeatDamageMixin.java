package numenology.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import numenology.item.custom.RadiatorBackpackItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityHeatDamageMixin {

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void numenology$absorbRadiatorDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;

        // Если ранец поглотил урон — глушим ванильный метод damage
        if (RadiatorBackpackItem.tryAbsorbHeatDamage(entity, source, amount)) {
            cir.setReturnValue(false);
        }
    }
}