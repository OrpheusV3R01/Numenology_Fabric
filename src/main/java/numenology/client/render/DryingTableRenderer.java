package numenology.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

import numenology.block.entity.DryingTableBlockEntity;

public class DryingTableRenderer implements BlockEntityRenderer<DryingTableBlockEntity> {

    public DryingTableRenderer(BlockEntityRendererFactory.Context context) {
        // контекст нужен для некоторых рендереров, здесь пока не используем
    }

    @Override
    public void render(DryingTableBlockEntity blockEntity,
                       float tickDelta,
                       MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers,
                       int light,
                       int overlay) {

        // Смещения для 4 предметов по осям X и Z (распределяем по углам блока)
        // Центры четвертей блока: 0.25 и 0.75
        float[] xOffsets = {0.25f, 0.75f, 0.25f, 0.75f};
        float[] zOffsets = {0.25f, 0.25f, 0.75f, 0.75f};

        // Проходимся по всем 4 слотам процесса (0-3 вход, 4-7 выход)
        for (int i = 0; i < 4; i++) {

            // 1. Пытаемся взять предмет из входного слота
            ItemStack stack = blockEntity.getStack(i);

            // 2. Если вход пуст, проверяем соответствующий выходной слот (i + 4)
            if (stack.isEmpty()) {
                stack = blockEntity.getStack(i + 4);
            }

            // 3. Если в этой паре слотов что-то есть — рендерим
            if (!stack.isEmpty()) {
                matrices.push();

                // Перемещаем предмет в нужную четверть верхней плоскости стола
                matrices.translate(xOffsets[i], 1.0, zOffsets[i]);

                // Вращаем, чтобы предмет лежал плашмя на столе
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));

                // Масштабируем предмет (немного меньше, чем 0.4f, чтобы они не слипались)
                matrices.scale(0.35f, 0.35f, 0.35f);

                MinecraftClient.getInstance().getItemRenderer().renderItem(
                        stack,
                        ModelTransformationMode.FIXED,
                        light,
                        overlay,
                        matrices,
                        vertexConsumers,
                        blockEntity.getWorld(),
                        0
                );

                matrices.pop();
            }
        }
    }
}