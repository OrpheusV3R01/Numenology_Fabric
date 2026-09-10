package numenology.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import numenology.block.entity.DistillationStillBlockEntity;
import numenology.item.ModItems;
import numenology.util.AlchemicalNetworkHandler;

public class DrainTapBlock extends Block implements AlchemicalComponent {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;

    private static final VoxelShape NORTH_SHAPE = Block.createCuboidShape(5, 4, 10, 11, 11, 16);
    private static final VoxelShape EAST_SHAPE = Block.createCuboidShape(0, 4, 5, 6, 11, 11);
    private static final VoxelShape SOUTH_SHAPE = Block.createCuboidShape(5, 4, 0, 11, 11, 6);
    private static final VoxelShape WEST_SHAPE = Block.createCuboidShape(10, 4, 5, 16, 11, 11);

    public DrainTapBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient && hand == Hand.MAIN_HAND) {
            ItemStack heldItem = player.getStackInHand(hand);

            BlockPos stillPos = AlchemicalNetworkHandler.findActiveStill(world, pos, state);
            if (stillPos == null) {
                player.sendMessage(Text.translatable("message.numenology.drain_tap.disconnected"), true);
                return ActionResult.SUCCESS;
            }

            BlockState stillState = world.getBlockState(stillPos);
            CubeState currentPhase = stillState.get(DistillationStillBlock.CUBE_STATE);

            if (currentPhase == CubeState.OFF) {
                player.sendMessage(Text.translatable("message.numenology.drain_tap.cold_still"), true);
                return ActionResult.SUCCESS;
            }

            if (world.getBlockEntity(stillPos) instanceof DistillationStillBlockEntity stillBe) {
                if (!stillBe.isProcessing()) {
                    player.sendMessage(Text.translatable("message.numenology.drain_tap.empty_still"), true);
                    return ActionResult.SUCCESS;
                }

                String rawType = stillBe.getInputType();
                String phaseSuffix = currentPhase.asString(); // "head", "body", "tails"

                Text fractionName = Text.translatable("fraction.numenology." + rawType + "." + phaseSuffix);

                // ПРОВЕРКА: Осталась ли фракция?
                if (!stillBe.hasFraction(currentPhase)) {
                    player.sendMessage(Text.translatable("message.numenology.drain_tap.already_drained", fractionName), true);
                    return ActionResult.SUCCESS;
                }

                // ПРОВЕРКА: Есть ли стеклянная колба в руках?
                if (!heldItem.isOf(ModItems.GLASS_FLASK)) {
                    player.sendMessage(Text.translatable("message.numenology.drain_tap.need_flask"), true);
                    return ActionResult.SUCCESS;
                }

                // ВЫДАЧА ПРЕДМЕТА ПО НОВЫМ ГРУППАМ
                ItemStack resultFlask = switch (rawType) {
                    case "fruit" -> switch (currentPhase) {
                        case HEAD -> new ItemStack(ModItems.FRUIT_ETHER_FLASK);
                        case BODY -> new ItemStack(ModItems.FRUIT_ALCOHOL_FLASK);
                        case TAILS -> new ItemStack(ModItems.FRUIT_OIL_FLASK);
                        default -> ItemStack.EMPTY;
                    };
                    case "field" -> switch (currentPhase) {
                        case HEAD -> new ItemStack(ModItems.FIELD_ETHER_FLASK);
                        case BODY -> new ItemStack(ModItems.FIELD_ALCOHOL_FLASK);
                        case TAILS -> new ItemStack(ModItems.FIELD_OIL_FLASK);
                        default -> ItemStack.EMPTY;
                    };
                    case "turquoise" -> switch (currentPhase) {
                        case HEAD -> new ItemStack(ModItems.TURQUOISE_ETHER_FLASK);
                        case BODY -> new ItemStack(ModItems.TURQUOISE_ALCOHOL_FLASK);
                        case TAILS -> new ItemStack(ModItems.TURQUOISE_OIL_FLASK);
                        default -> ItemStack.EMPTY;
                    };
                    default -> ItemStack.EMPTY;
                };

                if (!resultFlask.isEmpty()) {
                    stillBe.consumeFraction(currentPhase);

                    if (!player.getAbilities().creativeMode) {
                        heldItem.decrement(1);
                        if (heldItem.isEmpty()) {
                            player.setStackInHand(hand, resultFlask);
                        } else {
                            if (!player.getInventory().insertStack(resultFlask)) {
                                player.dropItem(resultFlask, false);
                            }
                        }
                    }

                    world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.BLOCKS, 1.0f, 1.0f);
                    player.sendMessage(Text.translatable("message.numenology.drain_tap.flowing", fractionName), true);
                }
            } else {
                player.sendMessage(Text.translatable("message.numenology.drain_tap.disconnected"), true);
            }

            return ActionResult.SUCCESS;
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        switch (state.get(FACING)) {
            case EAST -> { return EAST_SHAPE; }
            case SOUTH -> { return SOUTH_SHAPE; }
            case WEST -> { return WEST_SHAPE; }
            default -> { return NORTH_SHAPE; }
        }
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }
}