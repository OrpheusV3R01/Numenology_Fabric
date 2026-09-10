package numenology.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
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
import net.minecraft.world.World;
import numenology.block.entity.PressDriveBlockEntity;
import numenology.block.entity.PressPlatformBlockEntity;
import numenology.item.ModItems;
import org.jetbrains.annotations.Nullable;

public class PressDriveBlock extends BlockWithEntity {

    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    // Свойство для контроля редстоун-сигнала (защита от спама ударами)
    public static final BooleanProperty POWERED = Properties.POWERED;

    public PressDriveBlock(Settings settings) {
        super(settings);
        // Добавляем POWERED в состояние по умолчанию
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(POWERED, false));
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED); // Регистрируем свойство
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new PressDriveBlockEntity(pos, state);
    }

    // ==========================================
    // ЛОГИКА УСТАНОВКИ ГОЛОВОК
    // ==========================================
    // ==========================================
    // ЛОГИКА УСТАНОВКИ ГОЛОВОК
    // ==========================================
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof PressDriveBlockEntity blockEntity) {
            ItemStack stack = player.getStackInHand(hand);
            PressHeadType currentHead = blockEntity.getHeadType();

            // 1. УСТАНОВКА (Проверяем все 3 типа головок)
            if (currentHead == PressHeadType.NONE) {
                PressHeadType newHead = PressHeadType.NONE;

                if (stack.isOf(ModItems.HEMATITE_PRESS_HEAD)) {
                    newHead = PressHeadType.HEMATITE;
                } else if (stack.isOf(ModItems.IRON_PRESS_HEAD)) {
                    newHead = PressHeadType.IRON;
                } else if (stack.isOf(ModItems.NUMEN_PRESS_HEAD)) {
                    newHead = PressHeadType.NUMEN;
                }

                // Если предмет в руке оказался одной из головок
                if (newHead != PressHeadType.NONE) {
                    if (!world.isClient) {
                        blockEntity.setHeadType(newHead);
                        if (!player.isCreative()) {
                            stack.decrement(1);
                        }
                        world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_PLACE, SoundCategory.BLOCKS, 1.0f, 1.0f);
                        world.updateListeners(pos, state, state, Block.NOTIFY_LISTENERS);
                    }
                    return ActionResult.SUCCESS;
                }
            }

            // 2. СНЯТИЕ (клик пустой рукой)
            if (currentHead != PressHeadType.NONE && stack.isEmpty()) {
                if (!world.isClient) {
                    net.minecraft.item.Item itemToDrop = Items.AIR;

                    // Определяем, какой предмет вернуть в зависимости от установленной головки
                    if (currentHead == PressHeadType.HEMATITE) {
                        itemToDrop = ModItems.HEMATITE_PRESS_HEAD;
                    } else if (currentHead == PressHeadType.IRON) {
                        itemToDrop = ModItems.IRON_PRESS_HEAD;
                    } else if (currentHead == PressHeadType.NUMEN) {
                        itemToDrop = ModItems.NUMEN_PRESS_HEAD;
                    }

                    if (itemToDrop != Items.AIR) {
                        player.giveItemStack(new ItemStack(itemToDrop));
                    }

                    blockEntity.setHeadType(PressHeadType.NONE);
                    world.playSound(null, pos, SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS, 1.0f, 1.2f);
                    world.updateListeners(pos, state, state, Block.NOTIFY_LISTENERS);
                }
                return ActionResult.SUCCESS;
            }
        }
        return super.onUse(state, world, pos, player, hand, hit);
    }

    // ==========================================
    // ЛОГИКА УДАРА И КРАФТА
    // ==========================================
    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        if (!world.isClient) {
            boolean isPowered = world.isReceivingRedstonePower(pos);
            boolean wasPowered = state.get(POWERED);

            // Если рычаг только что включили (сигнал пришел, а раньше его не было)
            if (isPowered && !wasPowered) {
                // Запоминаем, что блок включен
                world.setBlockState(pos, state.with(POWERED, true), 3);

                if (world.getBlockEntity(pos) instanceof PressDriveBlockEntity driveEntity) {
                    driveEntity.triggerStrike(); // Запускаем анимацию GeckoLib
                    tryCrafting(world, pos, driveEntity); // Запускаем логику крафта
                }
            }
            // Если рычаг выключили
            else if (!isPowered && wasPowered) {
                world.setBlockState(pos, state.with(POWERED, false), 3);
            }
        }
        super.neighborUpdate(state, world, pos, sourceBlock, sourcePos, notify);
    }

    private void tryCrafting(World world, BlockPos drivePos, PressDriveBlockEntity driveEntity) {
        BlockPos platformPos = drivePos.down(2);

        if (world.getBlockEntity(platformPos) instanceof PressPlatformBlockEntity platformEntity) {
            ItemStack inputStack = platformEntity.getStack(1);

            // Если сырья на столе нет — просто бьем вхолостую
            if (inputStack.isEmpty()) return;

            PressHeadType currentHead = driveEntity.getHeadType();

            // Если головки нет — бьем вхолостую (анимация сработает, крафта не будет)
            if (currentHead == PressHeadType.NONE) return;

            BlockState platformState = world.getBlockState(platformPos);
            ItemStack moldStack = platformEntity.getStack(0);

            // 🌟 ГЛАВНЫЙ ФИКС: ВИРТУАЛЬНАЯ ФОРМА 🌟
            // Если слот 0 (Форма) пуст, но на столе визуально стоит кувшин (HAS_JUG = true),
            // мы "подсовываем" рецепту кувшин как форму!
            if (moldStack.isEmpty() && platformState.contains(PressPlatformBlock.HAS_JUG) && platformState.get(PressPlatformBlock.HAS_JUG)) {
                moldStack = new ItemStack(ModItems.CLAY_JUG);
            }

            // Создаем временный инвентарь для проверки (0 - форма/кувшин, 1 - сырье)
            net.minecraft.inventory.SimpleInventory inventory = new net.minecraft.inventory.SimpleInventory(moldStack, inputStack);

            // Запрашиваем у игры ВСЕ рецепты
            java.util.List<numenology.recipe.PressingRecipe> matches = world.getRecipeManager().getAllMatches(numenology.recipe.PressingRecipe.Type.INSTANCE, inventory, world);

            // 1. ЕСЛИ РЕЦЕПТА ВООБЩЕ НЕТ
            if (matches.isEmpty()) {
                // Уничтожаем сырье
                platformEntity.removeStack(1, 1);
                world.playSound(null, platformPos, SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.BLOCKS, 1.0f, 0.5f);

                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(ParticleTypes.LARGE_SMOKE,
                            platformPos.getX() + 0.5, platformPos.getY() + 1.0, platformPos.getZ() + 0.5,
                            5, 0.1, 0.1, 0.1, 0.05);
                }
                return;
            }

            // 2. РЕЦЕПТ ЕСТЬ!
            numenology.recipe.PressingRecipe recipe = matches.get(0);

            // 3. ПРОВЕРЯЕМ ПРОЧНОСТЬ ГОЛОВКИ
            if (currentHead.ordinal() >= recipe.getRequiredHead().ordinal()) {
                // --- УСПЕШНЫЙ КРАФТ ---
                platformEntity.removeStack(1, 1); // Тратим сырье (Яблоко)

                // 🌟 ПОТРЕБЛЕНИЕ КУВШИНА 🌟
                // Если рецепт просил кувшин в качестве формы - убираем кувшин со стола
                if (recipe.getMold().test(new ItemStack(ModItems.CLAY_JUG)) && platformState.contains(PressPlatformBlock.HAS_JUG) && platformState.get(PressPlatformBlock.HAS_JUG)) {
                    world.setBlockState(platformPos, platformState.with(PressPlatformBlock.HAS_JUG, false), 3);
                }

                ItemStack resultItem = recipe.getOutput(world.getRegistryManager()).copy();

                ItemEntity itemEntity = new ItemEntity(world, platformPos.getX() + 0.5, platformPos.getY() + 1.0, platformPos.getZ() + 0.5, resultItem);
                itemEntity.setVelocity(0, 0.1, 0);
                world.spawnEntity(itemEntity);

                world.playSound(null, platformPos, SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.8f, 1.2f);

            } else {
                // --- СЛИШКОМ СЛАБАЯ ГОЛОВКА (ПОЛОМКА) ---
                driveEntity.setHeadType(PressHeadType.NONE);
                world.updateListeners(drivePos, driveEntity.getCachedState(), driveEntity.getCachedState(), Block.NOTIFY_LISTENERS);

                world.playSound(null, drivePos, SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.BLOCKS, 1.0f, 0.7f);
                world.playSound(null, drivePos, SoundEvents.BLOCK_ANVIL_DESTROY, SoundCategory.BLOCKS, 0.5f, 1.0f);

                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(ParticleTypes.CRIT,
                            drivePos.getX() + 0.5, drivePos.getY() + 0.2, drivePos.getZ() + 0.5,
                            15, 0.2, 0.1, 0.2, 0.1);
                    serverWorld.spawnParticles(ParticleTypes.LARGE_SMOKE,
                            drivePos.getX() + 0.5, drivePos.getY() + 0.2, drivePos.getZ() + 0.5,
                            5, 0.1, 0.1, 0.1, 0.05);
                }
            }
        }
    }
}