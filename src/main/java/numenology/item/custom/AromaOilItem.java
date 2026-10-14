package numenology.item.custom;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import numenology.block.ModBlocks;
import numenology.block.entity.AromaOilBlockEntity;
import numenology.item.ModItems;

public class AromaOilItem extends Item {
    public enum AromaType {
        RADIANT_MEADOWS,    // Лучистые луга: приманка скота и пчёл
        BANE_OF_ARTHROPODS  // Бич членистоногих: отпугивание пауков
    }

    private final AromaType type;

    public AromaOilItem(Settings settings, AromaType type) {
        super(settings);
        this.type = type;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos targetPos = context.getBlockPos().offset(context.getSide());
        PlayerEntity player = context.getPlayer();
        ItemStack stack = context.getStack();

        // Проверяем, что точка свободна (воздух или замещаемый блок)
        if (world.getBlockState(targetPos).isAir() || world.getBlockState(targetPos).isReplaceable()) {
            if (!world.isClient) {
                // Ставим невидимый блок масла
                world.setBlockState(targetPos, ModBlocks.AROMA_OIL_BLOCK.getDefaultState());

                // Передаем тип масла в блок-сущность
                if (world.getBlockEntity(targetPos) instanceof AromaOilBlockEntity be) {
                    be.setAromaType(this.type);
                }

                world.playSound(null, targetPos, SoundEvents.BLOCK_HONEY_BLOCK_PLACE, SoundCategory.BLOCKS, 1.0F, 0.8F);
            }

            // Расход предмета и возврат пустой колбы
            if (player == null || !player.getAbilities().creativeMode) {
                stack.decrement(1);
                ItemStack emptyFlask = new ItemStack(ModItems.GLASS_FLASK);
                if (stack.isEmpty()) {
                    player.setStackInHand(context.getHand(), emptyFlask);
                } else if (!player.getInventory().insertStack(emptyFlask)) {
                    player.dropItem(emptyFlask, false);
                }
            }

            return ActionResult.success(world.isClient());
        }

        return ActionResult.PASS;
    }

    private void spawnOilParticles(World world, BlockPos pos, AromaType aromaType) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.2;
        double z = pos.getZ() + 0.5;

        for (int i = 0; i < 5; i++) {
            if (aromaType == AromaType.RADIANT_MEADOWS) {
                // Золотистые искры и частицы счастья для лугов
                world.addParticle(ParticleTypes.HAPPY_VILLAGER, x + (world.random.nextDouble() - 0.5) * 0.6, y, z + (world.random.nextDouble() - 0.5) * 0.6, 0.0, 0.05, 0.0);
            } else if (aromaType == AromaType.BANE_OF_ARTHROPODS) {
                // Едкий дымок/споры для отгона пауков
                world.addParticle(ParticleTypes.ENTITY_EFFECT, x + (world.random.nextDouble() - 0.5) * 0.6, y, z + (world.random.nextDouble() - 0.5) * 0.6, 0.1, 0.02, 0.1);
            }
        }
    }
}