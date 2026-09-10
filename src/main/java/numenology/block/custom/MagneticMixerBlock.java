package numenology.block.custom;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import numenology.block.entity.MagneticMixerBlockEntity;
import numenology.item.ModItems;
import org.jetbrains.annotations.Nullable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

public class MagneticMixerBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    // Хитбокс стола (высота 12 пикселей из 16, чтобы колба выступала)
    private static final VoxelShape SHAPE = Block.createCuboidShape(0, 0, 0, 16, 12, 16);

    public MagneticMixerBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof numenology.block.entity.MagneticMixerBlockEntity mixer) {
            ItemStack stackInHand = player.getStackInHand(hand);

            // ==========================================
            // ЛОГИКА АКТИВАЦИИ (SHIFT + ПКМ)
            // ==========================================
            if (player.isSneaking()) {
                if (hand == Hand.MAIN_HAND) {

                    // Запрашиваем Trinkets API: есть ли Фокусировочная перчатка в слотах?
                    boolean hasGauntlet = dev.emi.trinkets.api.TrinketsApi.getTrinketComponent(player)
                            .map(trinkets -> trinkets.isEquipped(numenology.item.ModItems.FOCUSING_GAUNTLET))
                            .orElse(false);

                    if (hasGauntlet) {
                        if (!mixer.getStack(0).isEmpty() && !mixer.getStack(1).isEmpty() && !mixer.isActive) {
                            if (!world.isClient) {
                                // Если рецепт правильный и запустился
                                if (mixer.startCrafting()) {
                                    world.playSound(null, pos, net.minecraft.sound.SoundEvents.BLOCK_BEACON_ACTIVATE, net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 1.0f);
                                } else {
                                    // Если ингредиенты лежат, но рецепта такого нет
                                    player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.mixer_invalid_recipe"), true);
                                }
                            }
                        } else if (!mixer.isActive) {
                            if (world.isClient) {
                                player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.mixer_empty"), true);
                            }
                        }
                    } else {
                        if (world.isClient) {
                            player.sendMessage(net.minecraft.text.Text.translatable("message.numenology.need_gauntlet"), true);
                        }
                    }
                }
                return ActionResult.SUCCESS; // Блокируем обычные клики, если игрок в шифте
            }

            // ==========================================
            // ЛОГИКА ИНВЕНТАРЯ (ОБНОВЛЕННАЯ СИСТЕМА ТЕГОВ)
            // ==========================================
            // Проверяем, входит ли предмет в руках в тег жидкостей для смесителя
            boolean isValidLiquid = stackInHand.isIn(numenology.tag.ModTags.Items.MIXER_FLUIDS);

            // 1. Пытаемся залить жидкость (Слот 0)
            if (isValidLiquid && mixer.getStack(0).isEmpty()) {
                if (!world.isClient) {
                    ItemStack liquidToStore = stackInHand.copy();
                    liquidToStore.setCount(1);
                    mixer.setStack(0, liquidToStore);
                    if (!player.isCreative()) stackInHand.decrement(1);
                    player.giveItemStack(new ItemStack(numenology.item.ModItems.GLASS_FLASK));
                    world.playSound(null, pos, net.minecraft.sound.SoundEvents.ITEM_BUCKET_EMPTY, net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 1.0f);
                } else {
                    mixer.setStack(0, new ItemStack(stackInHand.getItem()));
                }
                return ActionResult.SUCCESS;
            }

            // 2. СБОР ЖИДКОСТИ ИЗ СЛОТА 0
            if (!mixer.getStack(0).isEmpty()) {
                ItemStack currentLiquid = mixer.getStack(0);

                // А. Если внутри готовый функциональный напиток (DrinkVialItem) -> забираем ФЛАКОНОМ
                if (currentLiquid.getItem() instanceof numenology.item.custom.DrinkVialItem) {
                    if (stackInHand.isOf(ModItems.GLASS_VIAL)) {
                        if (!world.isClient) {
                            ItemStack resultDrink = mixer.removeStack(0);
                            if (!player.isCreative()) stackInHand.decrement(1);
                            player.giveItemStack(resultDrink);
                            world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1.0f, 1.0f);
                        } else {
                            mixer.setStack(0, ItemStack.EMPTY);
                        }
                        return ActionResult.SUCCESS;
                    }
                }
                // Б. Если внутри сырой дистиллят (или игрок передумал варить) -> забираем КОЛБОЙ
                else {
                    if (stackInHand.isOf(ModItems.GLASS_FLASK)) {
                        if (!world.isClient) {
                            ItemStack liquidToGive = mixer.removeStack(0);
                            if (!player.isCreative()) stackInHand.decrement(1);
                            player.giveItemStack(liquidToGive);
                            world.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 1.0f, 1.0f);
                        } else {
                            mixer.setStack(0, ItemStack.EMPTY);
                        }
                        return ActionResult.SUCCESS;
                    }
                }
            }

            // 3. Установка реагента (Слот 1)
            if (!stackInHand.isEmpty() && !mixer.getStack(0).isEmpty() && mixer.getStack(1).isEmpty()) {
                if (!world.isClient) {
                    ItemStack reagent = stackInHand.copy();
                    reagent.setCount(1);
                    mixer.setStack(1, reagent);
                    if (!player.isCreative()) stackInHand.decrement(1);
                    world.playSound(null, pos, net.minecraft.sound.SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 1.0f);
                } else {
                    mixer.setStack(1, new ItemStack(stackInHand.getItem()));
                }
                return ActionResult.SUCCESS;
            }

            // 4. Извлечение реагента (Клик пустой рукой)
            if (stackInHand.isEmpty() && !mixer.getStack(1).isEmpty()) {
                if (!world.isClient) {
                    player.giveItemStack(mixer.removeStack(1));
                    world.playSound(null, pos, net.minecraft.sound.SoundEvents.ENTITY_ITEM_PICKUP, net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 1.0f);
                } else {
                    mixer.setStack(1, ItemStack.EMPTY);
                }
                return ActionResult.SUCCESS;
            }
        }
        return super.onUse(state, world, pos, player, hand, hit);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> net.minecraft.block.entity.BlockEntityTicker<T> getTicker(World world, BlockState state, net.minecraft.block.entity.BlockEntityType<T> type) {
        return checkType(type, numenology.block.ModBlockEntities.MAGNETIC_MIXER_BE, MagneticMixerBlockEntity::tick);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new MagneticMixerBlockEntity(pos, state);
    }
}