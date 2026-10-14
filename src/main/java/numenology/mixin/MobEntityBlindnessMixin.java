package numenology.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class MobEntityBlindnessMixin {
    @Shadow public abstract void setTarget(LivingEntity target);

    @Inject(method = "tick", at = @At("HEAD"))
    private void numenology$applyBlindnessAI(CallbackInfo ci) {
        MobEntity mob = (MobEntity) (Object) this;

        // Если у моба активен эффект слепоты
        if (mob.hasStatusEffect(StatusEffects.BLINDNESS)) {
            // Принудительно сбрасываем цель (моб «слепнет» и теряет игрока)
            if (mob.getTarget() != null) {
                this.setTarget(null);
            }
        }
    }
}