package numenology.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import numenology.block.entity.FermentationBarrelBlockEntity;
import numenology.item.ModItems;
import org.jetbrains.annotations.Nullable;

public class FermentationBarrelBlock extends BlockWithEntity {

    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty READY = BooleanProperty.of("ready");

    public FermentationBarrelBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(READY, false));
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, READY);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FermentationBarrelBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, numenology.block.ModBlockEntities.FERMENTATION_BARREL_BE, FermentationBarrelBlockEntity::tick);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof FermentationBarrelBlockEntity barrel) {
            ItemStack stackInHand = player.getStackInHand(hand);

            // 1. ЗАБОР ГОТОВОГО ПРОДУКТА (Строгая проверка тары)
            if (barrel.isReady()) {
                ItemStack result = barrel.getResultStack(); // Проверяем, что внутри

                // Если результат пьется из флакона (DrinkVialItem) — требуем GLASS_VIAL
                boolean requiresVial = result.getItem() instanceof numenology.item.custom.DrinkVialItem;
                boolean hasCorrectContainer = requiresVial
                        ? stackInHand.isOf(ModItems.GLASS_VIAL)
                        : stackInHand.isOf(ModItems.CLAY_JUG);

                if (hasCorrectContainer) {
                    ItemStack output = barrel.extractResult();
                    if (!player.isCreative()) {
                        stackInHand.decrement(1);
                    }
                    player.giveItemStack(output);
                    world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1.0f, 1.0f);
                    world.setBlockState(pos, state.with(READY, false), 3);
                    return ActionResult.SUCCESS;
                } else {
                    // Подсказка игроку, если кликнул не той тарой
                    if (requiresVial && stackInHand.isOf(ModItems.CLAY_JUG)) {
                        player.sendMessage(Text.translatable("message.numenology.barrel_need_vial"), true);
                        return ActionResult.SUCCESS;
                    } else if (!requiresVial && stackInHand.isOf(ModItems.GLASS_VIAL)) {
                        player.sendMessage(Text.translatable("message.numenology.barrel_need_jug"), true);
                        return ActionResult.SUCCESS;
                    }
                }
            }

            // 2. УСКОРЕНИЕ САХАРОМ (-20% от оставшегося времени)
            if (stackInHand.isOf(Items.SUGAR) && barrel.isFermenting()) {
                if (barrel.applySugarBoost()) {
                    if (!player.isCreative()) {
                        stackInHand.decrement(1);
                    }
                    world.playSound(null, pos, SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.BLOCKS, 0.5f, 1.5f);
                    world.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 1.0f, 1.2f);
                    player.sendMessage(Text.translatable("message.numenology.barrel_accelerated"), true);
                    return ActionResult.SUCCESS;
                } else {
                    player.sendMessage(Text.translatable("message.numenology.barrel_already_boosted"), true);
                    return ActionResult.SUCCESS;
                }
            }

            // 3. ДОБАВЛЕНИЕ НУМЕНОВОЙ СМОЛЫ (Катализатор для особых рецептов)
            if (stackInHand.isOf(ModItems.NUMEN_RESIN) && barrel.isFermenting()) {
                if (barrel.insertCatalyst(stackInHand)) {
                    if (!player.isCreative()) {
                        stackInHand.decrement(1);
                    }
                    world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, SoundCategory.BLOCKS, 1.0f, 1.0f);
                    player.sendMessage(Text.translatable("message.numenology.barrel_resin_added"), true);
                    return ActionResult.SUCCESS;
                }
            }

            // 4. ЗАЛИВКА СОКА / НЕКТАРА (Динамическая проверка через менеджер рецептов)
            if (numenology.recipe.FermentationRecipeManager.isValidJuice(stackInHand)) {
                if (barrel.insertJuice(stackInHand)) {
                    if (!player.isCreative()) {
                        stackInHand.decrement(1);
                        player.giveItemStack(new ItemStack(ModItems.CLAY_JUG)); // Возврат тары
                    }
                    world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1.0f, 1.0f);
                    return ActionResult.SUCCESS;
                }
            }
        }
        return super.onUse(state, world, pos, player, hand, hit);
    }
}