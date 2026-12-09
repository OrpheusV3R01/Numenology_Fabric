package numenology.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import numenology.effect.MagneticAnomalyStatusEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 🧲 Магнитная аномалия замедляет добычу блоков.
 *
 * В 1.20.1 скорость ломания блока не является атрибутом сущности
 * (как в ванильной «Усталости»), поэтому режем её прямо здесь.
 */
@Mixin(PlayerEntity.class)
public abstract class MagneticAnomalyMiningMixin {

    @Inject(method = "getBlockBreakingSpeed", at = @At("RETURN"), cancellable = true)
    private void numenology$slowMining(BlockState state, CallbackInfoReturnable<Float> cir) {
        PlayerEntity player = (PlayerEntity) (Object) this;

        // Множитель зависит от ступени аномалии
        MagneticAnomalyStatusEffect anomaly = MagneticAnomalyStatusEffect.activeOn(player);
        if (anomaly != null) {
            cir.setReturnValue(cir.getReturnValueF() * anomaly.getMiningMultiplier());
        }
    }
}
