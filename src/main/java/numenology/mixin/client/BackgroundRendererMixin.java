package numenology.mixin.client;

import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import numenology.effect.ModEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {

    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void numenology$applyConcussionFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        Entity entity = camera.getFocusedEntity();
        if (entity instanceof LivingEntity living && living.hasStatusEffect(ModEffects.CONCUSSION)) {
            // Принудительно затягиваем туман как при эффекте Слепоты (до 5 блоков)
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(0.0F);
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(5.0F);
        }
    }
}