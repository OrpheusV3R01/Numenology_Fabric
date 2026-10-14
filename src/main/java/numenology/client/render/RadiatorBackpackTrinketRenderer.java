package numenology.client.render;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.client.TrinketRenderer;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import numenology.item.ModItems;
import numenology.item.custom.RadiatorBackpackItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;

public class RadiatorBackpackTrinketRenderer implements TrinketRenderer {
    private static final RadiatorBackpackGeoRenderer RENDERER = new RadiatorBackpackGeoRenderer();

    @Override
    public void render(ItemStack stack, SlotReference slotReference, EntityModel<? extends LivingEntity> contextModel,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, LivingEntity entity,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                       float headYaw, float headPitch) {

        if (stack.getItem() != ModItems.RADIATOR_BACKPACK) return;

        if (contextModel instanceof BipedEntityModel<?> bipedModel) {
            RadiatorBackpackItem item = (RadiatorBackpackItem) stack.getItem();

            matrices.push();

            // 1. Привязываем к поворотам и наклонам туловища (работает и при беге/приседе)
            bipedModel.body.rotate(matrices);

            // 2. Базовое позиционирование для туловища
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
            matrices.translate(0.0F, -1.5F, 0.0F);

            BakedGeoModel bakedModel = RENDERER.getGeoModel().getBakedModel(RENDERER.getGeoModel().getModelResource(item));

            if (bakedModel != null) {
                RenderLayer renderType = RENDERER.getRenderType(
                        item,
                        RENDERER.getTextureLocation(item),
                        vertexConsumers,
                        tickDelta
                );

                for (GeoBone bone : bakedModel.topLevelBones()) {
                    RENDERER.renderRecursively(
                            matrices,
                            item,
                            bone,
                            renderType,
                            vertexConsumers,
                            vertexConsumers.getBuffer(renderType),
                            false,
                            tickDelta,
                            light,
                            OverlayTexture.DEFAULT_UV,
                            1.0F, 1.0F, 1.0F, 1.0F
                    );
                }
            }

            matrices.pop();
        }
    }

    public static void register() {
        TrinketRendererRegistry.registerRenderer(ModItems.RADIATOR_BACKPACK, new RadiatorBackpackTrinketRenderer());
    }
}