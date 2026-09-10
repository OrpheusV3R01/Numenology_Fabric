package numenology.block.custom;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import numenology.block.entity.DistillationStillBlockEntity;
import numenology.item.ModItems;
import org.jetbrains.annotations.Nullable;

public class DistillationStillBlock extends BlockWithEntity implements AlchemicalComponent {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<CubeState> CUBE_STATE = EnumProperty.of("cube_state", CubeState.class);

    public DistillationStillBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(CUBE_STATE, CubeState.OFF));
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new DistillationStillBlockEntity(pos, state);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient && hand == Hand.MAIN_HAND) {
            ItemStack heldItem = player.getStackInHand(hand);
            BlockEntity be = world.getBlockEntity(pos);

            if (be instanceof DistillationStillBlockEntity stillBe) {

                // ==========================================
                // 1. ЗАГРУЗКА БРАГИ (3 ГРУППЫ)
                // ==========================================
                String targetType = null;
                if (heldItem.isOf(ModItems.FRUIT_MASH_JUG)) {
                    targetType = "fruit";
                } else if (heldItem.isOf(ModItems.FIELD_MASH_JUG)) {
                    targetType = "field";
                } else if (heldItem.isOf(ModItems.TURQUOISE_MASH_JUG)) {
                    targetType = "turquoise";
                }

                if (targetType != null) {
                    if (!stillBe.isProcessing()) {
                        stillBe.fillStill(targetType);

                        if (!player.getAbilities().creativeMode) {
                            heldItem.decrement(1);
                            if (heldItem.isEmpty()) {
                                player.setStackInHand(hand, new ItemStack(ModItems.CLAY_JUG));
                            } else {
                                if (!player.getInventory().insertStack(new ItemStack(ModItems.CLAY_JUG))) {
                                    player.dropItem(new ItemStack(ModItems.CLAY_JUG), false);
                                }
                            }
                        }

                        world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1.0f, 1.0f);

                        Text rawName = Text.translatable("raw.numenology." + targetType);
                        player.sendMessage(Text.translatable("message.numenology.distillation_still.filled", rawName), true);
                        return ActionResult.SUCCESS;
                    } else {
                        player.sendMessage(Text.translatable("message.numenology.distillation_still.full"), true);
                        return ActionResult.SUCCESS;
                    }
                }

                // ==========================================
                // 2. ИНФОРМАЦИЯ О КУБЕ (Клик пустой рукой)
                // ==========================================
                if (heldItem.isEmpty()) {
                    if (stillBe.isProcessing()) {
                        String rawType = stillBe.getInputType(); // "fruit", "field", "turquoise"
                        Text rawName = Text.translatable("raw.numenology." + rawType);

                        String ether = Text.translatable("fraction.numenology." + rawType + ".head").getString();
                        String alcohol = Text.translatable("fraction.numenology." + rawType + ".body").getString();
                        String oil = Text.translatable("fraction.numenology." + rawType + ".tails").getString();

                        String etherStr = stillBe.hasHead() ? "§b" + ether : "§8<s>" + ether + "</s>";
                        String alcoholStr = stillBe.hasBody() ? "§e" + alcohol : "§8<s>" + alcohol + "</s>";
                        String oilStr = stillBe.hasTails() ? "§6" + oil : "§8<s>" + oil + "</s>";

                        player.sendMessage(Text.translatable("message.numenology.distillation_still.info",
                                rawName, etherStr, alcoholStr, oilStr), true);
                    } else {
                        player.sendMessage(Text.translatable("message.numenology.distillation_still.empty"), true);
                    }
                    return ActionResult.SUCCESS;
                }
            }
        }
        return super.onUse(state, world, pos, player, hand, hit);
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        super.neighborUpdate(state, world, pos, sourceBlock, sourcePos, notify);
        if (!world.isClient) {
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof DistillationStillBlockEntity stillBe) {
                stillBe.updateCubeState(world, pos, state);
            }
        }
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable net.minecraft.entity.LivingEntity placer, ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
        if (!world.isClient) {
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof DistillationStillBlockEntity stillBe) {
                stillBe.updateCubeState(world, pos, state);
            }
        }
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
                .with(CUBE_STATE, CubeState.OFF);
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, CUBE_STATE);
    }
}