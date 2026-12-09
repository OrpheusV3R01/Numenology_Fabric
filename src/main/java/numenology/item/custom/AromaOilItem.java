package numenology.item.custom;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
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

    public AromaType getAromaType() {
        return this.type;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos targetPos = context.getBlockPos().offset(context.getSide());
        PlayerEntity player = context.getPlayer();
        ItemStack stack = context.getStack();

        // Только в воздух: не в воду, траву и прочие replaceable-блоки.
        BlockState targetState = world.getBlockState(targetPos);
        if (!targetState.isAir()) {
            return ActionResult.PASS;
        }

        // Нужна твёрдая опора — снизу или со стороны клика, чтобы масло
        // не висело в воде и не парило в воздухе.
        BlockPos supportPos = targetPos.offset(context.getSide().getOpposite());
        if (!world.getBlockState(supportPos).isSideSolidFullSquare(world, supportPos, context.getSide())) {
            return ActionResult.PASS;
        }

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

            // У диспенсера/фейк-плеера нет инвентаря — просто расходуем масло.
            if (player != null) {
                ItemStack emptyFlask = new ItemStack(ModItems.GLASS_FLASK);
                if (stack.isEmpty()) {
                    player.setStackInHand(context.getHand(), emptyFlask);
                } else if (!player.getInventory().insertStack(emptyFlask)) {
                    player.dropItem(emptyFlask, false);
                }
            }
        }

        return ActionResult.success(world.isClient());
    }
}
