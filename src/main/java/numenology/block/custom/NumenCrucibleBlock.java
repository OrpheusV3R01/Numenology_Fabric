package numenology.block.custom;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.item.ItemPlacementContext;

import numenology.block.ModBlockEntities;
import numenology.block.entity.NumenCrucibleBlockEntity;
import numenology.item.ModItems;
import numenology.recipe.CrucibleRecipeManager;

public class NumenCrucibleBlock extends BlockWithEntity {

    public static final EnumProperty<CrucibleState> STATE =
            EnumProperty.of("state", CrucibleState.class);

    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    public NumenCrucibleBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState()
                .with(STATE, CrucibleState.EMPTY)
                .with(FACING, Direction.NORTH));
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.7;
        double z = pos.getZ() + 0.5;

        if (state.get(STATE) == CrucibleState.WATER && isHeated(world, pos)) {

            if (random.nextFloat() < 0.6f) {
                world.addParticle(ParticleTypes.BUBBLE_POP,
                        x + (random.nextDouble() - 0.5) * 0.4,
                        y,
                        z + (random.nextDouble() - 0.5) * 0.4,
                        0, 0.02, 0);
            }

            if (random.nextFloat() < 0.2f) {
                world.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        x + (random.nextDouble() - 0.5) * 0.3,
                        y + 0.2,
                        z + (random.nextDouble() - 0.5) * 0.3,
                        0, 0.03, 0);
            }
        }

        if (state.get(STATE) == CrucibleState.NUMEN) {

            if (random.nextFloat() < 0.4f) {
                world.addParticle(ParticleTypes.END_ROD,
                        x + (random.nextDouble() - 0.5) * 0.3,
                        y,
                        z + (random.nextDouble() - 0.5) * 0.3,
                        0, 0.02, 0);
            }
        }

        // Тёмный раствор умбры тянет вниз — редкие искры пламени душ.
        if (state.get(STATE) == CrucibleState.UMBRA) {

            if (random.nextFloat() < 0.3f) {
                world.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                        x + (random.nextDouble() - 0.5) * 0.3,
                        y,
                        z + (random.nextDouble() - 0.5) * 0.3,
                        0, 0.01, 0);
            }
        }

        // Раствор люмена отдаёт свет — тёплые искры.
        if (state.get(STATE) == CrucibleState.LUMEN) {

            if (random.nextFloat() < 0.4f) {
                world.addParticle(ParticleTypes.END_ROD,
                        x + (random.nextDouble() - 0.5) * 0.3,
                        y,
                        z + (random.nextDouble() - 0.5) * 0.3,
                        0, 0.03, 0);
            }
        }
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(STATE, FACING);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new NumenCrucibleBlockEntity(pos, state);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    private boolean isHeated(World world, BlockPos pos) {
        BlockState below = world.getBlockState(pos.down());

        return below.isOf(Blocks.FIRE)
                || below.isOf(Blocks.SOUL_FIRE)
                || below.isOf(Blocks.CAMPFIRE)
                || below.isOf(Blocks.SOUL_CAMPFIRE);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, ModBlockEntities.NUMEN_CRUCIBLE, NumenCrucibleBlockEntity::tick);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, Hand hand, BlockHitResult hit) {

        ItemStack stack = player.getStackInHand(hand);
        CrucibleState current = state.get(STATE);

        // EMPTY → WATER
        if (current == CrucibleState.EMPTY && stack.isOf(Items.WATER_BUCKET)) {

            if (!world.isClient) {
                world.setBlockState(pos, state.with(STATE, CrucibleState.WATER));

                world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY,
                        SoundCategory.BLOCKS, 1.0f, 1.0f);

                if (!player.getAbilities().creativeMode) {
                    player.setStackInHand(hand, new ItemStack(Items.BUCKET));
                }
            }

            return ActionResult.SUCCESS;
        }

        // БЮКС С РАСТВОРОМ → обратно в пустой тигель
        // Держим эту ветку выше трансмутации: иначе раствор без рецепта
        // превратился бы в шлак и пропал.
        CrucibleResin pouringKind = CrucibleResin.fromSolutionItem(stack);

        if (pouringKind != null) {

            if (!world.isClient) {

                BlockEntity be = world.getBlockEntity(pos);

                if (current != CrucibleState.EMPTY
                        || (be instanceof NumenCrucibleBlockEntity crucible && crucible.hasInput())) {

                    if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
                        serverPlayer.sendMessage(
                                net.minecraft.text.Text.translatable(
                                        "message.numenology.crucible.busy"),
                                true);
                    }

                    return ActionResult.SUCCESS;
                }

                if (be instanceof NumenCrucibleBlockEntity crucible) {

                    if (!player.getAbilities().creativeMode) {

                        ItemStack emptyBuex = new ItemStack(ModItems.GLASS_BUEX);

                        if (stack.getCount() == 1) {
                            player.setStackInHand(hand, emptyBuex);
                        } else {
                            stack.decrement(1);
                            if (!player.getInventory().insertStack(emptyBuex)) {
                                player.dropItem(emptyBuex, false);
                            }
                        }
                    }

                    crucible.reset();
                    crucible.setResinKind(pouringKind);
                    world.setBlockState(pos, state.with(STATE, pouringKind.getState()));

                    world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY,
                            SoundCategory.BLOCKS, 1.0f, 1.0f);
                }
            }

            return ActionResult.SUCCESS;
        }

        // WATER → смола (нумен, умбра или люмен)
        CrucibleResin resinKind = current == CrucibleState.WATER
                ? CrucibleResin.fromItem(stack)
                : null;

        if (resinKind != null) {

            if (!world.isClient) {

                if (!isHeated(world, pos)) return ActionResult.PASS;

                BlockEntity be = world.getBlockEntity(pos);

                if (be instanceof NumenCrucibleBlockEntity crucible) {

                    // Пока идёт кипение, тигель уже полон: лишнюю смолу не списываем.
                    if (crucible.isBoiling() || crucible.isFull()) {
                        return ActionResult.SUCCESS;
                    }

                    // В одной партии не должно быть смеси разных смол.
                    if (!crucible.addResin(resinKind)) {
                        if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
                            serverPlayer.sendMessage(
                                    net.minecraft.text.Text.translatable(
                                            "message.numenology.crucible.mixed_resin"),
                                    true);
                        }
                        return ActionResult.SUCCESS;
                    }

                    if (!player.getAbilities().creativeMode) {
                        stack.decrement(1);
                    }

                    if (crucible.isFull() && !crucible.isBoiling()) {
                        crucible.startBoiling();
                    }
                }
            }

            return ActionResult.SUCCESS;
        }

        // РАСТВОР → стеклянный бюкс
        CrucibleResin bottlingKind = CrucibleResin.fromState(current);

        if (bottlingKind != null && stack.isOf(ModItems.GLASS_BUEX)) {

            if (!world.isClient) {

                BlockEntity be = world.getBlockEntity(pos);

                // Пока в тигле лежит предмет для трансмутации, раствор не отливаем:
                // иначе предмет пропал бы вместе с жидкостью.
                if (be instanceof NumenCrucibleBlockEntity crucible && !crucible.hasInput()) {

                    ItemStack solution = new ItemStack(bottlingKind.getSolutionItem());

                    if (!player.getAbilities().creativeMode) {
                        stack.decrement(1);
                    }

                    if (stack.isEmpty()) {
                        player.setStackInHand(hand, solution);
                    } else if (!player.getInventory().insertStack(solution)) {
                        player.dropItem(solution, false);
                    }

                    world.setBlockState(pos,
                            state.with(STATE, CrucibleState.EMPTY));
                    crucible.reset();

                    world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL,
                            SoundCategory.BLOCKS, 1.0f, 1.0f);
                }
            }

            return ActionResult.SUCCESS;
        }

        // 💥 NUMEN → ВХОД
        if (current == CrucibleState.NUMEN && !stack.isEmpty()) {

            if (!world.isClient) {

                BlockEntity be = world.getBlockEntity(pos);

                if (be instanceof NumenCrucibleBlockEntity crucible && !crucible.hasInput()) {

                    var recipe = CrucibleRecipeManager.getRecipe(stack);

                    boolean hasKnowledge = false;

                    if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {

                        // 🔥 ТРИГГЕР ПЕРВОЙ ТРАНСМУТАЦИИ
                        numenology.research.KnowledgeManager.trigger(
                                serverPlayer,
                                "numenology:numen_transmutation_tier1",
                                world.getTime(),
                                72000
                        );

                        // 🔥 ПРОВЕРКА ЗНАНИЯ ИЗ РЕЦЕПТА
                        if (recipe != null) {
                            hasKnowledge = numenology.research.KnowledgeManager
                                    .get(serverPlayer)
                                    .hasCompleted(recipe.requiredKnowledge);
                        }
                    }

                    // ❗ НЕТ ЗНАНИЯ ИЛИ НЕТ РЕЦЕПТА → ШЛАК
                    if (!hasKnowledge || recipe == null) {

                        crucible.setInput(stack);
                        crucible.setFailed(true);

                        crucible.setFailMessage(
                                !hasKnowledge
                                        ? "Материя ведёт себя нестабильно... Я явно чего-то не понимаю."
                                        : "Кажется, это не работает... стоит лучше изучить процесс."
                        );

                        if (!player.getAbilities().creativeMode) {
                            stack.decrement(1);
                        }

                        return ActionResult.SUCCESS;
                    }

                    // ✅ НОРМАЛЬНЫЙ КРАФТ
                    crucible.setInput(stack);

                    if (!player.getAbilities().creativeMode) {
                        stack.decrement(1);
                    }
                }
            }

            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }
}
