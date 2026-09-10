package numenology.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import numenology.block.entity.PressPlatformBlockEntity;
import numenology.block.custom.PressPlatformBlock;
import net.minecraft.util.math.Direction;

public class PressPlatformRenderer implements BlockEntityRenderer<PressPlatformBlockEntity> {

    public PressPlatformRenderer(BlockEntityRendererFactory.Context context) {
        // Конструктор обязателен, даже если пустой
    }

    @Override
    public void render(PressPlatformBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        ItemRenderer itemRenderer = MinecraftClient.getInstance().getItemRenderer();
        Direction direction = entity.getCachedState().get(PressPlatformBlock.FACING);
        float rotation = -direction.asRotation();

        // --- РЕНДЕР СЛОТА 0 (ПРЕСС-ФОРМА) ---
        ItemStack moldStack = entity.getStack(0);
        if (!moldStack.isEmpty()) {
            matrices.push();
            matrices.translate(0.5f, 0.98f, 0.5f); // Координаты для формы (как ты настроил)
            matrices.scale(0.5f, 0.8f, 0.5f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation));
            itemRenderer.renderItem(moldStack, ModelTransformationMode.FIXED, light, overlay, matrices, vertexConsumers, entity.getWorld(), (int) entity.getPos().asLong());
            matrices.pop();
        }

        // --- РЕНДЕР СЛОТА 1 (СЫРЬЕ / СЛИТОК) ---
        ItemStack rawStack = entity.getStack(1);
        if (!rawStack.isEmpty()) {
            matrices.push();
            // Поднимаем слиток чуть ВЫШЕ пресс-формы.
            // Если форма на 0.98f, то слиток можно положить на 1.02f (подгонишь при необходимости)
            matrices.translate(0.5f, 1.02f, 0.5f);

            // Слиток можно сделать чуть меньше формы
            matrices.scale(0.4f, 0.4f, 0.4f);

            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation));
            itemRenderer.renderItem(rawStack, ModelTransformationMode.FIXED, light, overlay, matrices, vertexConsumers, entity.getWorld(), (int) entity.getPos().asLong());
            matrices.pop();
        }
    }
}