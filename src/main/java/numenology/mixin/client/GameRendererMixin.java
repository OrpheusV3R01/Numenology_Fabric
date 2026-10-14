package numenology.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import numenology.effect.ModEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Shadow @Final private MinecraftClient client;

    @Inject(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V"))
    private void numenology$applyConcussionTilt(float tickDelta, long limitTime, MatrixStack matrices, CallbackInfo ci) {
        if (this.client.player != null && this.client.player.hasStatusEffect(ModEffects.CONCUSSION)) {
            // Плавное синусоидальное раскачивание экрана
            float time = (this.client.player.age + tickDelta) * 0.08F;
            float tiltZ = (float) Math.sin(time) * 3.5F;
            float tiltX = (float) Math.cos(time * 0.7F) * 2.0F;

            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(tiltZ));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(tiltX));
        }
    }
}