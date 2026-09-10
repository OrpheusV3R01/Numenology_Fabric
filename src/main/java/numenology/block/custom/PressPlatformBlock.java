package numenology.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import numenology.item.ModItems;
import numenology.block.entity.PressPlatformBlockEntity;

public class PressPlatformBlock extends BlockWithEntity { // ТЕПЕРЬ НАСЛЕДУЕМ BlockWithEntity
    // Свойства блока
    public static final BooleanProperty HAS_JUG = BooleanProperty.of("has_jug");
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    // Базовый хитбокс
    private static final VoxelShape SHAPE = Block.createCuboidShape(0, 0, 0, 16, 16, 16);

    public PressPlatformBlock(Settings settings) {
        super(settings);
        // Дефолтное состояние при инициализации
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(HAS_JUG, false)
                .with(FACING, Direction.NORTH));
    }

    // ==========================================
    // МЕТОДЫ BLOCK ENTITY
    // ==========================================

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new PressPlatformBlockEntity(pos, state);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        // Оставляем ванильный рендер модели, предметы будем рисовать поверх
        return BlockRenderType.MODEL;
    }

    // ==========================================

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        // Устанавливаем лицевую сторону к игроку
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack stackInHand = player.getStackInHand(hand);
        boolean hasJug = state.get(HAS_JUG);

        if (world.getBlockEntity(pos) instanceof numenology.block.entity.PressPlatformBlockEntity blockEntity) {

            // 1. УСТАНОВКА КУВШИНА (Стейт)
            if (!hasJug && stackInHand.isOf(ModItems.CLAY_JUG)) {
                if (!world.isClient) {
                    world.setBlockState(pos, state.with(HAS_JUG, true), 3);
                    world.playSound(null, pos, SoundEvents.BLOCK_DEEPSLATE_PLACE, SoundCategory.BLOCKS, 1.0f, 1.0f);
                    if (!player.isCreative()) stackInHand.decrement(1);
                }
                return ActionResult.SUCCESS;
            }

            // 2. УСТАНОВКА ПРЕСС-ФОРМЫ (Слот 0)
            boolean isMold = stackInHand.isOf(ModItems.PLATE_MOLD) || stackInHand.isOf(ModItems.TUBE_MOLD);
            if (isMold && blockEntity.getStack(0).isEmpty()) {
                if (!world.isClient) {
                    ItemStack moldToPlace = stackInHand.copy();
                    moldToPlace.setCount(1);
                    blockEntity.setStack(0, moldToPlace);
                    world.playSound(null, pos, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 1.0f, 1.2f);
                    if (!player.isCreative()) stackInHand.decrement(1);
                }
                return ActionResult.SUCCESS;
            }

            // 3. УСТАНОВКА СЫРЬЯ (Слот 1) - Любой предмет!
            // Если код дошел сюда, значит предмет в руке не подошел под условия выше
            // (или это не кувшин, или нулевой слот для формы уже занят).
            // Поэтому мы просто кладем ЛЮБОЙ предмет из руки в слот сырья, если он свободен.
            if (!stackInHand.isEmpty() && blockEntity.getStack(1).isEmpty()) {
                if (!world.isClient) {
                    ItemStack rawMaterial = stackInHand.copy();
                    rawMaterial.setCount(1);
                    blockEntity.setStack(1, rawMaterial);

                    world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, SoundCategory.BLOCKS, 1.0f, 1.0f);
                    if (!player.isCreative()) {
                        stackInHand.decrement(1);
                    }
                }
                return ActionResult.SUCCESS;
            }

            // 4. СНЯТИЕ ПРЕДМЕТОВ (Клик пустой рукой) - Строгая очередь!
            if (stackInHand.isEmpty()) {
                // Приоритет 1: Снимаем сырье (Слот 1)
                if (!blockEntity.getStack(1).isEmpty()) {
                    if (!world.isClient) {
                        player.giveItemStack(blockEntity.removeStack(1));
                        world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 1.0f, 1.0f);
                    }
                    return ActionResult.SUCCESS;
                }

                // Приоритет 2: Снимаем пресс-форму (Слот 0)
                if (!blockEntity.getStack(0).isEmpty()) {
                    if (!world.isClient) {
                        player.giveItemStack(blockEntity.removeStack(0));
                        world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 1.0f, 1.0f);
                    }
                    return ActionResult.SUCCESS;
                }

                // Приоритет 3: Снимаем кувшин (Стейт)
                if (hasJug) {
                    if (!world.isClient) {
                        world.setBlockState(pos, state.with(HAS_JUG, false), 3);
                        world.playSound(null, pos, SoundEvents.BLOCK_DEEPSLATE_BREAK, SoundCategory.BLOCKS, 1.0f, 1.0f);
                        player.giveItemStack(new ItemStack(ModItems.CLAY_JUG));
                    }
                    return ActionResult.SUCCESS;
                }
            }
        }
        return super.onUse(state, world, pos, player, hand, hit);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(HAS_JUG, FACING);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }
}